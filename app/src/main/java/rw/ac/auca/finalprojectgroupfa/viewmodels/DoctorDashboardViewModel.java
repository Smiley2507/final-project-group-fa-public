package rw.ac.auca.finalprojectgroupfa.viewmodels;

import android.app.Application;
import android.text.TextUtils;
import android.util.Log;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import rw.ac.auca.finalprojectgroupfa.database.AppDatabase;
import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import rw.ac.auca.finalprojectgroupfa.models.Patient;
import rw.ac.auca.finalprojectgroupfa.models.fhir.CommonTypes;
import rw.ac.auca.finalprojectgroupfa.models.fhir.FhirBundle;
import rw.ac.auca.finalprojectgroupfa.models.fhir.FhirEncounter;
import rw.ac.auca.finalprojectgroupfa.models.fhir.FhirServiceRequest;
import rw.ac.auca.finalprojectgroupfa.repositories.ConsultationRepository;
import rw.ac.auca.finalprojectgroupfa.repositories.FhirRepository;
import java.util.Date;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.models.KPICard;

public class DoctorDashboardViewModel extends AndroidViewModel {
    private ConsultationRepository consultationRepository;
    private FhirRepository fhirRepository;
    private FirebaseFirestore firestore;

    private MutableLiveData<List<ConsultationRequest>> pendingRequests = new MutableLiveData<>();
    private MutableLiveData<List<ConsultationRequest>> activeConsultations = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private MutableLiveData<String> operationStatus = new MutableLiveData<>();
    private MutableLiveData<List<KPICard>> doctorKPIs = new MutableLiveData<>();

    private ListenerRegistration pendingListener;
    private ListenerRegistration activeListener;
    private boolean pendingListenerInitialized = false;

    // Executor for database operations
    private Executor executor = Executors.newSingleThreadExecutor();

    public DoctorDashboardViewModel(Application application) {
        super(application);
        consultationRepository = new ConsultationRepository(application);
        fhirRepository = new FhirRepository();
        firestore = FirebaseFirestore.getInstance();
        isLoading.setValue(false);

        // Initial data from local DB so the UI isn't empty while Firestore loads
        loadPendingRequestsFromDb();
        loadActiveConsultationsFromDb();
    }

    private void loadPendingRequestsFromDb() {
        consultationRepository.getRequestsByStatus("pending")
                .observeForever(requests -> {
                    List<ConsultationRequest> pending =
                            requests != null ? requests : java.util.Collections.emptyList();
                    pendingRequests.postValue(pending);
                });
    }

    private void loadActiveConsultationsFromDb() {
        consultationRepository.getRequestsByStatus("accepted").observeForever(requests -> {
            List<ConsultationRequest> active = requests != null ? requests : java.util.Collections.emptyList();
            activeConsultations.postValue(active);
        });
    }

