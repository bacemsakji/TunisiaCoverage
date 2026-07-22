package tn.tunisiacoverage.model;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Entity — Search history record.
 */
public class Recherche {

    private Integer       id;           // set after INSERT (lastrowid)
    private final String  adresse;
    private final double  lat;
    private final double  lng;
    private final String  resultat;     // "fibre" | "5g" | "fibre_5g" | "non_couvert"
    private final Integer zoneId;
    private final LocalDateTime dateRecherche;

    public Recherche(String adresse, double lat, double lng,
                     String resultat, Integer zoneId) {
        this.adresse       = adresse;
        this.lat           = lat;
        this.lng           = lng;
        this.resultat      = resultat;
        this.zoneId        = zoneId;
        this.dateRecherche = LocalDateTime.now();
    }

    // ── Accessors ──────────────────────────────────────

    public Integer       getId()            { return id; }
    public void          setId(Integer id)  { this.id = id; }
    public String        getAdresse()       { return adresse; }
    public double        getLat()           { return lat; }
    public double        getLng()           { return lng; }
    public String        getResultat()      { return resultat; }
    public Integer       getZoneId()        { return zoneId; }
    public LocalDateTime getDateRecherche() { return dateRecherche; }

    /** Human-readable status label. */
    public String getStatut() {
        return switch (resultat) {
            case "fibre_5g" -> "Fibre + 5G disponibles";
            case "fibre"    -> "Fibre disponible";
            case "5g"       -> "5G disponible";
            default         -> "Non couvert";
        };
    }
}
