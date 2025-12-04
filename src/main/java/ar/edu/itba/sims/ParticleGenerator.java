package ar.edu.itba.sims;

import ar.edu.itba.sims.vectors.Vector;
import ar.edu.itba.sims.vectors.Vector2D;
import ar.edu.itba.sims.vectors.Vector3D;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ParticleGenerator {

    private final static Random X_RAND = new Random();
    private final static Random Y_RAND = new Random();
    private final static Random Z_RAND = new Random();

    public static List<Particle<Vector3D>> get3DParticles(int particleAmount, double speed, double mass) {
        
        File outputDir = new File("in");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
            System.out.println("Created input directory: in/");
        }
        List<Particle<Vector3D>> particles = ParticleGenerator.readParticlesFromFile("in/particles.txt", 3, 0);
        
        if (particles == null) {
            particles = new ArrayList<>();
            for (int i = 0; i < particleAmount; i++) {
                double x = X_RAND.nextGaussian();
                double y = Y_RAND.nextGaussian();
                double z = Z_RAND.nextGaussian();
                
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double vx = speed * Math.sin(phi) * Math.cos(theta);
                double vy = speed * Math.sin(phi) * Math.sin(theta);
                double vz = speed * Math.cos(phi);
                Particle<Vector3D> particle = new Particle<>(i + 1, new Vector3D(x, y, z), new Vector3D(vx, vy, vz), 0, mass);
                particles.add(particle);
            }

            // Guardar las partículas generadas en el input
            ParticleGenerator.writeParticlesToFile(particles, "in/particles.txt");
        }

        return particles;
    }

    public static List<Particle<Vector3D>> getGalaxies(int particleAmount, double speedX, double mass, double distanceX, double distanceY, double distanceZ) {
        
        File outputDir = new File("in");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
            System.out.println("Created input directory: in/");
        }
        List<Particle<Vector3D>> particles = getGalaxy(particleAmount, speedX, mass, 0, 0, 0, "galaxy1.txt", 0);
        particles.addAll(getGalaxy(particleAmount, -speedX, mass, distanceX, distanceY, distanceZ, "galaxy2.txt", particleAmount));

        return particles;
    }

    private static  List<Particle<Vector3D>> getGalaxy(int particleAmount, double speedX, double mass, double centerX, double centerY, double centerZ, String fileName, int particleIdOffset) {
        List<Particle<Vector3D>> particles = ParticleGenerator.readParticlesFromFile("in/%s".formatted(fileName), 3, particleIdOffset);
        
        if (particles == null) {
            particles = new ArrayList<>();
            for (int i = 0; i < particleAmount; i++) {
                double y = Y_RAND.nextGaussian(centerY, 1);
                double x = X_RAND.nextGaussian(centerX, 1);
                double z = Z_RAND.nextGaussian(centerZ, 1);

                double vx = speedX;
                double vy = 0;
                double vz = 0;
                Particle<Vector3D> particle = new Particle<>(particleIdOffset + i + 1, new Vector3D(x, y, z), new Vector3D(vx, vy, vz), 0, mass);
                particles.add(particle);
            }

            // Guardar las partículas generadas en el input
            ParticleGenerator.writeParticlesToFile(particles, "in/%s".formatted(fileName));
        }

        return particles;
    }

    public static List<Particle<Vector2D>> get2DParticles(int particleAmount, double speed, double mass, double sideLength) {
        
        File outputDir = new File("in");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
            System.out.println("Created input directory: in/");
        }
        List<Particle<Vector2D>> particles = ParticleGenerator.readParticlesFromFile("in/particles.txt", 2, 0);

        if (particles == null) {
            particles = new ArrayList<>();
            for (int i = 0; i < particleAmount; i++) {
                double x = Math.random() * (sideLength);
                double y = Math.random() * (sideLength);

                double theta = Math.random() * 2 * Math.PI;
                double vx = Math.cos(theta);
                double vy = Math.sin(theta);
                Particle<Vector2D> particle = new Particle<>(i + 1, new Vector2D(x, y), new Vector2D(vx, vy), 0, mass);
                particles.add(particle);
            }
            // Guardar las partículas generadas en el input
            File inputDir = new File("in");
            if (!inputDir.exists()) {
                inputDir.mkdirs();
            }
            ParticleGenerator.writeParticlesToFile(particles, "in/particles.txt");
        }

        return particles;
    }

    @SuppressWarnings("unchecked")
    public static <V extends Vector<V>> List<Particle<V>> readParticlesFromFile(String path, Integer dimension, int particleIdOffset) {
        File file = new File(path);
        if (!file.exists()) {
            return null;
        }

        List<Particle<V>> particles = new ArrayList<>();
        try (Scanner scanner = new Scanner(file)) {
            int particleCount = 0;
            int id = 1;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.startsWith("N")) {
                    particleCount = Integer.parseInt(line.split("=")[1].trim());
                } else  {
                    StringBuilder regex = new StringBuilder();
                    for (int i = 0; i < dimension; i++) {
                        regex.append("(-?[\\d,.]+);(-?[\\d,.]+);");
                    }
                    regex.append("(-?[\\d,.]+);"); // Mass
                    Pattern pattern = Pattern.compile(regex.toString());
                    Matcher matcher = pattern.matcher(line);
                    if (matcher.find()) {
                        int counter = 1;
                        double x = Double.parseDouble(matcher.group(counter++).replace(",", "."));
                        double y = Double.parseDouble(matcher.group(counter++).replace(",", "."));
                        double z = 0;
                        if (dimension == 3) {
                            z = Double.parseDouble(matcher.group(counter++).replace(",", "."));
                        }
                        double vx = Double.parseDouble(matcher.group(counter++).replace(",", "."));
                        double vy = Double.parseDouble(matcher.group(counter++).replace(",", "."));
                        double vz = 0;
                        if (dimension == 3) {
                            vz = Double.parseDouble(matcher.group(counter++).replace(",", "."));
                        }
                        double mass = Double.parseDouble(matcher.group(counter++).replace(",", "."));

                        if (dimension == 2) {
                            particles.add((Particle<V>) new Particle<>(particleIdOffset + id++, new Vector2D(x, y), new Vector2D(vx, vy), 0, mass));
                        } else if (dimension == 3) {
                            particles.add((Particle<V>) new Particle<>(particleIdOffset + id++, new Vector3D(x, y, z), new Vector3D(vx, vy, vz), 0, mass));
                        }
                    } else {
                        System.err.println("Línea mal formateada: " + line);
                        System.err.println("Se esperaba el formato: " + regex);
                    }
                }
            }

            if (particles.size() != particleCount) {
                System.err.println("Warning: Expected " + particleCount + " particles but found " + particles.size());
                throw new RuntimeException("Particle count mismatch");
            }

        } catch (FileNotFoundException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return null;
        }

        return particles;
    }

    public static <V extends Vector<V>> void writeParticlesToFile(List<Particle<V>> particles, String path) {
        try (PrintWriter writer = new PrintWriter(path)) {
            writer.println("N = " + particles.size());
            for (Particle<V> p : particles) {
                writer.println(p.toInputString());
            }
        } catch (FileNotFoundException e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }
}
