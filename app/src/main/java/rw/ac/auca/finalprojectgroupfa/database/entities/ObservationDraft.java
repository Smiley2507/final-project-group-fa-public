package rw.ac.auca.finalprojectgroupfa.database.entities;



import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class ObservationDraft {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int patientId;
    public String jsonObservation; // JSON of vitals/symptoms
    public boolean synced;         // true if already uploaded
}

