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

    private static final Particle<Vector3D> THIRD_BODY = new Particle<>(
            2,
            new Vector3D(0.0, 0.0, 0.0),
            new Vector3D(0.0, 0.0, 0.0),
            0.0,
            0.0);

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
                THIRD_BODY,
                Integrators.GEAR_PREDICTOR);

        List<Particle<Vector3D>> particles = tbp.getParticles();

        int steps = (int) Math.ceil(simulationTimeDuration / dt);
        Double time = 0.0;
        Double savingStep = Math.ceil(0.01 / dt);
        // Open output file
        try (PrintWriter writer = new PrintWriter(new FileWriter("out/output.txt"))) {
            writer.println("M=" + THIRD_BODY.getMass());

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
