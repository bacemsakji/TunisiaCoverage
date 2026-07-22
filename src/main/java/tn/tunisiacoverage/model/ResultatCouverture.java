package tn.tunisiacoverage.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DTO — Full coverage-check result returned to the controller.
 * Now includes operator list from the best zone.
 */
public class ResultatCouverture {

    private final boolean               couvert;
    private final List<ZoneAvecDistance> zones;
    private final ZoneAvecDistance       meilleureZone;

    public ResultatCouverture(boolean couvert,
                               List<ZoneAvecDistance> zones,
                               ZoneAvecDistance meilleureZone) {
        this.couvert       = couvert;
        this.zones         = zones;
        this.meilleureZone = meilleureZone;
    }

    public static ResultatCouverture nonCouvert() {
        return new ResultatCouverture(false, List.of(), null);
    }

    public boolean                isCouvert()        { return couvert; }
    public List<ZoneAvecDistance>  getZones()         { return zones; }
    public ZoneAvecDistance        getMeilleureZone() { return meilleureZone; }

    public Map<String, Object> toDict() {
        if (!couvert) return Map.of("couvert", false);

        Zone mz = meilleureZone.getZone();
        Map<String, Object> best = new LinkedHashMap<>();
        best.put("id",          mz.getId());
        best.put("nom",         mz.getNom());
        best.put("region",      mz.getRegion());
        best.put("type_reseau", mz.getTypeReseau());
        best.put("niveau",      mz.getNiveau());
        best.put("etoiles",     mz.getEtoiles());
        best.put("operateurs",  mz.getOperateurs());
        best.put("distance_km", Math.round(meilleureZone.getDistanceKm() * 100.0) / 100.0);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("couvert",        true);
        result.put("meilleure_zone", best);
        result.put("nombre_zones",   zones.size());
        return result;
    }
}
