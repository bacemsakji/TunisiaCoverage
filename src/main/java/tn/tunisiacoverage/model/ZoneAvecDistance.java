package tn.tunisiacoverage.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DTO — Zone + computed Haversine distance.
 * Keeps Zone entity immutable (no mutation pattern).
 */
public class ZoneAvecDistance {

    private final Zone   zone;
    private final double distanceKm;

    public ZoneAvecDistance(Zone zone, double distanceKm) {
        this.zone       = zone;
        this.distanceKm = distanceKm;
    }

    public Zone   getZone()       { return zone; }
    public double getDistanceKm() { return distanceKm; }

    public Map<String, Object> toDict() {
        Map<String, Object> m = new LinkedHashMap<>(zone.toDict());
        m.put("distance_km", Math.round(distanceKm * 100.0) / 100.0);
        return m;
    }
}
