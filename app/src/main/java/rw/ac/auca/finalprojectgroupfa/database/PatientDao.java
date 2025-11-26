package rw.ac.auca.finalprojectgroupfa.database;


import androidx.lifecycle.LiveData;
import androidx.room.*;
import rw.ac.auca.finalprojectgroupfa.models.Patient;
import java.util.List;

@Dao
public interface PatientDao {
    @Insert
    void insert(Patient patient);

    @Update
    void update(Patient patient);

    @Delete
    void delete(Patient patient);

    @Query("SELECT * FROM patients ORDER BY createdAt DESC")
    LiveData<List<Patient>> getAllPatients();


    @Query("SELECT * FROM patients WHERE localUUID = :localUUID")
    Patient getPatientByLocalUUID(String localUUID);

    @Query("SELECT * FROM patients WHERE fhirPatientId = :fhirPatientId LIMIT 1")
    Patient getPatientByFhirId(String fhirPatientId);

    @Query("SELECT * FROM patients WHERE name LIKE '%' || :query || '%' OR village LIKE '%' || :query || '%'")
    LiveData<List<Patient>> searchPatients(String query);

    @Query("SELECT * FROM patients WHERE synced = 0")
    List<Patient> getUnsyncedPatients();
    
    // Get total count of patients
    @Query("SELECT COUNT(*) FROM patients")
    int getPatientCount();
}