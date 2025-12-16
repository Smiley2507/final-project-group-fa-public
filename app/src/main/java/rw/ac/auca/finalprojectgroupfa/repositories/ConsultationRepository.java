package rw.ac.auca.finalprojectgroupfa.repositories;

import android.app.Application;
import androidx.lifecycle.LiveData;
import rw.ac.auca.finalprojectgroupfa.database.AppDatabase;
import rw.ac.auca.finalprojectgroupfa.database.ConsultationRequestDao;
import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConsultationRepository {
    private ConsultationRequestDao consultationRequestDao;
    private LiveData<List<ConsultationRequest>> allRequests;
    private ExecutorService executor;

    public ConsultationRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        consultationRequestDao = database.consultationRequestDao();
        allRequests = consultationRequestDao.getAllRequests();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<ConsultationRequest>> getAllRequests() {
        return allRequests;
    }

    public LiveData<List<ConsultationRequest>> getRequestsByPatient(String patientLocalUUID) {
        return consultationRequestDao.getRequestsByPatient(patientLocalUUID);
    }

    public LiveData<List<ConsultationRequest>> getRequestsByStatus(String status) {
        return consultationRequestDao.getRequestsByStatus(status);
    }

    public void insert(ConsultationRequest request) {
        executor.execute(() -> {
            consultationRequestDao.insert(request);
        });
    }

    public void update(ConsultationRequest request) {
        executor.execute(() -> {
            consultationRequestDao.update(request);

            // Sync with Firestore
            if (request.getRequestId() != null && !request.getRequestId().isEmpty()) {
                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        .collection("consultations")
                        .document(request.getRequestId())
                        .set(request)
                        .addOnSuccessListener(aVoid -> {
                            // Update sync status locally if needed
                            request.setSynced(true);
                            executor.execute(() -> consultationRequestDao.update(request));
                        })
                        .addOnFailureListener(e -> {
                            // Keep synced=false (default)
                        });
            }
        });
    }

    public void delete(ConsultationRequest request) {
        executor.execute(() -> {
            consultationRequestDao.delete(request);
        });
    }

    public List<ConsultationRequest> getUnsyncedRequests() {
        final List<ConsultationRequest>[] requests = new List[1];
        executor.execute(() -> {
            requests[0] = consultationRequestDao.getUnsyncedRequests();
        });
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return requests[0];
    }
}