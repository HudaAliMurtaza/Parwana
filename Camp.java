package com.parwana.model;

public class Camp {
    private String campID;
    private String campName;
    private String location;
    private int capacity;
    private int occupancy;

    public Camp() {}

    public Camp(String campID, String campName, String location, int capacity, int occupancy) {
        this.campID = campID;
        this.campName = campName;
        this.location = location;
        this.capacity = capacity;
        this.occupancy = occupancy;
    }

    /** [GRASP — Information Expert] Camp knows if it has available slots. */
    public boolean hasAvailableSlot() {
        return occupancy < capacity;
    }

    public String getCampID() { return campID; }
    public void setCampID(String campID) { this.campID = campID; }

    public String getCampName() { return campName; }
    public void setCampName(String campName) { this.campName = campName; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getOccupancy() { return occupancy; }
    public void setOccupancy(int occupancy) { this.occupancy = occupancy; }

    @Override
    public String toString() {
        return campName + " (" + occupancy + "/" + capacity + ")";
    }
}
