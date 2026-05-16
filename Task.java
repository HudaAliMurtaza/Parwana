package com.parwana.model;

import java.time.LocalDate;

public class Task {
    private String taskID;
    private String taskType;
    private String description;
    private LocalDate startDate;
    private LocalDate expectedCompletion;
    private String status;     // Assigned, In_Progress, Completed
    private String ngoID;      // FK
    private String areaID;     // FK

    public Task() {}

    public Task(String taskID, String taskType, String description,
                LocalDate startDate, LocalDate expectedCompletion, String status,
                String ngoID, String areaID) {
        this.taskID = taskID;
        this.taskType = taskType;
        this.description = description;
        this.startDate = startDate;
        this.expectedCompletion = expectedCompletion;
        this.status = status;
        this.ngoID = ngoID;
        this.areaID = areaID;
    }

    public String getTaskID() { return taskID; }
    public void setTaskID(String taskID) { this.taskID = taskID; }

    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getExpectedCompletion() { return expectedCompletion; }
    public void setExpectedCompletion(LocalDate expectedCompletion) { this.expectedCompletion = expectedCompletion; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNgoID() { return ngoID; }
    public void setNgoID(String ngoID) { this.ngoID = ngoID; }

    public String getAreaID() { return areaID; }
    public void setAreaID(String areaID) { this.areaID = areaID; }
}
