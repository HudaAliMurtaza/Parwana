package com.parwana.model;

import java.time.LocalDate;

/**
 * [OOP — Inheritance] + [Polymorphism]
 * Abstract superclass for DeliveryTransaction and DistributionTransaction.
 * Captures shared fields; subclasses add their own target field (campID or refugeeID).
 */
public abstract class Transaction {
    private String transactionID;
    private LocalDate date;
    private int quantity;
    private String resourceID;
    private String userID;

    protected Transaction() {}

    protected Transaction(String transactionID, LocalDate date, int quantity,
                          String resourceID, String userID) {
        this.transactionID = transactionID;
        this.date = date;
        this.quantity = quantity;
        this.resourceID = resourceID;
        this.userID = userID;
    }

    /**
     * Returns the type of transaction — used for polymorphic dispatch.
     */
    public abstract String getTransactionType();

    public String getTransactionID() { return transactionID; }
    public void setTransactionID(String transactionID) { this.transactionID = transactionID; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getResourceID() { return resourceID; }
    public void setResourceID(String resourceID) { this.resourceID = resourceID; }

    public String getUserID() { return userID; }
    public void setUserID(String userID) { this.userID = userID; }
}
