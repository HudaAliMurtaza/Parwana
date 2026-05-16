package com.parwana.service;

import com.parwana.db.RefugeeDAO;
import com.parwana.db.dao.RefugeeDAOInterface;
import com.parwana.db.factory.DAOFactory;
import com.parwana.model.Refugee;

import java.time.LocalDate;

import com.parwana.util.AppEventBus;

/**
 * [GRASP — High Cohesion] Service layer for refugee registration and verification.
 * Extracts business logic (validation, ID generation, duplicate checks) from
 * controllers.
 */
public class RefugeeService {

    private final RefugeeDAOInterface refugeeDAO;

    public RefugeeService() {
        this.refugeeDAO = DAOFactory.getRefugeeDAO();
    }

    /**
     * Generates the next unique refugee ID based on current count.
     */
    public String generateNextID() {
        int count = refugeeDAO.getCount() + 1;
        return String.format("AFG-2026-%04d-X", count);
    }

    /**
     * UC1: Register a new refugee.
     * Validates fields, checks for duplicate CNIC, and persists.
     *
     * @return the created Refugee with its generated ID
     * @throws IllegalArgumentException if validation fails
     */
    public Refugee registerRefugee(String fullName, String cnic, LocalDate dob,
            String gender, int familySize) {
        // Validate compulsory fields
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full Name is required.");
        }
        if (cnic == null || cnic.trim().isEmpty()) {
            throw new IllegalArgumentException("CNIC is required.");
        }

        // Check duplicate CNIC
        Refugee existing = refugeeDAO.findByCNIC(cnic);
        if (existing != null) {
            throw new IllegalArgumentException(
                    "A refugee with CNIC " + cnic + " already exists. ID: " + existing.getRefugeeID());
        }

        // Generate ID and create refugee
        String refugeeID = generateNextID();
        Refugee refugee = new Refugee(
                refugeeID, cnic, fullName, dob, gender, familySize,
                "Pending_Verification", LocalDate.now(), null);

        refugeeDAO.create(refugee);

        AppEventBus.publish(AppEventBus.STATS_CHANGED);

        return refugee;
    }

    /**
     * UC2: Find a refugee for verification — searches by CNIC first, then by ID.
     */
    public Refugee findForVerification(String searchQuery) {
        Refugee refugee = refugeeDAO.findByCNIC(searchQuery);
        if (refugee == null) {
            refugee = refugeeDAO.findByID(searchQuery);
        }
        return refugee;
    }

    /**
     * UC2: Mark a refugee as Verified.
     */
    public void verifyRefugee(String refugeeID) {
        refugeeDAO.updateStatus(refugeeID, "Verified");
    }
}
