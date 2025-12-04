package ar.edu.itba.sims.integrators;

import java.util.function.Supplier;

import ar.edu.itba.sims.helpers.Pair;
import ar.edu.itba.sims.vectors.Vector;

public abstract class Integrator<V extends Vector<V>> {
    private final double deltaT;
    private final Supplier<V> accelerationFunction;

    private V position;
    private V velocity;
    private V acceleration;

    public Integrator(double deltaT, V initialPosition, V initialVelocity, V initialAcceleration,
            Supplier<V> accelerationFunction) {
        this.deltaT = deltaT;
        this.position = initialPosition.copy();
        this.velocity = initialVelocity.copy();
        this.acceleration = initialAcceleration.copy();
        this.accelerationFunction = accelerationFunction;
    }

    // Getters
    public V getPosition() {
        return position;
    }

    public V getVelocity() {
        return velocity;
    }

    public V getAcceleration() {
        return acceleration;
    }

    public double getDeltaT() {
        return deltaT;
    }

    public Supplier<V> getAccelerationFunction() {
        return accelerationFunction;
    }

    // Setters
    public void setPosition(V position) {
        this.position = position.copy();
    }

    public void setVelocity(V velocity) {
        this.velocity = velocity.copy();
    }

    public void setAcceleration(V acceleration) {
        this.acceleration = acceleration.copy();
    }

    public abstract Pair<V, V> predict();

    public abstract void evaluate();

    public abstract void correct();

    public abstract void restart(V position, V velocity, V acceleration);
}