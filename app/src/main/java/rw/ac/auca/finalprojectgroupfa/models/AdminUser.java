package rw.ac.auca.finalprojectgroupfa.models;

import java.util.Date;

public class AdminUser {
    private String userId;
    private String email;
    private String name;
    private String role; // "chw", "doctor", "admin"
    private String status; // "pending", "approved", "rejected"
    private Date createdAt;
    private Date approvedAt;
    private String approvedBy;
    private String phoneNumber;
    private String qualification; // For doctors
    private String licenseNumber; // For doctors
    private String district; // For CHWs

    public AdminUser() {
        this.createdAt = new Date();
        this.status = "pending";
    }

    // Getters and setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getApprovedAt() { return approvedAt; }
    public void setApprovedAt(Date approvedAt) { this.approvedAt = approvedAt; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
}