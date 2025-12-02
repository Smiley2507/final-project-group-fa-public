package rw.ac.auca.finalprojectgroupfa.database;


import androidx.lifecycle.LiveData;
import androidx.room.*;
import rw.ac.auca.finalprojectgroupfa.models.ObservationDraft;
import java.util.List;


@Dao
public interface ObservationDraftDao {
    @Insert
    void insert(ObservationDraft observation);

    @Update
    void update(ObservationDraft observation);

    @Query("SELECT * FROM observation_drafts WHERE patientId = :patientId ORDER BY recordedAt DESC")
    LiveData<List<ObservationDraft>> getObservationsByPatient(String patientId);

    @Query("SELECT * FROM observation_drafts WHERE synced = 0")
    List<ObservationDraft> getUnsyncedObservations();

    @Query("SELECT * FROM observation_drafts WHERE patientId = :patientId AND synced = 1 ORDER BY recordedAt DESC")
    LiveData<List<ObservationDraft>> getSyncedObservationsByPatient(String patientId);

    @Query("SELECT * FROM observation_drafts WHERE patientId = :patientId ORDER BY recordedAt DESC")
    LiveData<List<ObservationDraft>> getObservationsByPatientId(int patientId);

    // Fetch a single observation by its ID (used by SyncWorker to mark as synced)
    @Query("SELECT * FROM observation_drafts WHERE observationId = :observationId LIMIT 1")
    ObservationDraft getById(String observationId);

    // --- FIX 2: ADD THIS METHOD ---
    // This provides the functionality to delete an observation record.
    @Delete
    void delete(ObservationDraft observation);
}