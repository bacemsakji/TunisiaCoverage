package tn.tunisiacoverage.model;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Entity — Coverage zone.
 * Includes {@code operateurs} (comma-separated: "TT,Ooredoo,Orange").
 */
public class Zone {

    private final int          id;
    private final String       nom;
    private final String       region;
    private final String       typeReseau;   // "fibre" | "5g" | "fibre_5g"
    private final int          niveau;       // 1–5 (clamped at DAO read time)
    private final double       latCentre;
    private final double       lngCentre;
    private final double       rayonKm;
    private final List<String> operateurs;   // e.g. ["TT", "Ooredoo", "Orange"]

    public Zone(int id, String nom, String region, String typeReseau,
                int niveau, double latCentre, double lngCentre, double rayonKm,
                String operateurs) {
        this.id         = id;
        this.nom        = nom;
        this.region     = region;
        this.typeReseau = typeReseau;
        this.niveau     = Math.max(1, Math.min(5, niveau));
        this.latCentre  = latCentre;
        this.lngCentre  = lngCentre;
        this.rayonKm    = rayonKm;
        this.operateurs = (operateurs != null && !operateurs.isBlank())
                ? Arrays.asList(operateurs.split(","))
                : List.of();
    }

    // ── Accessors ──────────────────────────────────────

    public int           getId()         { return id; }
    public String        getNom()        { return nom; }
    public String        getRegion()     { return region; }
    public String        getTypeReseau() { return typeReseau; }
    public int           getNiveau()     { return niveau; }
    public double        getLatCentre()  { return latCentre; }
    public double        getLngCentre()  { return lngCentre; }
    public double        getRayonKm()    { return rayonKm; }
    public List<String>  getOperateurs() { return operateurs; }

    public String getEtoiles() {
        int n = Math.max(1, Math.min(5, niveau));
        return "★".repeat(n) + "☆".repeat(5 - n);
    }

    public Map<String, Object> toDict() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",          id);
        m.put("nom",         nom);
        m.put("region",      region);
        m.put("type_reseau", typeReseau);
        m.put("niveau",      niveau);
        m.put("etoiles",     getEtoiles());
        m.put("lat_centre",  latCentre);
        m.put("lng_centre",  lngCentre);
        m.put("rayon_km",    rayonKm);
        m.put("operateurs",  operateurs);
        return m;
    }
}
