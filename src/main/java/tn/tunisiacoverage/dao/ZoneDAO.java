package tn.tunisiacoverage.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import tn.tunisiacoverage.model.Recherche;
import tn.tunisiacoverage.model.Zone;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data-access layer for Zones and Recherches (SQLite via JdbcTemplate).
 */
@Repository
public class ZoneDAO {

    private final JdbcTemplate jdbc;

    public ZoneDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ── Row mapper ─────────────────────────────────────

    private static final RowMapper<Zone> ZONE_MAPPER = (rs, rowNum) -> new Zone(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("region"),
            rs.getString("type_reseau"),
            Math.max(1, Math.min(5, rs.getInt("niveau"))),
            rs.getDouble("lat_centre"),
            rs.getDouble("lng_centre"),
            rs.getDouble("rayon_km"),
            rs.getString("operateurs")
    );

    private static final String SELECT_COLS = """
            SELECT id, nom, region, type_reseau, niveau,
                   lat_centre, lng_centre, rayon_km, operateurs
            """;

    // ── Zone queries ───────────────────────────────────

    public List<Zone> findAllZones() {
        return jdbc.query(SELECT_COLS + " FROM zones ORDER BY region, nom", ZONE_MAPPER);
    }

    /** SQL bounding-box pre-filter — avoids a full table scan. */
    public List<Zone> findZonesInBbox(double latMin, double latMax,
                                      double lngMin, double lngMax) {
        String sql = SELECT_COLS + """
                FROM   zones
                WHERE  lat_centre BETWEEN ? AND ?
                  AND  lng_centre BETWEEN ? AND ?
                """;
        return jdbc.query(sql, ZONE_MAPPER, latMin, latMax, lngMin, lngMax);
    }

    // ── Recherche insert ───────────────────────────────

    public int sauvegarder(Recherche recherche) {
        String sql = """
                INSERT INTO recherches (adresse, lat, lng, resultat, zone_id)
                VALUES (?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(conn -> {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, recherche.getAdresse());
            ps.setDouble(2, recherche.getLat());
            ps.setDouble(3, recherche.getLng());
            ps.setString(4, recherche.getResultat());
            if (recherche.getZoneId() != null) {
                ps.setInt(5, recherche.getZoneId());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return (key != null) ? key.intValue() : -1;
    }

    // ── Stats queries ──────────────────────────────────

    public int getTotalZones() {
        Integer c = jdbc.queryForObject("SELECT COUNT(*) FROM zones", Integer.class);
        return c != null ? c : 0;
    }

    public int getTotalRecherches() {
        Integer c = jdbc.queryForObject("SELECT COUNT(*) FROM recherches", Integer.class);
        return c != null ? c : 0;
    }

    public int getRegionsCount() {
        Integer c = jdbc.queryForObject(
                "SELECT COUNT(DISTINCT region) FROM zones", Integer.class);
        return c != null ? c : 0;
    }

    public List<Map<String, Object>> getStatsByRegion() {
        String sql = """
                SELECT
                    region,
                    COUNT(*)                           AS zones,
                    AVG(niveau)                        AS niveau_moy,
                    GROUP_CONCAT(DISTINCT type_reseau) AS types,
                    GROUP_CONCAT(DISTINCT operateurs)  AS ops
                FROM   zones
                GROUP  BY region
                ORDER  BY zones DESC
                """;

        return jdbc.query(sql, (rs, rowNum) -> {
            String typesRaw = rs.getString("types");
            List<String> types = (typesRaw != null)
                    ? List.of(typesRaw.split(",")) : List.of();

            String dominant;
            if (types.contains("fibre_5g")
                    || (types.contains("fibre") && types.contains("5g"))) {
                dominant = "fibre_5g";
            } else if (types.contains("fibre")) {
                dominant = "fibre";
            } else {
                dominant = "5g";
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("region",        rs.getString("region"));
            row.put("zones",         rs.getInt("zones"));
            row.put("niveau_moy",    Math.round(rs.getDouble("niveau_moy") * 10.0) / 10.0);
            row.put("type_dominant", dominant);
            return row;
        });
    }
}
