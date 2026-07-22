package tn.tunisiacoverage.service;

import org.springframework.stereotype.Service;
import tn.tunisiacoverage.dao.ZoneDAO;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Statistics service — aggregates zone and search metrics.
 */
@Service
public class StatService {

    private final ZoneDAO dao;

    public StatService(ZoneDAO dao) {
        this.dao = dao;
    }

    public int getTotalZones()      { return dao.getTotalZones(); }
    public int getTotalRecherches() { return dao.getTotalRecherches(); }
    public int getRegionsCount()    { return dao.getRegionsCount(); }

    public List<Map<String, Object>> getStatsByRegion() {
        return dao.getStatsByRegion();
    }

    /** Returns the full stats map sent to the /api/stats endpoint. */
    public Map<String, Object> getFullStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total_zones",      getTotalZones());
        stats.put("total_recherches", getTotalRecherches());
        stats.put("regions_count",    getRegionsCount());
        stats.put("by_region",        getStatsByRegion());
        return stats;
    }
}
