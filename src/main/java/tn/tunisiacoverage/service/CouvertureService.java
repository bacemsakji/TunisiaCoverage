package tn.tunisiacoverage.service;

import org.springframework.stereotype.Service;
import tn.tunisiacoverage.dao.ZoneDAO;
import tn.tunisiacoverage.model.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Orchestrates coverage verification:
 *  1. Bounding-box SQL pre-filter
 *  2. Haversine filtering
 *  3. Nearest-zone selection
 *  4. Atomic persistence
 */
@Service
public class CouvertureService {

    /** Maximum search radius for bounding-box pre-filter (km). */
    private static final double MAX_SEARCH_RADIUS_KM = 60.0;

    private final ZoneDAO    dao;
    private final GeoService geo;

    public CouvertureService(ZoneDAO dao, GeoService geo) {
        this.dao = dao;
        this.geo = geo;
    }

    // ── Public API ─────────────────────────────────────

    /**
     * Returns all zones that cover the given GPS point,
     * after bounding-box SQL pre-filter + Haversine exact check.
     */
    public List<ZoneAvecDistance> getZonesCouvertes(double lat, double lng) {
        double[] bbox = geo.boundingBox(lat, lng, MAX_SEARCH_RADIUS_KM);
        List<Zone> candidats = dao.findZonesInBbox(bbox[0], bbox[1], bbox[2], bbox[3]);
        return filtrerParDistance(lat, lng, candidats);
    }

    /**
     * Returns the closest zone among the covered ones, or empty.
     */
    public Optional<ZoneAvecDistance> getMeilleureZone(List<ZoneAvecDistance> zones) {
        return zones.stream().min(Comparator.comparingDouble(ZoneAvecDistance::getDistanceKm));
    }

    /**
     * Full coverage check: zones → sort by distance → build result DTO.
     */
    public ResultatCouverture verifierCouverture(double lat, double lng) {
        List<ZoneAvecDistance> zones = getZonesCouvertes(lat, lng);

        if (zones.isEmpty()) {
            return ResultatCouverture.nonCouvert();
        }

        List<ZoneAvecDistance> sorted = zones.stream()
                .sorted(Comparator.comparingDouble(ZoneAvecDistance::getDistanceKm))
                .toList();

        ZoneAvecDistance meilleure = getMeilleureZone(sorted).orElse(null);

        return new ResultatCouverture(true, sorted, meilleure);
    }

    /**
     * Persists the search record atomically; returns the generated ID.
     */
    public int sauvegarderRecherche(String adresse,
                                    Coordonnees coords,
                                    ResultatCouverture resultat) {
        String  statut  = "non_couvert";
        Integer zoneId  = null;

        if (resultat.isCouvert() && resultat.getMeilleureZone() != null) {
            ZoneAvecDistance mz = resultat.getMeilleureZone();
            statut = mz.getZone().getTypeReseau();
            zoneId = mz.getZone().getId();
        }

        Recherche recherche = new Recherche(adresse, coords.lat(), coords.lng(),
                                            statut, zoneId);
        int generatedId = dao.sauvegarder(recherche);
        recherche.setId(generatedId);   // ID assigned after INSERT
        return generatedId;
    }

    /** Returns all zones (for the map page). */
    public List<Zone> getToutesZones() {
        return dao.findAllZones();
    }

    // ── Private helpers ────────────────────────────────

    /**
     * Builds ZoneAvecDistance DTOs for zones whose radius covers the point.
     * Entity Zone is never mutated (DTO pattern).
     */
    private List<ZoneAvecDistance> filtrerParDistance(double lat, double lng,
                                                       List<Zone> zones) {
        List<ZoneAvecDistance> result = new ArrayList<>();
        for (Zone zone : zones) {
            double dist = geo.haversine(lat, lng, zone.getLatCentre(), zone.getLngCentre());
            if (dist <= zone.getRayonKm()) {
                result.add(new ZoneAvecDistance(zone, dist));
            }
        }
        return result;
    }
}
