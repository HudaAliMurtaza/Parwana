package com.parwana.service;

import com.parwana.db.NGODAO;
import com.parwana.db.TaskDAO;
import com.parwana.db.dao.NGODAOInterface;
import com.parwana.db.dao.RedZoneAreaDAOInterface;
import com.parwana.db.dao.TaskDAOInterface;
import com.parwana.db.factory.DAOFactory;
import com.parwana.model.NGO;
import com.parwana.model.RedZoneArea;
import com.parwana.model.Task;

import java.time.LocalDate;
import java.util.List;

/**
 * [GRASP — High Cohesion] Service layer for NGO registration and task assignment.
 */
public class NgoService {

    private final NGODAOInterface ngoDAO;
    private final TaskDAOInterface taskDAO;
    private final RedZoneAreaDAOInterface rzDAO;

    public NgoService() {
        this.ngoDAO = DAOFactory.getNGODAO();
        this.taskDAO = DAOFactory.getTaskDAO();
        this.rzDAO = DAOFactory.getRedZoneAreaDAO();
    }

    /**
     * Generates the next unique NGO ID.
     */
    public String generateNextNgoID() {
        int count = ((NGODAO) ngoDAO).getCount() + 1;
        return String.format("NGO-%03d", count);
    }

    /**
     * Generates the next unique Task ID.
     */
    public String generateNextTaskID() {
        int count = ((TaskDAO) taskDAO).getCount() + 1;
        return String.format("TSK-%03d", count);
    }

    /**
     * UC4: Register a new NGO.
     *
     * @throws IllegalArgumentException if validation fails or license is duplicate
     */
    public NGO registerNGO(String legalName, String licenseNumber, String capability) {
        if (legalName == null || legalName.trim().isEmpty() ||
            licenseNumber == null || licenseNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Legal Name and License Number are required.");
        }

        NGO existing = ngoDAO.findByLicense(licenseNumber);
        if (existing != null) {
            throw new IllegalArgumentException(
                "An NGO with license " + licenseNumber + " is already registered: " +
                existing.getOrganizationName());
        }

        String cap = (capability != null && !capability.isEmpty()) ? capability : "General";
        String ngoID = generateNextNgoID();
        NGO ngo = new NGO(ngoID, legalName, licenseNumber, "", "", "", "Approved", cap);
        ngoDAO.create(ngo);
        return ngo;
    }

    /**
     * UC5: Assign a relief task to an NGO.
     */
    public Task assignTask(NGO ngo) {
        List<RedZoneArea> zones = rzDAO.findAll();
        String areaID = zones.isEmpty() ? null : zones.get(0).getAreaID();

        String taskID = generateNextTaskID();
        Task task = new Task(taskID, "Relief", "Task assigned via Command Center",
            LocalDate.now(), LocalDate.now().plusDays(30), "Assigned",
            ngo.getNgoID(), areaID);

        taskDAO.create(task);
        return task;
    }

    public List<NGO> getApprovedNGOs() {
        return ngoDAO.findApproved();
    }

    public List<NGO> getAllNGOs() {
        return ngoDAO.findAll();
    }
}
