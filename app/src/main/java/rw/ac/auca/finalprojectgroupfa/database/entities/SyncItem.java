package rw.ac.auca.finalprojectgroupfa.database.entities;



import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class SyncItem {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String resourceType; // e.g., "Patient", "Observation", "ServiceRequest"
    public String jsonData;     // JSON payload
    public boolean synced;      // true if successfully uploaded
}

