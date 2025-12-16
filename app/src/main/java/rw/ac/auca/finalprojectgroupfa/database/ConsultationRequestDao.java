package rw.ac.auca.finalprojectgroupfa.database;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import java.util.List;

@Dao
public interface ConsultationRequestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ConsultationRequest request);

    @Update
    void update(ConsultationRequest request);

    @Delete
    void delete(ConsultationRequest request);

    @Query("SELECT * FROM consultation_requests ORDER BY requestedAt DESC")
    LiveData<List<ConsultationRequest>> getAllRequests();

    // Use patientLocalUUID so we can reliably link requests to the local patient record
    @Query("SELECT * FROM consultation_requests WHERE patientLocalUUID = :patientLocalUUID ORDER BY requestedAt DESC")
    LiveData<List<ConsultationRequest>> getRequestsByPatient(String patientLocalUUID);

    @Query("SELECT * FROM consultation_requests WHERE status = :status ORDER BY requestedAt DESC")
    LiveData<List<ConsultationRequest>> getRequestsByStatus(String status);

    @Query("SELECT * FROM consultation_requests WHERE synced = 0")
    List<ConsultationRequest> getUnsyncedRequests();

    @Query("SELECT * FROM consultation_requests WHERE requestId = :requestId")
    ConsultationRequest getRequestById(String requestId);
    
    // Get count of requests by status
    @Query("SELECT COUNT(*) FROM consultation_requests WHERE status = :status")
    int getRequestCountByStatus(String status);
    
    // Get count of completed consultations for today
    @Query("SELECT COUNT(*) FROM consultation_requests " +
           "WHERE status = 'completed' " +
           "AND date(completedAt/1000, 'unixepoch', 'localtime') = date('now', 'localtime')")
    int getCompletedConsultationsCountForToday();
}