    /**
     * Call once the doctorId is known.
     * Keeps local Room cache in sync and drives local notifications.
     */
    public void startListeningToConsultations(String doctorId) {
        stopListening();

        // Pending consultations (unassigned)
        pendingListenerInitialized = false;
        pendingListener = firestore.collection("consultations")
                .whereEqualTo("status", "pending")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;

                    // Local notification for newly-added docs (skip the first snapshot)
                    if (pendingListenerInitialized) {
                        for (DocumentChange change : snapshots.getDocumentChanges()) {
                            if (change.getType() == DocumentChange.Type.ADDED) {
                                ConsultationRequest req = toConsultationRequest(change.getDocument());
                                if (req != null) {
                                    notifyNewPendingRequest(req);
                                }
                            }
                        }
                    }
                    pendingListenerInitialized = true;

                    // Upsert into Room
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        ConsultationRequest req = toConsultationRequest(doc);
                        if (req != null) {
                            consultationRepository.insert(req);
                        }
                    }
                });

        // Active consultations for this doctor
        if (doctorId != null && !doctorId.isEmpty()) {
            activeListener = firestore.collection("consultations")
                    .whereEqualTo("assignedDoctorId", doctorId)
                    .addSnapshotListener((snapshots, e) -> {
                        if (e != null || snapshots == null) return;

                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            ConsultationRequest req = toConsultationRequest(doc);
                            if (req == null) continue;

                            String status = req.getStatus() != null ? req.getStatus().toLowerCase() : "";
                            if (!"accepted".equals(status) && !"in-progress".equals(status) && !"completed".equals(status)) {
                                continue;
                            }
                            consultationRepository.insert(req);
                        }
                    });
        }
    }

    public void stopListening() {
        if (pendingListener != null) {
            pendingListener.remove();
            pendingListener = null;
        }
        if (activeListener != null) {
            activeListener.remove();
            activeListener = null;
        }
    }

    private ConsultationRequest toConsultationRequest(DocumentSnapshot doc) {
        try {
            ConsultationRequest req = doc.toObject(ConsultationRequest.class);
            if (req == null) return null;

            // Ensure requestId is always set
            if (req.getRequestId() == null || req.getRequestId().isEmpty()) {
                req.setRequestId(doc.getId());
            }
            return req;
        } catch (Exception ignored) {
            return null;
        }
    }

    private void notifyNewPendingRequest(ConsultationRequest request) {
        try {
            String patientName = request.getPatientName() != null ? request.getPatientName() : "Patient";
            android.content.Intent intent = new android.content.Intent(getApplication(), rw.ac.auca.finalprojectgroupfa.activities.DoctorDashboardActivity.class);
            rw.ac.auca.finalprojectgroupfa.utils.LocalNotificationUtil.show(
                    getApplication(),
                    "New consultation request",
                    "Pending request for " + patientName,
                    intent
            );
        } catch (Exception ignored) {
        }
    }

    private void updateFirestoreConsultation(ConsultationRequest request) {
        try {
            if (request == null || request.getRequestId() == null || request.getRequestId().isEmpty()) return;
            firestore.collection("consultations")
                    .document(request.getRequestId())
                    .set(request);
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        stopListening();
    }

    public void acceptConsultationRequest(ConsultationRequest request, String doctorId, String doctorName) {
        isLoading.setValue(true);

        // First, check if patientFhirId is already set on the request
        // If not, look it up from the local database
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                String patientFhirId = request.getPatientFhirId();
                
                // If patientFhirId is not set, try to look it up
                if (patientFhirId == null || patientFhirId.isEmpty()) {
                    Patient patient = null;
                    
                    // Try to look up by patientLocalUUID first
                    if (request.getPatientLocalUUID() != null && !request.getPatientLocalUUID().isEmpty()) {
                        patient = AppDatabase.getDatabase(getApplication()).patientDao()
                                .getPatientByLocalUUID(request.getPatientLocalUUID());
                    }
                    
                    // If still not found, try to look up by patientFhirId if it's set on the request
                    // (This handles edge cases where patientLocalUUID might be missing)
                    if (patient == null && request.getPatientFhirId() != null && !request.getPatientFhirId().isEmpty()) {
                        patient = AppDatabase.getDatabase(getApplication()).patientDao()
                                .getPatientByFhirId(request.getPatientFhirId());
                    }
                    
                    // If still not found or patient doesn't have a FHIR ID, we can't proceed
                    if (patient == null) {
                        operationStatus.postValue("Cannot accept: Patient not found in local database.");
                        isLoading.postValue(false);
                        return;
                    }
                    
                    if (patient.getFhirPatientId() == null || patient.getFhirPatientId().isEmpty()) {
                        operationStatus.postValue("Cannot accept: Patient has not been synced to the server yet.");
                        isLoading.postValue(false);
                        return;
                    }
                    
                    patientFhirId = patient.getFhirPatientId();
                    
                    // Also update the request with the patientLocalUUID if it was missing
                    if (request.getPatientLocalUUID() == null || request.getPatientLocalUUID().isEmpty()) {
                        request.setPatientLocalUUID(patient.getLocalUUID());
                    }
                }

                // Update local request immediately so chat can work
                request.setStatus("accepted");
                request.setAssignedDoctorId(doctorId);
                request.setAssignedDoctorName(doctorName);
                request.setAcceptedAt(new Date());
                request.setPatientFhirId(patientFhirId);
                consultationRepository.update(request);

                // Create the Encounter with the CORRECT Patient reference
                FhirEncounter encounter = fhirRepository.createEncounterForConsultation(
                        request,
                        "Patient/" + patientFhirId,
                        "Practitioner/" + doctorId,
                        doctorName
                );

                // Keep Firestore in sync so the CHW sees updates across devices
                updateFirestoreConsultation(request);

                // Create encounter on FHIR server
                fhirRepository.createEncounter(encounter, new FhirRepository.FhirCallback<FhirEncounter>() {
                    @Override
                    public void onSuccess(FhirEncounter result) {
                        // Update ServiceRequest status on FHIR server if available
                        if (request.getFhirServiceRequestId() != null) {
                            updateServiceRequestStatus(request, "accepted");
                        }

                        operationStatus.postValue("Consultation accepted! Encounter created.");
                        isLoading.postValue(false);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        // Even if FHIR fails, the local status is already "accepted" so chat works
                        operationStatus.postValue("Consultation accepted locally. FHIR sync failed: " + errorMessage);
                        isLoading.postValue(false);
                    }
                });

            } catch (Exception e) {
                Log.e("DoctorDashboard", "Error accepting consultation", e);
                operationStatus.postValue("Error: " + e.getMessage());
                isLoading.postValue(false);
            }
        });
    }

    private void updateServiceRequestStatus(ConsultationRequest request, String status) {
        if (request.getFhirServiceRequestId() != null) {
            // Get the current ServiceRequest
        if (TextUtils.isEmpty(request.getFhirServiceRequestId())) {
            return;
        }

        fhirRepository.getServiceRequestById(request.getFhirServiceRequestId(),
                new FhirRepository.FhirCallback<FhirServiceRequest>() {
                    @Override
                    public void onSuccess(FhirServiceRequest result) {
                        result.status = status;
                        fhirRepository.updateServiceRequest(result.id, result, new FhirRepository.FhirCallback<FhirServiceRequest>() {
                            @Override
                            public void onSuccess(FhirServiceRequest ignored) {
                                Log.d("DoctorDashboard", "ServiceRequest updated successfully");
                            }

                            @Override
                            public void onError(String error) {
                                Log.e("DoctorDashboard", "Error updating ServiceRequest: " + error);
                            }
                        });
                    }

                    @Override
                    public void onError(String error) {
                        Log.e("DoctorDashboard", "Error fetching ServiceRequest: " + error);
                    }
                });
        }
    }

    public void declineConsultationRequest(ConsultationRequest request, String reason) {
        isLoading.setValue(true);

        // Update local request
        request.setStatus("revoked");
        request.setReason(request.getReason() + " [Declined: " + reason + "]");

        // Update ServiceRequest status on FHIR server if available
        if (request.getFhirServiceRequestId() != null) {
            updateServiceRequestStatus(request, "revoked");
        }

        // Save locally
        consultationRepository.update(request);

        updateFirestoreConsultation(request);

        operationStatus.postValue("Consultation request declined.");
        isLoading.postValue(false);

    }

    public void completeConsultation(ConsultationRequest request) {
        isLoading.setValue(true);

        // Update local request
        request.setStatus("completed");
        request.setCompletedAt(new Date());

        // Update Encounter status on FHIR server
        updateEncounterStatus(request, "completed");

        // Save locally
        consultationRepository.update(request);

        updateFirestoreConsultation(request);

        operationStatus.postValue("Consultation marked as completed.");
        isLoading.postValue(false);

    }

    private void updateEncounterStatus(ConsultationRequest request, String status) {
        // In a real implementation, you would update the FHIR Encounter status
        // This is a placeholder for the actual implementation
    }

    private FhirEncounter mapToFhirEncounter(ConsultationRequest request) {
        FhirEncounter encounter = new FhirEncounter();

        // Set basic info
        encounter.status = "in-progress";
        encounter.encounterClass = new CommonTypes.Coding(
                "http://terminology.hl7.org/CodeSystem/v3-ActCode",
                "VR",
                "virtual"
        );

        // Set type (teleconsultation)
        CommonTypes.CodeableConcept type = new CommonTypes.CodeableConcept(
                "http://snomed.info/sct",
                "448337001",
                "Telemedicine consultation"
        );
        encounter.type.add(type);

        // Set subject (patient)
        if (TextUtils.isEmpty(request.getPatientFhirId())) {
            Log.e("DoctorDashboard", "Cannot build encounter: missing patient FHIR ID");
            return encounter;
        }

        String patientReference = "Patient/" + request.getPatientFhirId();
        encounter.subject = new CommonTypes.Reference(patientReference, request.getPatientName());

        // Set participant (doctor)
        FhirEncounter.Participant doctorParticipant = new FhirEncounter.Participant();
        CommonTypes.CodeableConcept participantType = new CommonTypes.CodeableConcept(
                "http://terminology.hl7.org/CodeSystem/v3-ParticipationType",
                "PPRF",
                "primary performer"
        );
        doctorParticipant.type.add(participantType);
        doctorParticipant.individual = new CommonTypes.Reference(
                "Practitioner/" + request.getAssignedDoctorId(),
                request.getAssignedDoctorName()
        );
        encounter.participant.add(doctorParticipant);

        // Set period
        String startTime = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX")
                .format(new Date());
        encounter.period = new CommonTypes.Period(startTime, null); // End time not set yet

        // Set reason
        if (request.getReason() != null && !request.getReason().isEmpty()) {
            CommonTypes.CodeableConcept reasonCode = new CommonTypes.CodeableConcept();
            reasonCode.text = request.getReason();
            encounter.reasonCode.add(reasonCode);
        }

        return encounter;
    }

    // Getters for LiveData
    public LiveData<List<ConsultationRequest>> getPendingRequests() {
        return pendingRequests;
    }

    public LiveData<List<ConsultationRequest>> getActiveConsultations() {
        return activeConsultations;
    }
    
    public LiveData<List<KPICard>> getDoctorKPIs() {
        return doctorKPIs;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getOperationStatus() {
        return operationStatus;
    }

    public void clearStatus() {
        operationStatus.setValue(null);
    }
    
    /**
     * Loads KPI data for the doctor's dashboard
     * @param doctorId The ID of the doctor
     */
    public void loadDoctorKPIs(String doctorId) {
        isLoading.setValue(true);
        
        executor.execute(() -> {
            try {
                // Get counts from the local database
                int totalPatients = AppDatabase.getDatabase(getApplication())
                        .patientDao().getPatientCountForUser(doctorId);
                        
                int pendingRequests = AppDatabase.getDatabase(getApplication())
                        .consultationRequestDao().getRequestCountByStatus("pending");
                        
                int activeConsultations = AppDatabase.getDatabase(getApplication())
                        .consultationRequestDao().getRequestCountByStatus("accepted");
                        
                int completedToday = AppDatabase.getDatabase(getApplication())
                        .consultationRequestDao().getCompletedConsultationsCountForToday();
                
                // Create KPI cards
                List<KPICard> kpiCards = new ArrayList<>();
                
                // Total Patients
                kpiCards.add(new KPICard(
                    "1",
                    getApplication().getString(R.string.kpi_total_patients),
                    String.format("%,d", totalPatients),
                    "All registered patients",
                    R.drawable.ic_people
                ));
                
                // Pending Requests
                kpiCards.add(new KPICard(
                    "2",
                    getApplication().getString(R.string.kpi_pending_requests),
                    String.format("%,d", pendingRequests),
                    "Waiting for your response",
                    R.drawable.ic_pending
                ));
                
                // Active Consultations
                kpiCards.add(new KPICard(
                    "3",
                    getApplication().getString(R.string.kpi_active_consultations),
                    String.format("%,d", activeConsultations),
                    "In progress",
                    R.drawable.ic_consultation
                ));
                
                // Completed Today
                kpiCards.add(new KPICard(
                    "4",
                    getApplication().getString(R.string.kpi_completed_today),
                    String.format("%,d", completedToday),
                    "Consultations completed today",
                    R.drawable.ic_check_circle
                ));
                
                // Update LiveData on the main thread
                doctorKPIs.postValue(kpiCards);
                
            } catch (Exception e) {
                Log.e("DoctorDashboardVM", "Error loading KPIs", e);
                operationStatus.postValue("Error loading dashboard data");
            } finally {
                isLoading.postValue(false);
            }
        });
    }
}