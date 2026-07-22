package tn.tunisiacoverage.model;

/**
 * Value Object — GPS coordinates.
 * Immutable Java record (mirrors Python frozen dataclass).
 */
public record Coordonnees(double lat, double lng, boolean valide) {

    /** Factory: returns an invalid (sentinel) coordinate. */
    public static Coordonnees invalide() {
        return new Coordonnees(0.0, 0.0, false);
    }

    @Override
    public String toString() {
        return String.format("Coordonnees(lat=%.4f, lng=%.4f, valide=%b)", lat, lng, valide);
    }
}
