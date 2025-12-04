package ar.edu.itba.sims.integrators;

import java.lang.reflect.Array;
import java.util.function.Supplier;

import ar.edu.itba.sims.helpers.Pair;
import ar.edu.itba.sims.vectors.Vector;

public class Gear<V extends Vector<V>> extends Integrator<V> {

    private final static Double[] NON_DEPENDENT_FACTORS = { 3.0 / 20.0, 251.0 / 360.0, 1.0, 11.0 / 18.0, 1.0 / 6.0,
            1.0 / 60.0 };

    private final static Double[] DEPENDENT_FACTORS = { 3.0 / 16.0, 251.0 / 360.0, 1.0, 11.0 / 18.0, 1.0 / 6.0,
            1.0 / 60.0 };

    private final Double[] factors;

    private V[] derivatives;
    private V[] predictedDerivatives;
    private V deltaR2;

    private V nextPosition;
    private V nextVelocity;
    private V nextAcceleration;

    public Gear(
            double deltaT,
            V initialPosition,
            V initialVelocity,
            V initialAcceleration,
            boolean speedDependentAcceleration,
            V[] derivatives,
            Supplier<V> accelerationFunction) {

        super(deltaT, initialPosition, initialVelocity, initialAcceleration, accelerationFunction);
        this.derivatives = derivatives;
        this.factors = speedDependentAcceleration ? DEPENDENT_FACTORS : NON_DEPENDENT_FACTORS;
        this.predictedDerivatives = predictDerivatives();
        updateDeltaR2();
    }

    public V[] getDerivatives() {
        return derivatives;
    }

    public V[] getPredictedDerivatives() {
        return predictedDerivatives;
    }

    @SuppressWarnings("unchecked")
    public V[] getFutureDerivatives() {
        V[] future = (V[]) Array.newInstance(derivatives[0].getClass(), derivatives.length);
        for (int i = 0; i < derivatives.length; i++) {
            future[i] = predictedDerivatives[i]
                    .add(deltaR2.multiply((factors[i] * factorial(i)) / Math.pow(getDeltaT(), i)));
        }
        return future;
    }

    public void setDerivatives(V[] derivatives) {
        this.derivatives = derivatives;
        this.predictedDerivatives = predictDerivatives();
        updateDeltaR2();
    }

    private void updateDeltaR2() {
        V actualAcceleration = getAccelerationFunction().get();
        V deltaA = actualAcceleration.substract(predictedDerivatives[2]); // a(t) - a_p(t)
        this.deltaR2 = deltaA.multiply(getDeltaT() * getDeltaT() / 2.0);
    }

    private int factorial(int n) {
        if (n <= 1)
            return 1;
        return n * factorial(n - 1);
    }

    private V predictDerivative(int order) {
        V result = derivatives[order];
        for (int i = order + 1; i < derivatives.length; i++) {
            result = result.add(derivatives[i].multiply(Math.pow(getDeltaT(), i - order) / factorial(i - order)));
        }

        return result;
    }

    @SuppressWarnings("unchecked")
    private V[] predictDerivatives() {
        V[] predicted = (V[]) Array.newInstance(derivatives[0].getClass(), derivatives.length);
        for (int i = 0; i < derivatives.length; i++) {
            predicted[i] = predictDerivative(i);
        }
        return predicted;
    }

    @Override
    public Pair<V, V> predict() {
        nextPosition = predictedDerivatives[0].add(deltaR2.multiply(factors[0]));
        nextVelocity = predictedDerivatives[1].add(deltaR2.multiply(factors[1] / getDeltaT()));
        nextAcceleration = predictedDerivatives[2].add(deltaR2.multiply(factors[2] * 2 / (getDeltaT() * getDeltaT())));

        return new Pair<>(predictedDerivatives[0].copy(), predictedDerivatives[1].copy());
    }

    @Override
    public void evaluate() {
        setDerivatives(getFutureDerivatives());
    }

    @Override
    public void correct() {
        setPosition(nextPosition);
        setVelocity(nextVelocity);
        setAcceleration(nextAcceleration);
    }

    @Override
    public void restart(V position, V velocity, V acceleration) {
        setPosition(position);
        setVelocity(velocity);
        setAcceleration(acceleration);
        this.derivatives[0] = position;
        this.derivatives[1] = velocity;
        this.derivatives[2] = acceleration;
        for (int i = 3; i < derivatives.length; i++) {
            this.derivatives[i] = derivatives[i].multiply(0);
        }
        this.predictedDerivatives = predictDerivatives();
        updateDeltaR2();
    }
}