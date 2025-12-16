package rw.ac.auca.finalprojectgroupfa.models;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.Date;

@Entity(tableName = "observation_drafts",
// This establishes a formal link between ObservationDraft and Patient
        foreignKeys = @ForeignKey(entity = Patient.class,
                parentColumns = "id", // The integer ID in the Patient table
                childColumns = "patientId", // The integer ID in this table
                onDelete = ForeignKey.CASCADE), // If a patient is deleted, their observations are also deleted
        indices = {@Index("patientId")} )
public class ObservationDraft implements Serializable {
    @PrimaryKey
    @NonNull
    public String observationId;

    public int patientId;
    public String patientLocalUUID;
    public double temperature;
    public int systolicBP;
    public int diastolicBP;
    public int heartRate;
    public int respiratoryRate;
    public String symptoms;
    public Date recordedAt;
    public boolean synced;

    public ObservationDraft() {
        this.observationId = java.util.UUID.randomUUID().toString();
        this.recordedAt = new Date();
        this.synced = false;
    }

    // Getters and setters
    public String getObservationId() { return observationId; }
    public void setObservationId(String observationId) { this.observationId = observationId; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getPatientLocalUUID() { return patientLocalUUID; }
    public void setPatientLocalUUID(String patientLocalUUID) { this.patientLocalUUID = patientLocalUUID; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public int getSystolicBP() { return systolicBP; }
    public void setSystolicBP(int systolicBP) { this.systolicBP = systolicBP; }

    public int getDiastolicBP() { return diastolicBP; }
    public void setDiastolicBP(int diastolicBP) { this.diastolicBP = diastolicBP; }

    public int getHeartRate() { return heartRate; }
    public void setHeartRate(int heartRate) { this.heartRate = heartRate; }

    public int getRespiratoryRate() { return respiratoryRate; }
    public void setRespiratoryRate(int respiratoryRate) { this.respiratoryRate = respiratoryRate; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public Date getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Date recordedAt) { this.recordedAt = recordedAt; }

    public boolean isSynced() { return synced; }
    public void setSynced(boolean synced) { this.synced = synced; }
}