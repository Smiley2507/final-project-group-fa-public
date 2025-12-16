package rw.ac.auca.finalprojectgroupfa.models;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "sync_queue")
public class SyncItem {
    @PrimaryKey
    @NonNull
    public String syncId;

    public String resourceType; // "Patient", "Observation", "ServiceRequest", etc.
    public String jsonData; // FHIR JSON representation
    public String localId; // Local ID before sync
    public String fhirId; // FHIR ID after successful sync
    public Date createdAt;
    public boolean isSynced;
    public int retryCount;
    public String errorMessage;

    public SyncItem() {
        this.syncId = java.util.UUID.randomUUID().toString();
        this.createdAt = new Date();
        this.isSynced = false;
        this.retryCount = 0;
    }

    // Getters and setters
    public String getSyncId() { return syncId; }
    public void setSyncId(String syncId) { this.syncId = syncId; }

    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }

    public String getJsonData() { return jsonData; }
    public void setJsonData(String jsonData) { this.jsonData = jsonData; }

    public String getLocalId() { return localId; }
    public void setLocalId(String localId) { this.localId = localId; }

    public String getFhirId() { return fhirId; }
    public void setFhirId(String fhirId) { this.fhirId = fhirId; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public boolean isSynced() { return isSynced; }
    public void setSynced(boolean synced) { isSynced = synced; }

    public int getRetryCount() { return retryCount; }
    public void setRetryCount(int retryCount) { this.retryCount = retryCount; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}