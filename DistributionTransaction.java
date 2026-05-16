package com.parwana.model;

import java.time.LocalDate;

/**
 * [OOP — Inheritance] extends Transaction.
 * Represents a resource distribution to a refugee.
 */
public class DistributionTransaction extends Transaction {
    private String refugeeID;

    public DistributionTransaction() {}

    public DistributionTransaction(String distributionID, LocalDate date, int quantity,
                                   String resourceID, String refugeeID, String userID) {
        super(distributionID, date, quantity, resourceID, userID);
        this.refugeeID = refugeeID;
    }

    @Override
    public String getTransactionType() { return "Distribution"; }

    // Convenience alias so existing code referencing getDistributionID() still works
    public String getDistributionID() { return getTransactionID(); }
    public void setDistributionID(String distributionID) { setTransactionID(distributionID); }

    public String getRefugeeID() { return refugeeID; }
    public void setRefugeeID(String refugeeID) { this.refugeeID = refugeeID; }
}
