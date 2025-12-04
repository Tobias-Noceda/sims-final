package ar.edu.itba.sims;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ar.edu.itba.sims.helpers.Pair;
import ar.edu.itba.sims.integrators.Gear;
import ar.edu.itba.sims.integrators.Integrator;
import ar.edu.itba.sims.integrators.Integrators;
import ar.edu.itba.sims.vectors.Vector3D;

public class ThreeBodyProblem {

    // private final BiFunction<Vector3D, Vector3D, Vector3D> accelerationFunction;

    private final Double g;
    private final Double h;
    private final Map<Particle<Vector3D>, Integrator<Vector3D>> particleIntegrators;
    private final List<Particle<Vector3D>> particles;
    @SuppressWarnings("unused")
    private final Integrators integratorType;

    // recieve the integrator class that you want to use
    public ThreeBodyProblem(
            Double g,
            Double h,
            Double dt,
            Particle<Vector3D> firstParticle,
            Particle<Vector3D> secondParticle,
            Particle<Vector3D> thirdParticle,
            Integrators integratorType) {
        this.g = g;
        this.h = h;
        this.integratorType = integratorType;
        this.particles = List.of(
                firstParticle,
                secondParticle,
                thirdParticle);
        this.particleIntegrators = initialize(particles, dt);
    }

    private Vector3D computeAcceleration(Particle<Vector3D> particle, List<Particle<Vector3D>> particles) {
        Vector3D totalForce = new Vector3D(0.0, 0.0, 0.0);
        for (Particle<Vector3D> other : particles) {
            if (other != particle) {
                totalForce = totalForce.add(particle.forceByOther(g, h, other));
            }
        }
        return totalForce.multiply(1.0 / particle.getMass());
    }

    private Map<Particle<Vector3D>, Integrator<Vector3D>> initialize(List<Particle<Vector3D>> particles, Double dt) {
        Map<Particle<Vector3D>, Integrator<Vector3D>> integrators = new HashMap<>();
        Integrator<Vector3D> integrator;
        for (Particle<Vector3D> particle : particles) {
            particle.setAcceleration(computeAcceleration(particle, particles));
            Vector3D[] derivatives = {
                    particle.getPosition(),
                    particle.getVelocity(),
                    particle.getAcceleration(),
                    new Vector3D(0.0, 0.0, 0.0),
                    new Vector3D(0.0, 0.0, 0.0),
                    new Vector3D(0.0, 0.0, 0.0)
            };
            integrator = new Gear<>(
                    dt,
                    particle.getPosition(),
                    particle.getVelocity(),
                    particle.getAcceleration(),
                    false,
                    derivatives,
                    () -> computeAcceleration(particle, particles));

            integrators.put(particle, integrator);
        }

        return integrators;
    }

    public void update() {
        for (Particle<Vector3D> particle : particles) {
            Integrator<Vector3D> integrator = particleIntegrators.get(particle);
            Pair<Vector3D, Vector3D> predicted = integrator.predict();
            particle.setPosition(predicted.left());
            particle.setVelocity(predicted.right());
        }

        for (Particle<Vector3D> particle : particles) {
            Integrator<Vector3D> integrator = particleIntegrators.get(particle);
            integrator.evaluate();
        }

        for (Particle<Vector3D> particle : particles) {
            Integrator<Vector3D> integrator = particleIntegrators.get(particle);
            integrator.correct();
            particle.setPosition(integrator.getPosition());
            particle.setVelocity(integrator.getVelocity());
            particle.setAcceleration(integrator.getAcceleration());
        }
    }

    public List<Particle<Vector3D>> getParticles() {
        return particles;
    }
}