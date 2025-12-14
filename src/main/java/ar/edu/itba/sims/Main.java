package ar.edu.itba.sims;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;
import java.util.Locale;

import ar.edu.itba.sims.integrators.Integrators;
import ar.edu.itba.sims.vectors.Vector3D;

public class Main {

    // Scaled parameters for 2-minute orbit (see scale.md for full justification)
    // Time scaling factor τ = 263,130 (real year / 120 seconds)
    // G scaled by τ² to maintain orbital dynamics
    // Velocity scaled by τ to match new period
    private static final Double G = 4.618e0; // Scaled from 6.67430e-11
    private static final Double H = 0.01;

    private static final Particle<Vector3D> SUN = new Particle<>(
            0,
            new Vector3D(0.0, 0.0, 0.0),
            new Vector3D(0.0, 0.0, 0.0),
            696_340_000,
            1.989e30);

    private static final Particle<Vector3D> EARTH = new Particle<>(
            1,
            new Vector3D(147_098_074_000.0, 0.0, 0.0),
            new Vector3D(0.0, 30_290.0 * 263_130, 0.0), // Scaled velocity: 7,969,398,700 m/s
            6_371_000,
            5.972e24);

    // JWST starts at L2, moving with Earth in circular co-rotation
    // JWST at L2: In rotating frame with Earth-Sun system
    // Critical: With time scaling τ=263,130, velocities are scaled by τ
    // L2 is quasi-stable - JWST orbits Sun with Earth's period
    // At L2 (r=1.0102 AU), circular velocity would be v = sqrt(GM/r)
    // But Earth-Sun gravity balance means v_L2 ≈ v_Earth × sqrt(1.0102) ≈ 1.0051 ×
    // v_Earth
    // Use minimal perpendicular offset for halo, nearly exact Earth velocity
    private static final Particle<Vector3D> JWST = new Particle<>(
            2,
            new Vector3D(148_598_074_000.0, 100_000_000.0, 30_000_000.0), // L2 + 100k km Y + 30k km Z offset
            new Vector3D(0.0, 7_969_398_700.0, 7_969_398_700.0 * 0.0002), // Exact Earth velocity + 0.02% Z
            10.0, // JWST size ~10 m
            6_200.0); // JWST mass 6,200 kg

    private static Integer simulationTimeDuration = 120; // 2 minutes for full orbit
    private static Double dt = 0.001; // 1ms time step for accurate scaled orbit integration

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
        try (PrintWriter writer = new PrintWriter(new FileWriter("out/output.txt"))) {
            writer.println("N=" + particles.size());
            writer.println("B1=(" + SUN.getRadius() + ";" + SUN.getMass() + ")");
            writer.println("B2=(" + EARTH.getRadius() + ";" + EARTH.getMass() + ")");
            writer.println("B3=(" + JWST.getRadius() + ";" + JWST.getMass() + ")");

            writer.printf("t[%.8f]\n", time);
            for (Particle<Vector3D> p : particles) {
                writer.println(p);
            }

            // Simulation loop
            for (int i = 1; i <= steps; i++) {
                tbp.update();
                time += dt;
                if (i % savingStep == 0) {
                    writer.printf("t[%.8f]\n", time);
                    for (Particle<Vector3D> p : particles) {
                        writer.println(p);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
