package rw.ac.auca.finalprojectgroupfa.models;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

import java.io.Serializable;
import java.util.Date;

@Entity(tableName = "patients")
public class Patient implements Serializable {
    // This is the auto-generated integer primary key for Room relationships.
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public int id;

    // Ownership: patient records are scoped to the creating Firebase user.
    public String createdByUserId;

    public String localUUID; // For offline generation
    public String name;
    public int age;
    public String gender;
    public String village;
    public String contactNumber;
    public Date createdAt;
    public boolean synced;
    public String fhirPatientId; // FHIR server ID after sync

    public Patient() {
        this.localUUID = java.util.UUID.randomUUID().toString();
        this.createdAt = new Date();
        this.synced = false;
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(String createdByUserId) { this.createdByUserId = createdByUserId; }

    public String getLocalUUID() { return localUUID; }
    public void setLocalUUID(String localUUID) { this.localUUID = localUUID; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getVillage() { return village; }
    public void setVillage(String village) { this.village = village; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public boolean isSynced() { return synced; }
    public void setSynced(boolean synced) { this.synced = synced; }

    public String getFhirPatientId() { return fhirPatientId; }
    public void setFhirPatientId(String fhirPatientId) { this.fhirPatientId = fhirPatientId; }
}