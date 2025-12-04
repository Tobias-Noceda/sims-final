package ar.edu.itba.sims.vectors;

public record Vector1D(double x) implements Vector<Vector1D> {

    @Override
    public Vector1D add(Vector1D other) {
        return new Vector1D(this.x + other.x);
    }

    @Override
    public Vector1D substract(Vector1D other) {
        return new Vector1D(this.x - other.x);
    }

    @Override
    public Vector1D multiply(double scalar) {
        return new Vector1D(this.x * scalar);
    }

    @Override
    public Vector1D divide(double scalar) {
        if (scalar == 0) {
            throw new IllegalArgumentException("Division by zero is not allowed.");
        }
        return new Vector1D(this.x / scalar);
    }

    @Override
    public double dot(Vector1D other) {
        return this.x * other.x;
    }

    @Override
    public Vector1D distanceVector(Vector1D other) {
        return new Vector1D(other.x - this.x);
    }

    @Override
    public double distance(Vector1D other) {
        return Math.abs(other.x - this.x);
    }

    @Override
    public String toOutput() {
        return String.format("%.18f", x);
    }

    @Override
    public String toString() {
        return String.format("(x: %.18f)", x);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Vector1D other))
            return false;
        final double EPSILON = 1e-9;
        return Math.abs(this.x - other.x) < EPSILON;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(x);
    }

    @Override
    public Vector1D copy() {
        return new Vector1D(this.x());
    }

    @Override
    public double magnitude() {
        return Math.abs(x);
    }

    @Override
    public Vector1D normalize() {
        double magnitude = magnitude();
        if (magnitude == 0) {
            throw new IllegalStateException("Cannot normalize a zero vector.");
        }
        return new Vector1D(x / magnitude);
    }
}