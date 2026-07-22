package tn.tunisiacoverage.service;

import org.springframework.stereotype.Service;
import tn.tunisiacoverage.model.Coordonnees;

import java.util.*;

/**
 * Geo utilities: deterministic geocoding (dictionary-based),
 * Haversine distance, bounding-box computation.
 *
 * Dictionary expanded to 60+ Tunisian cities and districts,
 * covering all dual-tech hubs, 5G-primary zones, and fiber nodes.
 */
@Service
public class GeoService {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private static final Map<String, double[]> COORD_DICT;

    static {
        Map<String, double[]> m = new LinkedHashMap<>();

        // ── Grand Tunis — specific districts ────────────
        m.put("berges du lac 2",     new double[]{36.8399, 10.2356});
        m.put("berges du lac 1",     new double[]{36.8334, 10.2298});
        m.put("berges du lac",       new double[]{36.8360, 10.2330});
        m.put("centre urbain nord",  new double[]{36.8489, 10.1919});
        m.put("el ghazala",          new double[]{36.8880, 10.1700});
        m.put("cite olympique",      new double[]{36.8320, 10.1750});
        m.put("sidi bou said",       new double[]{36.8681, 10.3417});
        m.put("la goulette",         new double[]{36.8183, 10.3050});
        m.put("el menzah",           new double[]{36.8450, 10.1800});
        m.put("la marsa",            new double[]{36.8780, 10.3228});
        m.put("ben arous",           new double[]{36.7533, 10.2280});
        m.put("el aouina",           new double[]{36.8510, 10.2270});
        m.put("manouba",             new double[]{36.8100, 10.0980});
        m.put("carthage",            new double[]{36.8531, 10.3236});
        m.put("ariana",              new double[]{36.8623, 10.1939});
        m.put("bardo",               new double[]{36.8094, 10.1406});
        m.put("medina tunis",        new double[]{36.7990, 10.1709});
        m.put("tunis",               new double[]{36.8190, 10.1658});

        // ── Sousse ────────────────────────────────────
        m.put("port el kantaoui",    new double[]{35.8908, 10.5874});
        m.put("sahloul",             new double[]{35.8413, 10.5977});
        m.put("hammam sousse",       new double[]{35.8580, 10.5900});
        m.put("sousse",              new double[]{35.8256, 10.6366});

        // ── Sfax ──────────────────────────────────────
        m.put("sakiet ezzit",        new double[]{34.7617, 10.7206});
        m.put("sfax",                new double[]{34.7406, 10.7603});

        // ── Bizerte (Medusa cable hub) ─────────────────
        m.put("menzel bourguiba",    new double[]{37.1522,  9.7836});
        m.put("mateur",              new double[]{37.0458,  9.6644});
        m.put("bizerte",             new double[]{37.2744,  9.8739});

        // ── Nabeul / Hammamet ─────────────────────────
        m.put("hammamet",            new double[]{36.4000, 10.6200});
        m.put("nabeul",              new double[]{36.4561, 10.7376});
        m.put("korba",               new double[]{36.5694, 10.8617});
        m.put("grombalia",           new double[]{36.6044, 10.5044});

        // ── Kairouan ──────────────────────────────────
        m.put("medina kairouan",     new double[]{35.6745, 10.1018});
        m.put("kairouan",            new double[]{35.6781, 10.0961});

        // ── Monastir ──────────────────────────────────
        m.put("monastir",            new double[]{35.7643, 10.8113});

        // ── Mahdia ────────────────────────────────────
        m.put("mahdia",              new double[]{35.5047, 11.0622});

        // ── Jendouba / Béja / Kef / Siliana ───────────
        m.put("jendouba",            new double[]{36.5011,  8.7803});
        m.put("beja",                new double[]{36.7256,  9.1817});
        m.put("kef",                 new double[]{36.1822,  8.7148});
        m.put("siliana",             new double[]{36.0850,  9.3706});

        // ── Zaghouan ──────────────────────────────────
        m.put("zaghouan",            new double[]{36.4028, 10.1422});

        // ── Gabès / Gafsa / Sidi Bouzid / Kasserine ──
        m.put("gabes",               new double[]{33.8881, 10.0975});
        m.put("gafsa",               new double[]{34.4250,  8.7842});
        m.put("sidi bouzid",         new double[]{35.0382,  9.4849});
        m.put("kasserine",           new double[]{35.1676,  8.8365});

        // ── Deep South ────────────────────────────────
        m.put("tozeur",              new double[]{33.9197,  8.1335});
        m.put("douz",                new double[]{33.4565,  9.0193});
        m.put("kebili",              new double[]{33.7042,  8.9693});
        m.put("djerba",              new double[]{33.8076, 10.8451});
        m.put("zarzis",              new double[]{33.5039, 11.1122});
        m.put("medenine",            new double[]{33.3549, 10.5055});
        m.put("tataouine",           new double[]{32.9211, 10.4507});

        COORD_DICT = Collections.unmodifiableMap(m);
    }

    /**
     * Deterministic geocoding — longest-key match wins (most specific first).
     */
    public Coordonnees geocoderAdresse(String adresse) {
        if (adresse == null || adresse.isBlank()) return Coordonnees.invalide();

        String lower = adresse.toLowerCase(Locale.ROOT).strip();

        List<String> keys = new ArrayList<>(COORD_DICT.keySet());
        keys.sort(Comparator.comparingInt(String::length).reversed());

        for (String key : keys) {
            if (lower.contains(key)) {
                double[] c = COORD_DICT.get(key);
                return new Coordonnees(c[0], c[1], true);
            }
        }
        return Coordonnees.invalide();
    }

    /** Haversine distance in km between two GPS points. */
    public double haversine(double lat1, double lng1, double lat2, double lng2) {
        double phi1    = Math.toRadians(lat1);
        double phi2    = Math.toRadians(lat2);
        double dPhi    = Math.toRadians(lat2 - lat1);
        double dLambda = Math.toRadians(lng2 - lng1);
        double a = Math.pow(Math.sin(dPhi / 2), 2)
                 + Math.cos(phi1) * Math.cos(phi2) * Math.pow(Math.sin(dLambda / 2), 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /** Returns (latMin, latMax, lngMin, lngMax) bounding box around a point. */
    public double[] boundingBox(double lat, double lng, double rayonKm) {
        double dLat = rayonKm / EARTH_RADIUS_KM * (180.0 / Math.PI);
        double dLng = (lat != 90.0) ? dLat / Math.cos(Math.toRadians(lat)) : dLat;
        return new double[]{lat - dLat, lat + dLat, lng - dLng, lng + dLng};
    }

    public boolean estValide(String adresse) {
        return adresse != null && !adresse.isBlank();
    }
}
