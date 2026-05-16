package com.parwana.service;

/**
 * DTO for dashboard metrics displayed on the Command Center.
 */
public class DashboardMetrics {
    private final int refugeeCount;
    private final int campCount;
    private final double totalFunding;
    private final int redZoneCount;

    public DashboardMetrics(int refugeeCount, int campCount, double totalFunding, int redZoneCount) {
        this.refugeeCount = refugeeCount;
        this.campCount = campCount;
        this.totalFunding = totalFunding;
        this.redZoneCount = redZoneCount;
    }

    public int getRefugeeCount() { return refugeeCount; }
    public int getCampCount() { return campCount; }
    public double getTotalFunding() { return totalFunding; }
    public int getRedZoneCount() { return redZoneCount; }
}
