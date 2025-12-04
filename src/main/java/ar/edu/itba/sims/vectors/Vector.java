package ar.edu.itba.sims.vectors;

public interface Vector<T extends Vector<T>> {
    T add(T other);

    T substract(T other);

    T multiply(double scalar);

    T divide(double scalar);

    double dot(T other);

    T distanceVector(T other);

    double distance(T other);

    default T zero() {
        return this.multiply(0.0);
    }

    double magnitude();

    T normalize();

    String toOutput();

    T copy();
}