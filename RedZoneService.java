package com.parwana.service;

import com.parwana.db.dao.*;
import com.parwana.db.factory.DAOFactory;
import com.parwana.model.RedZoneArea;

import java.time.LocalDateTime;

/**
 * [GRASP — High Cohesion] Service layer for red-zone management and dashboard metrics.
 */
public class RedZoneService {

    private final RedZoneAreaDAOInterface rzDAO;
    private final RefugeeDAOInterface refugeeDAO;
    private final CampDAOInterface campDAO;
    private final FundSourceDAOInterface fundSourceDAO;

    public RedZoneService() {
        this.rzDAO = DAOFactory.getRedZoneAreaDAO();
        this.refugeeDAO = DAOFactory.getRefugeeDAO();
        this.campDAO = DAOFactory.getCampDAO();
        this.fundSourceDAO = DAOFactory.getFundSourceDAO();
    }

    /**
     * Generates the next unique red-zone area ID.
     */
    public String generateNextID() {
        return String.format("RZ-%03d", rzDAO.getCount() + 1);
    }

    /**
     * UC10: Commit a red-zone designation.
     */
    public RedZoneArea commitRedZone(String areaName, String severity) {
        String id = generateNextID();
        RedZoneArea rz = new RedZoneArea(id, areaName, severity, 0,
            "Designated via Command Center", LocalDateTime.now());
        rzDAO.create(rz);
        return rz;
    }

    /**
     * Aggregates all dashboard metrics into a single DTO.
     */
    public DashboardMetrics loadDashboardMetrics() {
        int refugeeCount = refugeeDAO.getCount();
        int campCount = campDAO.getCount();
        double totalFunding = fundSourceDAO.getTotalBalance();
        int rzCount = rzDAO.getCount();
        return new DashboardMetrics(refugeeCount, campCount, totalFunding, rzCount);
    }
}
