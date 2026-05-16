package com.parwana.service;

import com.parwana.db.dao.CampDAOInterface;
import com.parwana.db.dao.RefugeeDAOInterface;
import com.parwana.db.factory.DAOFactory;
import com.parwana.model.Camp;
import com.parwana.model.Refugee;

import java.util.List;

import com.parwana.util.AppEventBus;

/**
 * [GRASP — High Cohesion] Service layer for camp allocation and capacity management.
 */
public class CampService {

    private final CampDAOInterface campDAO;
    private final RefugeeDAOInterface refugeeDAO;

    public CampService() {
        this.campDAO = DAOFactory.getCampDAO();
        this.refugeeDAO = DAOFactory.getRefugeeDAO();
    }

    /**
     * UC3: Allocate a verified refugee to a camp.
     *
     * @throws IllegalArgumentException if the camp has no available slots
     */
    public void allocateRefugeeToCamp(Refugee refugee, Camp camp) {
        if (!refugee.isEligibleForAllocation()) {
            throw new IllegalArgumentException(
                refugee.getFullName() + " is not eligible for allocation " +
                "(Status: " + refugee.getStatus() + ", Camp: " + refugee.getCampID() + ").");
        }
        if (!camp.hasAvailableSlot()) {
            throw new IllegalArgumentException(
                camp.getCampName() + " has no available slots (" +
                camp.getOccupancy() + "/" + camp.getCapacity() + ").");
        }
        refugeeDAO.assignCamp(refugee.getRefugeeID(), camp.getCampID());
        campDAO.incrementOccupancy(camp.getCampID());

        AppEventBus.publish(AppEventBus.STATS_CHANGED);
    }

    /**
     * UC11: Update camp capacity.
     *
     * @throws IllegalArgumentException if newCapacity is invalid
     */
    public void updateCampCapacity(Camp camp, int newCapacity) {
        if (newCapacity <= 0) {
            throw new IllegalArgumentException("Capacity must be a positive number.");
        }
        if (newCapacity < camp.getOccupancy()) {
            throw new IllegalArgumentException(
                "New capacity (" + newCapacity + ") cannot be less than current occupancy (" +
                camp.getOccupancy() + ").");
        }
        campDAO.updateCapacity(camp.getCampID(), newCapacity);
    }

    /**
     * Calculates overall camp saturation percentage.
     */
    public double calculateSaturation(List<Camp> camps) {
        if (camps == null || camps.isEmpty()) return 0;
        int totalOcc = 0, totalCap = 0;
        for (Camp c : camps) {
            totalOcc += c.getOccupancy();
            totalCap += c.getCapacity();
        }
        return totalCap > 0 ? (totalOcc * 100.0 / totalCap) : 0;
    }

    /**
     * Returns all verified refugees (ready for camp allocation).
     */
    public List<Refugee> getVerifiedRefugees() {
        return refugeeDAO.findByStatus("Verified");
    }

    /**
     * Returns all camps.
     */
    public List<Camp> getAllCamps() {
        return campDAO.findAll();
    }
}
