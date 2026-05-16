package com.parwana.model;

import java.time.LocalDate;

public class Refugee {
    private String refugeeID;
    private String cnic;
    private String fullName;
    private LocalDate dateOfBirth;
    private String gender;
    private int familySize;
    private String status;          // Pending_Verification, Verified, Rejected, Flagged
    private LocalDate registrationDate;
    private String campID;          // FK — assigned camp (null if unassigned)

    public Refugee() {}

    public Refugee(String refugeeID, String cnic, String fullName, LocalDate dateOfBirth,
                   String gender, int familySize, String status, LocalDate registrationDate, String campID) {
        this.refugeeID = refugeeID;
        this.cnic = cnic;
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.familySize = familySize;
        this.status = status;
        this.registrationDate = registrationDate;
        this.campID = campID;
    }

    public String getRefugeeID() { return refugeeID; }
    public void setRefugeeID(String refugeeID) { this.refugeeID = refugeeID; }

    public String getCnic() { return cnic; }
    public void setCnic(String cnic) { this.cnic = cnic; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public int getFamilySize() { return familySize; }
    public void setFamilySize(int familySize) { this.familySize = familySize; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }

    public String getCampID() { return campID; }
    public void setCampID(String campID) { this.campID = campID; }

    /** [GRASP — Information Expert] Refugee knows if it is eligible for camp allocation. */
    public boolean isEligibleForAllocation() {
        return "Verified".equals(status) && (campID == null || campID.isEmpty());
    }

    @Override
    public String toString() {
        return fullName + " [" + refugeeID + "]";
    }
}
