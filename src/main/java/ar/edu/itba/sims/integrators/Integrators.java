package ar.edu.itba.sims.integrators;

public enum Integrators {
    BEEMAN("Beeman"),
    VERLET("Verlet"),
    GEAR_PREDICTOR("Gear Predictor-Corrector");

    private final String name;

    Integrators(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
