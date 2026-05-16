package com.parwana.model;

import java.time.LocalDate;

public class FundAllocation {
    private String allocationID;
    private double amount;
    private LocalDate allocationDate;
    private String fundID;
    private String recipientEntity;  // NGO name or Camp name
    private String userID;

    public FundAllocation() {}

    public FundAllocation(String allocationID, double amount, LocalDate allocationDate,
                          String fundID, String recipientEntity, String userID) {
        this.allocationID = allocationID;
        this.amount = amount;
        this.allocationDate = allocationDate;
        this.fundID = fundID;
        this.recipientEntity = recipientEntity;
        this.userID = userID;
    }

    public String getAllocationID() { return allocationID; }
    public void setAllocationID(String allocationID) { this.allocationID = allocationID; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public LocalDate getAllocationDate() { return allocationDate; }
    public void setAllocationDate(LocalDate allocationDate) { this.allocationDate = allocationDate; }

    public String getFundID() { return fundID; }
    public void setFundID(String fundID) { this.fundID = fundID; }

    public String getRecipientEntity() { return recipientEntity; }
    public void setRecipientEntity(String recipientEntity) { this.recipientEntity = recipientEntity; }

    public String getUserID() { return userID; }
    public void setUserID(String userID) { this.userID = userID; }
}
