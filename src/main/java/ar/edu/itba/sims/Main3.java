package ar.edu.itba.sims;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;
import java.util.Locale;

import ar.edu.itba.sims.integrators.Integrators;
import ar.edu.itba.sims.vectors.Vector3D;

public class Main3 {

    // OPTION 3: Astronomical Units (Cleanest for Display)
    // Using normalized units where AU = Earth-Sun distance, M☉ = solar mass
    // Time scaling factor τ = 263,130 (real year / 120 seconds)
    // This creates clean, educational output perfect for visualization
    private static final Double G = 1.0; // Normalized G in custom units
    private static final Double H = 6.8e-11; // Scaled to AU units (0.01 m / 147.098e9 m/AU)

    private static final Particle<Vector3D> SUN = new Particle<>(
            0,
            new Vector3D(0.0, 0.0, 0.0),
            new Vector3D(0.0, 0.0, 0.0),
            4.73e-3, // Radius in AU (696,340 km / 147,098,074 km)
            1.0); // Mass in solar masses

    private static final Particle<Vector3D> EARTH = new Particle<>(
            1,
            new Vector3D(1.0, 0.0, 0.0), // Distance: 1 AU (normalized)
            new Vector3D(0.0, 0.0523599, 0.0), // Velocity: 2π/120 ≈ 0.0524 AU per second
            4.33e-5, // Radius in AU (6,371 km / 147,098,074 km)
            3.0e-6); // Mass in solar masses (5.972e24 / 1.989e30)

    // JWST at L2 Lagrange point with halo orbit
    // L2 offset = 1.5e9 m = 0.0102 AU (1.5e9 / 147.098e9)
    // Key: JWST at radius 1.0102 AU needs velocity = ω × r = v_Earth × (1.0102/1.0)
    // For co-rotation with Earth, velocity must be ~1% higher than Earth's
    // Small perpendicular offsets create halo oscillation
    private static final Particle<Vector3D> JWST = new Particle<>(
            2,
            new Vector3D(1.0102, 0.001, 0.0003), // L2 + 150k km Y (0.001 AU) + 50k km Z (0.0003 AU)
            new Vector3D(0.0, 0.0523599 * 1.0102, 0.0523599 * 0.0005), // 1.02% faster + tiny Z component
            6.8e-11, // Size in AU (10 m / 147.098e9 m)
            3.12e-27); // Mass in solar masses (6200 / 1.989e30)

    private static Integer simulationTimeDuration = 120; // 2 minutes = 1 Earth orbit
    private static Double dt = 0.001; // 1 millisecond time step

    private static void parseArgs(String[] args) throws IllegalArgumentException {
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-s" -> simulationTimeDuration = Integer.valueOf(args[++i].split("\\.")[0]);
                case "-dt" -> dt = Double.valueOf(args[++i]);
                default -> throw new IllegalArgumentException("Unknown argument: " + args[i]);
            }
        }
        if (simulationTimeDuration == null || dt == null) {
            throw new IllegalArgumentException("Missing required arguments: -s, -dt");
        }
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        parseArgs(args);

        System.out.println("=".repeat(60));
        System.out.println("JWST L2 Halo Orbit Simulation - Option 3 (AU Units)");
        System.out.println("=".repeat(60));
        System.out.println("Unit System:");
        System.out.println("  Distance: 1 AU = 147,098,074 km (Earth-Sun distance)");
        System.out.println("  Mass: 1 M☉ = 1.989×10³⁰ kg (Solar mass)");
        System.out.println("  Time: Real seconds");
        System.out.println("  G: 1.0 (normalized)");
        System.out.println();
        System.out.println("Simulation Parameters:");
        System.out.println("  Duration: " + simulationTimeDuration + " seconds");
        System.out.println("  Time step: " + dt + " seconds");
        System.out.println("  Total steps: " + (int) Math.ceil(simulationTimeDuration / dt));
        System.out.println("=".repeat(60));
        System.out.println();

        ThreeBodyProblem tbp = new ThreeBodyProblem(
                G,
                H,
                dt,
                SUN,
                EARTH,
                JWST,
                Integrators.GEAR_PREDICTOR);

        List<Particle<Vector3D>> particles = tbp.getParticles();

        int steps = (int) Math.ceil(simulationTimeDuration / dt);
        Double time = 0.0;
        Double savingStep = Math.ceil(0.01 / dt);

        // Open output file
        try (PrintWriter writer = new PrintWriter(new FileWriter("out/output3.txt"))) {
            // Write metadata with unit information
            writer.println("N=" + particles.size());
            writer.println("B1=(" + SUN.getRadius() + ";" + SUN.getMass() + ")");
            writer.println("B2=(" + EARTH.getRadius() + ";" + EARTH.getMass() + ")");
            writer.println("B3=(" + JWST.getRadius() + ";" + JWST.getMass() + ")");
            writer.println("UNITS=AU"); // Indicate we're using AU units
            writer.println("DISTANCE_UNIT=1.47098074e11"); // 1 AU in meters
            writer.println("MASS_UNIT=1.989e30"); // 1 solar mass in kg

            writer.printf("t[%.8f]\n", time);
            for (Particle<Vector3D> p : particles) {
                writer.println(p);
            }

            // Simulation loop with progress indicator
            int progressInterval = steps / 20; // Show progress every 5%
            System.out.println("Running simulation...");

            for (int i = 1; i <= steps; i++) {
                tbp.update();
                time += dt;

                if (i % savingStep == 0) {
                    writer.printf("t[%.8f]\n", time);
                    for (Particle<Vector3D> p : particles) {
                        writer.println(p);
                    }
                }

                // Progress indicator
                if (i % progressInterval == 0 || i == steps) {
                    int percent = (int) ((i * 100.0) / steps);
                    System.out.printf("Progress: %d%% (%.2f / %d seconds simulated)\n",
                            percent, time, simulationTimeDuration);
                }
            }

            System.out.println();
            System.out.println("Simulation complete!");
            System.out.println("Output written to: out/output3.txt");
            System.out.println();
            System.out.println("To visualize:");
            System.out.println("  python3 src/main/python/visualizator.py out/output3.txt 2 50 xy 200");

        } catch (Exception e) {
            System.err.println("Error during simulation: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
