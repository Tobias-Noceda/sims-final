package ar.edu.itba.sims.vectors;

public record Vector2D(double x, double y) implements Vector<Vector2D> {

    @Override
    public Vector2D add(Vector2D other) {
        return new Vector2D(this.x + other.x, this.y + other.y);
    }

    @Override
    public Vector2D substract(Vector2D other) {
        return new Vector2D(this.x - other.x, this.y - other.y);
    }

    @Override
    public Vector2D multiply(double scalar) {
        return new Vector2D(this.x * scalar, this.y * scalar);
    }

    @Override
    public Vector2D divide(double scalar) {
        if (scalar == 0) {
            throw new IllegalArgumentException("Division by zero is not allowed.");
        }
        return new Vector2D(this.x / scalar, this.y / scalar);
    }

    @Override
    public double dot(Vector2D other) {
        return this.x * other.x + this.y * other.y;
    }

    @Override
    public Vector2D distanceVector(Vector2D other) {
        return new Vector2D(other.x - this.x, other.y - this.y);
    }

    @Override
    public double distance(Vector2D other) {
        Vector2D diff = distanceVector(other);
        return Math.sqrt(diff.x * diff.x + diff.y * diff.y);
    }

    public double distanceTo(Vector2D other, double width, double height, boolean isPeriodic) {
        double dx = other.x - this.x;
        double dy = other.y - this.y;

        if (isPeriodic) {
            if (dx > width / 2) {
                dx -= width;
            } else if (dx < -width / 2) {
                dx += width;
            }

            if (dy > height / 2) {
                dy -= height;
            } else if (dy < -height / 2) {
                dy += height;
            }
        }

        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String toOutput() {
        return String.format("%.18f;%.18f", x, y);
    }

    @Override
    public String toString() {
        return String.format("(x: %.18f, y: %.18f)", x, y);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Vector2D other))
            return false;
        final double EPSILON = 1e-9;
        return Math.abs(this.x - other.x) < EPSILON && Math.abs(this.y - other.y) < EPSILON;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(x) * 31 + Double.hashCode(y);
    }

    @Override
    public Vector2D copy() {
        return new Vector2D(this.x(), this.y());
    }

    @Override
    public double magnitude() {
        return Math.sqrt(x * x + y * y);
    }

    @Override
    public Vector2D normalize() {
        double module = magnitude();
        return new Vector2D(this.x() / module, this.y() / module);
    }
}