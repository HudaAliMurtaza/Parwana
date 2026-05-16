package com.parwana.model;

import java.time.LocalDateTime;

public class RedZoneArea {
    private String areaID;
    private String areaName;
    private String severityLevel;       // Low, High, Critical
    private int affectedPopulation;
    private String hazardDetails;
    private LocalDateTime timestamp;

    public RedZoneArea() {}

    public RedZoneArea(String areaID, String areaName, String severityLevel,
                       int affectedPopulation, String hazardDetails, LocalDateTime timestamp) {
        this.areaID = areaID;
        this.areaName = areaName;
        this.severityLevel = severityLevel;
        this.affectedPopulation = affectedPopulation;
        this.hazardDetails = hazardDetails;
        this.timestamp = timestamp;
    }

    public String getAreaID() { return areaID; }
    public void setAreaID(String areaID) { this.areaID = areaID; }

    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }

    public String getSeverityLevel() { return severityLevel; }
    public void setSeverityLevel(String severityLevel) { this.severityLevel = severityLevel; }

    public int getAffectedPopulation() { return affectedPopulation; }
    public void setAffectedPopulation(int affectedPopulation) { this.affectedPopulation = affectedPopulation; }

    public String getHazardDetails() { return hazardDetails; }
    public void setHazardDetails(String hazardDetails) { this.hazardDetails = hazardDetails; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return areaName + " [" + severityLevel + "]";
    }
}
