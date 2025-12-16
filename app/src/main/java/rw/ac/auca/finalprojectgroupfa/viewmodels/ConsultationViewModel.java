package rw.ac.auca.finalprojectgroupfa.viewmodels;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;

import java.util.Date;
import java.util.List;

import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import rw.ac.auca.finalprojectgroupfa.models.Patient;
import rw.ac.auca.finalprojectgroupfa.models.SyncItem;
import rw.ac.auca.finalprojectgroupfa.models.fhir.CommonTypes;
import rw.ac.auca.finalprojectgroupfa.models.fhir.FhirServiceRequest;
import rw.ac.auca.finalprojectgroupfa.repositories.ConsultationRepository;
import rw.ac.auca.finalprojectgroupfa.repositories.FhirRepository;
import rw.ac.auca.finalprojectgroupfa.repositories.SyncRepository;

public class ConsultationViewModel extends AndroidViewModel {
    private static final String TAG = "ConsultationViewModel";

    private ConsultationRepository consultationRepository;
    private SyncRepository syncRepository;
    private FhirRepository fhirRepository;
    private FirebaseFirestore firestore;

    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private MutableLiveData<String> operationStatus = new MutableLiveData<>();
    private Gson gson;

    public ConsultationViewModel(Application application) {
        super(application);
        consultationRepository = new ConsultationRepository(application);
        syncRepository = new SyncRepository(application);
        fhirRepository = new FhirRepository();
        firestore = FirebaseFirestore.getInstance();
        gson = new Gson();
        isLoading.setValue(false);
    }

    // --- THIS IS THE FIX ---
    // The method signature is updated to match the call from the Activity.
    // It now accepts the SyncItem directly and the patient's localUUID.
    public void createConsultationRequest(SyncItem syncItem, boolean isOnline, String patientLocalUUID, String patientFhirId) {
        isLoading.setValue(true);

        // All the logic for creating the request has moved to the Activity.
        // The ViewModel's only job now is to save the item and trigger the sync.

        if (isOnline) {
            // If online, we can attempt to submit directly.
            // For simplicity in the demo script, we will just use the offline-first approach for all cases.
            submitConsultationOffline(syncItem, patientLocalUUID, patientFhirId);
        } else {
            // If offline, queue the item for later sync.
            submitConsultationOffline(syncItem, patientLocalUUID, patientFhirId);
        }
    }

