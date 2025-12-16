package rw.ac.auca.finalprojectgroupfa.models;


import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.Date;

@Entity(tableName = "consultation_requests")
public class ConsultationRequest implements Serializable {
    @PrimaryKey
    @NonNull
    public String requestId;

    // Firestore ownership / routing
    public String chwId;
    public String chwName;

    public String patientId;
    public String patientLocalUUID;
    public String patientName;
    public String priority; // "routine", "urgent", "asap", "stat"
    public String reason;
    // App status: pending, accepted, in-progress, completed, revoked
    public String status;
    public String assignedDoctorId;
    public String assignedDoctorName;
    public Date requestedAt;
    public Date acceptedAt;
    public Date completedAt;

    // Local marker (historically used for sync); keep for now
    public boolean synced;

    public String patientFhirId;
    public String fhirServiceRequestId;

    public ConsultationRequest() {
        this.requestId = java.util.UUID.randomUUID().toString();
        this.requestedAt = new Date();
        this.status = "draft";
        this.priority = "routine";
        this.synced = false;
    }

    // Getters and setters
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getChwId() { return chwId; }
    public void setChwId(String chwId) { this.chwId = chwId; }

    public String getChwName() { return chwName; }
    public void setChwName(String chwName) { this.chwName = chwName; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getPatientLocalUUID() { return patientLocalUUID; }
    public void setPatientLocalUUID(String patientLocalUUID) { this.patientLocalUUID = patientLocalUUID; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAssignedDoctorId() { return assignedDoctorId; }
    public void setAssignedDoctorId(String assignedDoctorId) { this.assignedDoctorId = assignedDoctorId; }

    public String getAssignedDoctorName() { return assignedDoctorName; }
    public void setAssignedDoctorName(String assignedDoctorName) { this.assignedDoctorName = assignedDoctorName; }

    public Date getRequestedAt() { return requestedAt; }
    public void setRequestedAt(Date requestedAt) { this.requestedAt = requestedAt; }

    public Date getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(Date acceptedAt) { this.acceptedAt = acceptedAt; }

    public Date getCompletedAt() { return completedAt; }
    public void setCompletedAt(Date completedAt) { this.completedAt = completedAt; }

    public boolean isSynced() { return synced; }
    public void setSynced(boolean synced) { this.synced = synced; }

    public String getFhirServiceRequestId() { return fhirServiceRequestId; }
    public void setFhirServiceRequestId(String fhirServiceRequestId) { this.fhirServiceRequestId = fhirServiceRequestId; }

    public String getPatientFhirId() { return patientFhirId; }
    public void setPatientFhirId(String patientFhirId) { this.patientFhirId = patientFhirId; }


}