package tn.tunisiacoverage.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.tunisiacoverage.model.Coordonnees;
import tn.tunisiacoverage.model.ResultatCouverture;
import tn.tunisiacoverage.model.Zone;
import tn.tunisiacoverage.service.CouvertureService;
import tn.tunisiacoverage.service.GeoService;
import tn.tunisiacoverage.service.StatService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST API — mirrors the three Flask endpoints:
 *   POST /api/verifier
 *   GET  /api/zones
 *   GET  /api/stats
 */
@RestController
@RequestMapping("/api")
public class CouvertureController {

    private final CouvertureService couvertureService;
    private final StatService       statService;
    private final GeoService        geoService;

    public CouvertureController(CouvertureService couvertureService,
                                 StatService statService,
                                 GeoService geoService) {
        this.couvertureService = couvertureService;
        this.statService       = statService;
        this.geoService        = geoService;
    }

    // ── POST /api/verifier ─────────────────────────────

    @PostMapping("/verifier")
    public ResponseEntity<Map<String, Object>> verifier(
            @RequestBody(required = false) Map<String, String> body) {

        String adresse = (body != null && body.get("adresse") != null)
                ? body.get("adresse").strip()
                : "";

        if (!geoService.estValide(adresse)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "erreur", "Adresse vide ou invalide",
                    "code", 400
            ));
        }

        Coordonnees coords = geoService.geocoderAdresse(adresse);
        if (!coords.valide()) {
            return ResponseEntity.status(404).body(Map.of(
                    "erreur",  "Adresse non reconnue. Essayez : Tunis, Sfax, Sousse, La Marsa…",
                    "adresse", adresse,
                    "code",    404
            ));
        }

        try {
            ResultatCouverture resultat = couvertureService.verifierCouverture(
                    coords.lat(), coords.lng());
            int rechercheId = couvertureService.sauvegarderRecherche(adresse, coords, resultat);

            Map<String, Object> coordMap = new LinkedHashMap<>();
            coordMap.put("lat", Math.round(coords.lat() * 10000.0) / 10000.0);
            coordMap.put("lng", Math.round(coords.lng() * 10000.0) / 10000.0);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("adresse",      adresse);
            response.put("coordonnees",  coordMap);
            response.put("resultat",     resultat.toDict());
            response.put("recherche_id", rechercheId);
            response.put("code",         200);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "erreur", "Erreur serveur : " + e.getMessage(),
                    "code",   500
            ));
        }
    }

    // ── GET /api/zones ─────────────────────────────────

    @GetMapping("/zones")
    public ResponseEntity<?> getZones() {
        try {
            List<Zone> zones = couvertureService.getToutesZones();
            return ResponseEntity.ok(zones.stream().map(Zone::toDict).toList());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ── GET /api/stats ─────────────────────────────────

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        try {
            return ResponseEntity.ok(statService.getFullStats());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("erreur", e.getMessage()));
        }
    }
}
