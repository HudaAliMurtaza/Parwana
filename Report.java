package com.parwana.model;

import java.time.LocalDate;

public class Report {
    private String reportID;
    private String reportType;       // Financial, Resource, Refugee
    private LocalDate dateRangeStart;
    private LocalDate dateRangeEnd;
    private LocalDate generatedDate;

    public Report() {}

    public Report(String reportID, String reportType, LocalDate dateRangeStart,
                  LocalDate dateRangeEnd, LocalDate generatedDate) {
        this.reportID = reportID;
        this.reportType = reportType;
        this.dateRangeStart = dateRangeStart;
        this.dateRangeEnd = dateRangeEnd;
        this.generatedDate = generatedDate;
    }

    public String getReportID() { return reportID; }
    public void setReportID(String reportID) { this.reportID = reportID; }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    public LocalDate getDateRangeStart() { return dateRangeStart; }
    public void setDateRangeStart(LocalDate dateRangeStart) { this.dateRangeStart = dateRangeStart; }

    public LocalDate getDateRangeEnd() { return dateRangeEnd; }
    public void setDateRangeEnd(LocalDate dateRangeEnd) { this.dateRangeEnd = dateRangeEnd; }

    public LocalDate getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(LocalDate generatedDate) { this.generatedDate = generatedDate; }
}
