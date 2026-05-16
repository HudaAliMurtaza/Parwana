package com.parwana.service;

import com.parwana.db.DeliveryTransactionDAO;
import com.parwana.db.DistributionTransactionDAO;
import com.parwana.db.dao.DeliveryTransactionDAOInterface;
import com.parwana.db.dao.DistributionTransactionDAOInterface;
import com.parwana.db.dao.ResourceDAOInterface;
import com.parwana.db.factory.DAOFactory;
import com.parwana.model.Camp;
import com.parwana.model.DeliveryTransaction;
import com.parwana.model.DistributionTransaction;
import com.parwana.model.Refugee;
import com.parwana.model.Resource;

import java.time.LocalDate;

import com.parwana.util.AppEventBus;

/**
 * [GRASP — High Cohesion] Service layer for resource delivery and distribution.
 */
public class ResourceService {

    private final ResourceDAOInterface resourceDAO;
    private final DeliveryTransactionDAOInterface deliveryDAO;
    private final DistributionTransactionDAOInterface distributionDAO;

    public ResourceService() {
        this.resourceDAO = DAOFactory.getResourceDAO();
        this.deliveryDAO = DAOFactory.getDeliveryTransactionDAO();
        this.distributionDAO = DAOFactory.getDistributionTransactionDAO();
    }

    /**
     * Generates the next unique delivery transaction ID.
     */
    public String generateNextDeliveryID() {
        int count = ((DeliveryTransactionDAO) deliveryDAO).getCount() + 1;
        return String.format("DEL-%03d", count);
    }

    /**
     * UC6: Record a resource delivery to a camp.
     * Creates the transaction and updates the resource stock.
     */
    public DeliveryTransaction recordDelivery(Resource resource, Camp camp,
                                               int quantity, String userID) {
        String txId = generateNextDeliveryID();
        DeliveryTransaction dt = new DeliveryTransaction(
            txId, LocalDate.now(), quantity,
            resource.getResourceID(), camp.getCampID(), userID
        );
        deliveryDAO.create(dt);

        // Update total resource stock
        int newQty = resource.getQuantity() + quantity;
        resourceDAO.updateQuantity(resource.getResourceID(), newQty);

        AppEventBus.publish(AppEventBus.STATS_CHANGED);

        return dt;
    }

    /**
     * Generates the next unique distribution transaction ID.
     */
    public String generateNextDistributionID() {
        int count = ((DistributionTransactionDAO) distributionDAO).getCount() + 1;
        return String.format("DIST-%03d", count);
    }

    /**
     * UC7: Distribute a resource to a refugee.
     * Validates stock, creates the transaction, and decrements stock.
     */
    public DistributionTransaction distributeResource(Resource resource, Refugee refugee,
                                                       int quantity, String userID) {
        if (!resource.hasStock(quantity)) {
            throw new IllegalArgumentException(
                "Insufficient stock. Available: " + resource.getQuantity());
        }

        String txId = generateNextDistributionID();
        DistributionTransaction dt = new DistributionTransaction(
            txId, LocalDate.now(), quantity,
            resource.getResourceID(), refugee.getRefugeeID(), userID
        );
        distributionDAO.create(dt);

        // Update total resource stock
        int newQty = resource.getQuantity() - quantity;
        resourceDAO.updateQuantity(resource.getResourceID(), newQty);

        AppEventBus.publish(AppEventBus.STATS_CHANGED);

        return dt;
    }

    public int getTotalStock() {
        return resourceDAO.getTotalStock();
    }

    public int getUrgentCount() {
        return resourceDAO.getUrgentCount();
    }
}
