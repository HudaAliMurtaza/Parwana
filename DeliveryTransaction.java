package com.parwana.model;

import java.time.LocalDate;

/**
 * [OOP — Inheritance] extends Transaction.
 * Represents a resource delivery to a camp.
 */
public class DeliveryTransaction extends Transaction {
    private String campID;

    public DeliveryTransaction() {}

    public DeliveryTransaction(String deliveryID, LocalDate date, int quantity,
                               String resourceID, String campID, String userID) {
        super(deliveryID, date, quantity, resourceID, userID);
        this.campID = campID;
    }

    @Override
    public String getTransactionType() { return "Delivery"; }

    // Convenience alias so existing code referencing getDeliveryID() still works
    public String getDeliveryID() { return getTransactionID(); }
    public void setDeliveryID(String deliveryID) { setTransactionID(deliveryID); }

    public String getCampID() { return campID; }
    public void setCampID(String campID) { this.campID = campID; }
}
