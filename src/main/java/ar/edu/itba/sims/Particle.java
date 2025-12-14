package ar.edu.itba.sims;

import ar.edu.itba.sims.vectors.Vector;

public class Particle<V extends Vector<V>> {

    private final int id;
    private final double radius;
    private final Double mass;
    private V position;
    private V velocity;
    private V acceleration;

    public Particle(int id, V position, V velocity, double radius, Double mass) {
        this.id = id;
        this.position = position;
        this.velocity = velocity;
        this.acceleration = position.multiply(0.0);
        this.mass = mass;
        this.radius = radius;
    }

    // Getters
    public int getId() {
        return id;
    }

    public V getPosition() {
        return position;
    }

    public V getVelocity() {
        return velocity;
    }

    public V getAcceleration() {
        return acceleration;
    }

    public Double getMass() {
        return mass;
    }

    public double getRadius() {
        return radius;
    }

    // Setters
    public void setPosition(V position) {
        this.position = position;
    }

    public void setVelocity(V velocity) {
        this.velocity = velocity;
    }

    public void setAcceleration(V acceleration) {
        this.acceleration = acceleration;
    }

    public void move(Double time) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public V forceByOther(Double g, Double h, Particle<V> other) {
        return this.position
                .distanceVector(other.position)
                .multiply(g * this.mass * other.mass)
                .divide(Math.pow(Math.pow(this.position.distance(other.position), 2) + h * h, 1.5));
    }

    public void evolve(Double dt) {
        this.position = this.position.add(this.velocity.multiply(dt)).add(this.acceleration.multiply(0.5 * dt * dt));
        this.velocity = this.velocity.add(this.acceleration.multiply(dt));
    }

    @Override
    public String toString() {
        return String.format("%s;%s", position.toOutput(), velocity.toOutput());
    }

    public String toInputString() {
        return String.format("%s;%s;%.6f;", position.toOutput(), velocity.toOutput(), mass);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Particle))
            return false;
        Particle<?> other = (Particle<?>) obj;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);

    }
}
