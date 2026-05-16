package com.parwana.model;

public class Resource {
    private String resourceID;
    private String resourceType;  // Medical, WASH, Food, Shelter
    private String resourceName;
    private int quantity;
    private String campID;        // FK
    private String expiryDate;    // nullable
    private String status;        // Stable, Urgent, Low_Stock

    public Resource() {}

    public Resource(String resourceID, String resourceType, String resourceName,
                    int quantity, String campID, String expiryDate, String status) {
        this.resourceID = resourceID;
        this.resourceType = resourceType;
        this.resourceName = resourceName;
        this.quantity = quantity;
        this.campID = campID;
        this.expiryDate = expiryDate;
        this.status = status;
    }

    public String getResourceID() { return resourceID; }
    public void setResourceID(String resourceID) { this.resourceID = resourceID; }

    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }

    public String getResourceName() { return resourceName; }
    public void setResourceName(String resourceName) { this.resourceName = resourceName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getCampID() { return campID; }
    public void setCampID(String campID) { this.campID = campID; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    /** [GRASP — Information Expert] Resource knows if it has sufficient stock. */
    public boolean hasStock(int requestedQty) {
        return requestedQty <= quantity;
    }

    @Override
    public String toString() {
        return resourceName + " (" + quantity + " units)";
    }
}