    // This method now accepts a SyncItem directly and patient information.
    private void submitConsultationOffline(SyncItem syncItem, String patientLocalUUID, String patientFhirId) {
        try {
            // The SyncItem is already fully prepared by the Activity.
            // We just need to add it to the sync queue.
            syncRepository.addToSyncQueue(syncItem);

            // Also, save a local representation for the UI and create a Firestore request doc.
            FhirServiceRequest fhirRequest = gson.fromJson(syncItem.getJsonData(), FhirServiceRequest.class);
            ConsultationRequest localRequest = new ConsultationRequest();
            localRequest.setRequestId(syncItem.getLocalId()); // Use the same local ID

            String chwId = FirebaseAuth.getInstance().getUid();
            if (chwId != null) {
                localRequest.setChwId(chwId);
            }

            localRequest.setPatientName(fhirRequest.subject.display);
            localRequest.setPriority(fhirRequest.priority);
            localRequest.setReason(fhirRequest.reasonCode.get(0).text);
            localRequest.setStatus("pending"); // Always pending initially
            localRequest.setRequestedAt(new Date()); // Set current timestamp

            // Set patient information directly from parameters (passed from Activity)
            if (patientLocalUUID != null && !patientLocalUUID.isEmpty()) {
                localRequest.setPatientLocalUUID(patientLocalUUID);
            }
            if (patientFhirId != null && !patientFhirId.isEmpty()) {
                localRequest.setPatientFhirId(patientFhirId);
            } else {
                // Fallback: Extract patientFhirId from subject.reference if not provided
                if (fhirRequest.subject != null && fhirRequest.subject.reference != null) {
                    String reference = fhirRequest.subject.reference;
                    if (reference.startsWith("Patient/")) {
                        String extractedFhirId = reference.substring("Patient/".length());
                        localRequest.setPatientFhirId(extractedFhirId);
                    }
                }
            }

            createOrUpdateFirestoreConsultation(localRequest);
            
            // If patientLocalUUID is still not set, try to look it up by FHIR ID
            if ((patientLocalUUID == null || patientLocalUUID.isEmpty()) && 
                localRequest.getPatientFhirId() != null && !localRequest.getPatientFhirId().isEmpty()) {
                // Look up the patient to get the localUUID using database executor
                rw.ac.auca.finalprojectgroupfa.database.AppDatabase.databaseWriteExecutor.execute(() -> {
                    try {
                        rw.ac.auca.finalprojectgroupfa.database.AppDatabase db = 
                            rw.ac.auca.finalprojectgroupfa.database.AppDatabase.getDatabase(getApplication());
                        Patient patient = db.patientDao().getPatientByFhirId(localRequest.getPatientFhirId());
                        if (patient != null) {
                            localRequest.setPatientLocalUUID(patient.getLocalUUID());
                        }
                        consultationRepository.insert(localRequest);
                    } catch (Exception e) {
                        // If lookup fails, still insert the request
                        consultationRepository.insert(localRequest);
                    }
                });
            } else {
                // Insert immediately if we have the patientLocalUUID
            consultationRepository.insert(localRequest);
            }

            // Phrase status so the Activity treats this as a successful save
            operationStatus.postValue("Consultation request saved offline. Will sync when online.");
            isLoading.postValue(false);

        } catch (Exception e) {
            operationStatus.postValue("Error saving consultation request: " + e.getMessage());
            isLoading.postValue(false);
        }
    }

    private void createOrUpdateFirestoreConsultation(ConsultationRequest request) {
        try {
            if (request == null || request.getRequestId() == null || request.getRequestId().isEmpty()) return;

            // Use the requestId as the document ID so chat can use consultations/{requestId}/messages.
            firestore.collection("consultations")
                    .document(request.getRequestId())
                    .set(request)
                    .addOnFailureListener(e -> Log.w(TAG, "Failed to write consultation to Firestore", e));
        } catch (Exception e) {
            Log.w(TAG, "Failed to write consultation to Firestore", e);
        }
    }

    // All other methods (getAllRequests, updateRequestStatus, etc.) remain unchanged.
    // The old createConsultationRequest and its helper methods are no longer needed.

    public LiveData<List<ConsultationRequest>> getAllRequests() {
        return consultationRepository.getAllRequests();
    }

    public LiveData<List<ConsultationRequest>> getRequestsByPatient(String patientId) {
        return consultationRepository.getRequestsByPatient(patientId);
    }

    public LiveData<List<ConsultationRequest>> getRequestsByStatus(String status) {
        return consultationRepository.getRequestsByStatus(status);
    }

    public void updateRequestStatus(String requestId, String status) {
        isLoading.setValue(true);
        new Thread(() -> {
            try {
                ConsultationRequest request = consultationRepository.getUnsyncedRequests().stream()
                        .filter(r -> r.getRequestId().equals(requestId))
                        .findFirst()
                        .orElse(null);

                if (request != null) {
                    request.setStatus(status);
                    if ("accepted".equals(status)) {
                        request.setAcceptedAt(new Date());
                    } else if ("completed".equals(status)) {
                        request.setCompletedAt(new Date());
                    }
                    consultationRepository.update(request);
                    operationStatus.postValue("Request status updated to: " + status);
                }
                isLoading.postValue(false);
            } catch (Exception e) {
                operationStatus.postValue("Error updating request: " + e.getMessage());
                isLoading.postValue(false);
            }
        }).start();
    }

    // Getters for LiveData
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getOperationStatus() {
        return operationStatus;
    }

    public void clearStatus() {
        operationStatus.setValue(null);
    }
}
