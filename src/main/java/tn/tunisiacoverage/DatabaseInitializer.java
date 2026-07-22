package tn.tunisiacoverage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Initialises the SQLite database on startup (idempotent).
 *
 * Data sourced from real Tunisia network deployment intelligence:
 *   • Dual-tech hubs  (fibre_5g) — Tunis, Sousse, Sfax, Bizerte
 *   • 5G-primary zones           — Medinas, tourist gateways, suburban outskirts
 *   • Fibre-primary nodes        — Industrial parks, highway corridors, deep-south admin
 *
 * Operators: TT = Tunisie Telecom, OO = Ooredoo, OR = Orange
 *
 * Schema update: zones now includes an `operateurs` column.
 */
@Component
public class DatabaseInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final JdbcTemplate jdbc;

    public DatabaseInitializer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        createTables();
        seedZones();
    }

    // ── DDL ────────────────────────────────────────────

    private void createTables() {
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS zones (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom         TEXT    NOT NULL,
                    region      TEXT    NOT NULL,
                    type_reseau TEXT    NOT NULL CHECK(type_reseau IN ('fibre','5g','fibre_5g')),
                    niveau      INTEGER NOT NULL CHECK(niveau BETWEEN 1 AND 5),
                    lat_centre  REAL    NOT NULL,
                    lng_centre  REAL    NOT NULL,
                    rayon_km    REAL    NOT NULL,
                    operateurs  TEXT    NOT NULL DEFAULT ''
                )
                """);

        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS recherches (
                    id             INTEGER PRIMARY KEY AUTOINCREMENT,
                    adresse        TEXT    NOT NULL,
                    lat            REAL    NOT NULL,
                    lng            REAL    NOT NULL,
                    resultat       TEXT    NOT NULL,
                    zone_id        INTEGER REFERENCES zones(id),
                    date_recherche TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """);
    }

    // ── Seed data ──────────────────────────────────────
    // Columns: nom, region, type_reseau, niveau, lat, lng, rayon_km, operateurs

    private static final Object[][] ZONES_SEED = {

        // ════════════════════════════════════════════════
        // CATEGORY 1 — DUAL-TECH HUBS (fibre_5g)
        // Dense FTTH + peak 5G macro-cell overlap
        // ════════════════════════════════════════════════

        // ── Grand Tunis ───────────────────────────────
        // Berges du Lac 1 & 2: financial district, densest dual-infra in Tunisia
        {"Berges du Lac 1",       "Tunis",    "fibre_5g", 5, 36.8334, 10.2298, 2.0, "TT,Ooredoo,Orange"},
        {"Berges du Lac 2",       "Tunis",    "fibre_5g", 5, 36.8399, 10.2356, 2.0, "TT,Ooredoo,Orange"},
        // Centre Urbain Nord: planned urban grid, ultra-dense FTTH
        {"Centre Urbain Nord",    "Tunis",    "fibre_5g", 5, 36.8489, 10.1919, 2.0, "TT,Ooredoo"},
        // Traditional CBD and residential hubs
        {"Tunis Centre",          "Tunis",    "fibre_5g", 5, 36.8190, 10.1658, 3.0, "TT,Ooredoo,Orange"},
        {"Ariana Centre",         "Tunis",    "fibre_5g", 5, 36.8623, 10.1939, 2.5, "TT,Ooredoo"},
        {"La Marsa",              "Tunis",    "fibre_5g", 5, 36.8780, 10.3228, 2.5, "TT,Ooredoo,Orange"},
        {"El Menzah",             "Tunis",    "fibre_5g", 4, 36.8450, 10.1800, 2.0, "TT,Ooredoo"},
        {"Carthage",              "Tunis",    "fibre_5g", 4, 36.8531, 10.3236, 2.0, "TT,Ooredoo"},
        {"Sidi Bou Saïd",         "Tunis",    "fibre_5g", 4, 36.8681, 10.3417, 1.5, "TT,Orange"},
        // La Goulette: fiber-strong, 5G catching up
        {"La Goulette",           "Tunis",    "fibre",    4, 36.8183, 10.3050, 2.0, "TT,Ooredoo"},
        {"Ben Arous",             "Tunis",    "fibre",    3, 36.7533, 10.2280, 2.5, "TT,Ooredoo"},
        {"Bardo",                 "Tunis",    "fibre",    3, 36.8094, 10.1406, 1.8, "TT"},
        {"Manouba",               "Tunis",    "5g",       3, 36.8100, 10.0980, 2.5, "Ooredoo,Orange"},

        // ── Sousse coastal & academic hub ─────────────
        // Sahloul: hospital + university district, exemplary dual coverage
        {"Sahloul",               "Sousse",   "fibre_5g", 5, 35.8413, 10.5977, 2.5, "TT,Ooredoo"},
        // Port El Kantaoui: tourist marina with enterprise-grade infra
        {"Port El Kantaoui",      "Sousse",   "fibre_5g", 4, 35.8908, 10.5874, 2.5, "TT,Ooredoo,Orange"},
        {"Sousse Centre",         "Sousse",   "fibre_5g", 4, 35.8256, 10.6366, 3.0, "TT,Ooredoo"},
        {"Sousse Nord",           "Sousse",   "fibre",    3, 35.8600, 10.6200, 2.0, "TT"},
        {"Hammam Sousse",         "Sousse",   "fibre",    3, 35.8580, 10.5900, 1.5, "TT,Ooredoo"},

        // ── Sfax economic capital ─────────────────────
        // Commercial districts: robust overlapping corporate infra
        {"Sfax Centre",           "Sfax",     "fibre_5g", 5, 34.7406, 10.7603, 3.0, "TT,Ooredoo"},
        // Sakiet Ezzit: active industrial-residential hybrid zone
        {"Sakiet Ezzit",          "Sfax",     "fibre_5g", 4, 34.7617, 10.7206, 2.5, "TT,Ooredoo"},
        {"Sfax Nord",             "Sfax",     "fibre",    3, 34.7700, 10.7450, 2.0, "TT"},

        // ── Bizerte — Medusa submarine cable landing ──
        // Medusa cable (8,700 km, live late 2025): massive terrestrial backhaul upgrade
        // → operators deployed dense 5G grid to exploit new capacity
        {"Bizerte Centre",        "Bizerte",  "fibre_5g", 5, 37.2744,  9.8739, 3.0, "TT,Ooredoo"},
        {"Bizerte Nord",          "Bizerte",  "fibre_5g", 4, 37.2950,  9.8600, 2.0, "TT,Ooredoo"},
        {"Menzel Bourguiba",      "Bizerte",  "fibre_5g", 3, 37.1522,  9.7836, 2.0, "TT"},
        {"Mateur",                "Bizerte",  "fibre_5g", 3, 37.0458,  9.6644, 2.0, "TT"},

        // ── Nabeul / Hammamet ─────────────────────────
        {"Hammamet",              "Nabeul",   "fibre_5g", 4, 36.4000, 10.6200, 3.0, "TT,Ooredoo,Orange"},
        {"Nabeul Centre",         "Nabeul",   "fibre_5g", 3, 36.4561, 10.7376, 2.5, "TT,Ooredoo"},

        // ════════════════════════════════════════════════
        // CATEGORY 2 — 5G PRIMARY (Mobile-dominant)
        // Fiber trenching blocked by historical/structural constraints
        // or area served by 5G Fixbox alternatives
        // ════════════════════════════════════════════════

        // ── Historic Medinas — thick walls block fiber trenching ──
        // 5G antennas on perimeters deliver broadband-class speeds inside
        {"Médina de Tunis",       "Tunis",    "5g",       4, 36.7990, 10.1709, 1.2, "TT,Ooredoo"},
        {"Médina de Sfax",        "Sfax",     "5g",       3, 34.7379, 10.7600, 1.5, "Ooredoo,Orange"},
        {"Médina de Kairouan",    "Kairouan", "5g",       3, 35.6745, 10.1018, 1.0, "Ooredoo"},

        // ── Kairouan — 5G dominant city ───────────────
        {"Kairouan Centre",       "Kairouan", "5g",       3, 35.6781, 10.0961, 3.0, "TT,Ooredoo"},

        // ── Tourist & desert gateways ─────────────────
        // Seasonal tourist traffic handled by 5G; no residential FTTH viability
        {"Tozeur",                "Tozeur",   "5g",       3, 33.9197,  8.1335, 3.0, "Ooredoo,Orange"},
        {"Douz",                  "Kébili",   "5g",       2, 33.4565,  9.0193, 2.5, "Ooredoo"},
        // Djerba outside major hotel complexes
        {"Djerba Ville",          "Médenine", "5g",       3, 33.8076, 10.8451, 3.5, "Ooredoo,Orange"},
        {"Zarzis",                "Médenine", "5g",       2, 33.5039, 11.1122, 2.0, "Ooredoo"},

        // ── Suburban outskirts — 5G signal ahead of FTTH lines ──
        {"Nabeul Outskirts",      "Nabeul",   "5g",       2, 36.5000, 10.7600, 3.0, "Ooredoo,Orange"},
        {"Mahdia Outskirts",      "Mahdia",   "5g",       2, 35.5250, 11.0750, 3.0, "Ooredoo"},
        {"Béja Outskirts",        "Béja",     "5g",       2, 36.7500,  9.2000, 3.0, "Ooredoo,Orange"},
        {"Jendouba Outskirts",    "Jendouba", "5g",       2, 36.5200,  8.7900, 2.5, "Ooredoo"},

        // ════════════════════════════════════════════════
        // CATEGORY 3 — FIBRE PRIMARY (Wired-dominant)
        // Enterprise-grade FOA leased lines; consumer 5G still rolling out
        // ════════════════════════════════════════════════

        // ── El Ghazala Technopark — Tunisia's Silicon Valley ──
        // Dedicated dark-fiber cross-connects; Orange & TT enterprise leased lines
        {"El Ghazala Technopark", "Ariana",   "fibre",    5, 36.8880, 10.1700, 1.5, "TT,Orange"},

        // ── Industrial & tech parks ───────────────────
        // Enterprise FOA backbone; consumer 5G not yet saturated
        {"Zone Industrielle Sfax","Sfax",     "fibre",    3, 34.7100, 10.7750, 2.0, "TT"},
        {"Zone Industrielle Gabès","Gabès",   "fibre",    3, 33.8750, 10.0900, 2.0, "TT"},
        {"Zone Industrielle Gafsa","Gafsa",   "fibre",    2, 34.4150,  8.7900, 1.5, "TT"},

        // ── Gabès & Gafsa city centers ─────────────────
        {"Gabès Centre",          "Gabès",    "5g",       3, 33.8881, 10.0975, 2.5, "TT,Ooredoo"},
        {"Gafsa Centre",          "Gafsa",    "5g",       2, 34.4250,  8.7842, 2.5, "TT,Ooredoo"},

        // ── Coastal fibre cities ──────────────────────
        {"Monastir Centre",       "Monastir", "fibre",    3, 35.7643, 10.8113, 2.5, "TT"},
        {"Mahdia Centre",         "Mahdia",   "fibre",    3, 35.5047, 11.0622, 2.0, "TT"},

        // ── National highway fibre corridors ──────────
        // Sfax–Gabès and Medenine–Ras Jedir: government + Tunisie Autoroutes backbone
        {"Corridor Sfax–Gabès",   "Sfax",     "fibre",    2, 34.2700, 10.4200, 5.0, "TT"},
        {"Corridor Médenine–RJ",  "Médenine", "fibre",    2, 33.1500, 10.8000, 5.0, "TT"},

        // ── Deep-south admin fiber nodes ──────────────
        // National fiber links to government buildings & banks;
        // consumer 5G gradually rolling out
        {"Béja Centre",           "Béja",     "fibre",    2, 36.7256,  9.1817, 2.0, "TT"},
        {"Siliana Centre",        "Siliana",  "fibre",    2, 36.0850,  9.3706, 1.5, "TT"},
        {"Kasserine Centre",      "Kasserine","fibre",    2, 35.1676,  8.8365, 2.0, "TT"},
        {"Sidi Bouzid Centre",    "Sidi Bouzid","fibre",  2, 35.0382,  9.4849, 2.0, "TT"},
        {"Kébili Centre",         "Kébili",   "fibre",    2, 33.7042,  8.9693, 1.5, "TT"},
        {"Médenine Centre",       "Médenine", "fibre",    2, 33.3549, 10.5055, 2.0, "TT"},
        {"Tataouine Centre",      "Tataouine","fibre",    2, 32.9211, 10.4507, 1.5, "TT"},
    };

    private void seedZones() {
        Integer existing = jdbc.queryForObject("SELECT COUNT(*) FROM zones", Integer.class);
        if (existing != null && existing > 0) {
            log.info("[init_db] DB already seeded ({} zones).", existing);
            return;
        }

        String sql = """
                INSERT INTO zones
                    (nom, region, type_reseau, niveau, lat_centre, lng_centre, rayon_km, operateurs)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        for (Object[] row : ZONES_SEED) {
            jdbc.update(sql, row[0], row[1], row[2], row[3],
                             row[4], row[5], row[6], row[7]);
        }
        log.info("[init_db] {} zones inserted.", ZONES_SEED.length);
    }
}
