package com.parwana.model;

public class NGO {
    private String ngoID;
    private String organizationName;
    private String licenseNumber;
    private String contactPerson;
    private String phone;
    private String email;
    private String status;      // Approved, Pending, Suspended
    private String capability;  // Medical, Transport, Food, Shelter, etc.

    public NGO() {}

    public NGO(String ngoID, String organizationName, String licenseNumber,
               String contactPerson, String phone, String email, String status, String capability) {
        this.ngoID = ngoID;
        this.organizationName = organizationName;
        this.licenseNumber = licenseNumber;
        this.contactPerson = contactPerson;
        this.phone = phone;
        this.email = email;
        this.status = status;
        this.capability = capability;
    }

    public String getNgoID() { return ngoID; }
    public void setNgoID(String ngoID) { this.ngoID = ngoID; }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCapability() { return capability; }
    public void setCapability(String capability) { this.capability = capability; }

    @Override
    public String toString() {
        return organizationName;
    }
}
