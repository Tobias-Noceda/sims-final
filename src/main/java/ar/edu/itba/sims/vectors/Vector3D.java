
package ar.edu.itba.sims.vectors;

public record Vector3D(double x, double y, double z) implements Vector<Vector3D> {

    @Override
    public Vector3D add(Vector3D other) {
        return new Vector3D(this.x + other.x, this.y + other.y, this.z + other.z);
    }

    @Override
    public Vector3D substract(Vector3D other) {
        return new Vector3D(this.x - other.x, this.y - other.y, this.z - other.z);
    }

    @Override
    public Vector3D multiply(double scalar) {
        return new Vector3D(this.x * scalar, this.y * scalar, this.z * scalar);
    }

    @Override
    public Vector3D divide(double scalar) {
        if (scalar == 0) {
            throw new IllegalArgumentException("Division by zero is not allowed.");
        }
        return new Vector3D(this.x / scalar, this.y / scalar, this.z / scalar);
    }

    @Override
    public double dot(Vector3D other) {
        return this.x * other.x + this.y * other.y + this.z * other.z;
    }

    @Override
    public Vector3D distanceVector(Vector3D other) {
        return new Vector3D(other.x - this.x, other.y - this.y, other.z - this.z);
    }

    @Override
    public double distance(Vector3D other) {
        Vector3D diff = distanceVector(other);
        return Math.sqrt(diff.x * diff.x + diff.y * diff.y + diff.z * diff.z);
    }

    @Override
    public String toOutput() {
        return String.format("%.18f;%.18f;%.18f", x, y, z);
    }

    @Override
    public String toString() {
        return String.format("(x: %.18f, y: %.18f, z: %.18f)", x, y, z);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Vector3D other))
            return false;
        final double EPSILON = 1e-9;
        return Math.abs(this.x - other.x) < EPSILON && Math.abs(this.y - other.y) < EPSILON
                && Math.abs(this.z - other.z) < EPSILON;
    }

    @Override
    public int hashCode() {
        int result = Double.hashCode(x);
        result = 31 * result + Double.hashCode(y);
        result = 31 * result + Double.hashCode(z);
        return result;
    }

    @Override
    public Vector3D copy() {
        return new Vector3D(this.x(), this.y(), this.z());
    }

    @Override
    public double magnitude() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    @Override
    public Vector3D normalize() {
        double magnitude = magnitude();
        if (magnitude == 0) {
            throw new IllegalStateException("Cannot normalize a zero vector.");
        }
        return new Vector3D(x / magnitude, y / magnitude, z / magnitude);
    }
}
