package rw.ac.auca.finalprojectgroupfa.models;

public class User {
    private String userId;
    private String name;
    private String email;
    private String phone;
    private String role; // "CHW", "DOCTOR", "ADMIN"
    private boolean isVerified;
    private String fhirPractitionerId; // For FHIR reference

    public User() {
        // Default constructor for Firebase
    }

    public User(String userId, String name, String email, String phone, String role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.isVerified = false;
    }

    // Getters and setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }

    public String getFhirPractitionerId() { return fhirPractitionerId; }
    public void setFhirPractitionerId(String fhirPractitionerId) { this.fhirPractitionerId = fhirPractitionerId; }
}
