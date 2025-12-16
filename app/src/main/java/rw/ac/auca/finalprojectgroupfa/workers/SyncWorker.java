package rw.ac.auca.finalprojectgroupfa.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;import com.google.gson.Gson;

import java.io.IOException;

import com.google.firebase.firestore.FirebaseFirestore;

import retrofit2.Response;
import rw.ac.auca.finalprojectgroupfa.api.ApiClient;
import rw.ac.auca.finalprojectgroupfa.api.FhirApiService;
import rw.ac.auca.finalprojectgroupfa.database.AppDatabase;
import rw.ac.auca.finalprojectgroupfa.database.SyncItemDao;
import rw.ac.auca.finalprojectgroupfa.database.PatientDao;
import rw.ac.auca.finalprojectgroupfa.database.ObservationDraftDao;
import rw.ac.auca.finalprojectgroupfa.database.ConsultationRequestDao;
import rw.ac.auca.finalprojectgroupfa.models.SyncItem;
import rw.ac.auca.finalprojectgroupfa.models.Patient;
import rw.ac.auca.finalprojectgroupfa.models.ObservationDraft;
import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import rw.ac.auca.finalprojectgroupfa.models.fhir.FhirPatient;
import rw.ac.auca.finalprojectgroupfa.models.fhir.FhirServiceRequest;
import rw.ac.auca.finalprojectgroupfa.models.fhir.FhirObservation;

import java.util.List;
import java.util.concurrent.ExecutorService;

public class SyncWorker extends Worker {
    private static final String TAG = "SyncWorker";
    private final SyncItemDao syncItemDao;
    private final PatientDao patientDao;
    private final ObservationDraftDao observationDraftDao;
    private final ConsultationRequestDao consultationRequestDao;
    private final FhirApiService apiService;
    private final Gson gson;
    private final ExecutorService databaseExecutor;
    private final FirebaseFirestore firestore;

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        AppDatabase database = AppDatabase.getDatabase(context);
        syncItemDao = database.syncItemDao();
        patientDao = database.patientDao();
        observationDraftDao = database.observationDraftDao();
        consultationRequestDao = database.consultationRequestDao();
        apiService = ApiClient.getApiService();
        gson = new Gson();
        databaseExecutor = AppDatabase.databaseWriteExecutor;
        firestore = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "SyncWorker starting...");
        // This DAO call is a read operation and is generally safe here.
        List<SyncItem> pendingItems = syncItemDao.getPendingSyncItems();

        if (pendingItems.isEmpty()) {
            Log.d(TAG, "No pending items to sync.");
            return Result.success();
        }

        Log.d(TAG, "Found " + pendingItems.size() + " items to sync.");
        boolean allSucceeded = true;

        for (SyncItem item : pendingItems) {
            try {
                boolean success = syncItemToServer(item);
                if (success) {
                    Log.d(TAG, "Successfully synced item: " + item.getSyncId());
                    item.setSynced(true);
                    item.setRetryCount(0); // Reset retry count on success
                    // --- FIX 2: Perform database write on the executor ---
                    databaseExecutor.execute(() -> syncItemDao.update(item));
                } else {
                    Log.d(TAG, "Failed to sync item: " + item.getSyncId());
                    handleSyncFailure(item); // This already uses the executor
                    allSucceeded = false;
                }
            } catch (Exception e) {
                Log.e(TAG, "Error processing sync item: " + item.getSyncId(), e);
                handleSyncFailure(item); // This also uses the executor
                allSucceeded = false;
            }
        }

        return allSucceeded ? Result.success() : Result.retry();
    }


    private void handleSyncFailure(SyncItem item) {
        item.setRetryCount(item.getRetryCount() + 1);
        if (item.getRetryCount() >= 3) {
            item.setErrorMessage("Max retry attempts reached");
            // Here you could also set a permanent failure flag if you had one
        }
        databaseExecutor.execute(() -> syncItemDao.update(item));    }


    private boolean syncItemToServer(SyncItem item) throws IOException {
        Log.d(TAG, "Attempting to sync resourceType: " + item.getResourceType());

        if ("Patient".equals(item.getResourceType())) {
            FhirPatient fhirPatient = gson.fromJson(item.getJsonData(), FhirPatient.class);
            Response<FhirPatient> response = apiService.createPatient(fhirPatient).execute();
            if (response.isSuccessful() && response.body() != null) {
                String fhirId = response.body().getId();
                item.setFhirId(fhirId);

                // Also update the corresponding local Patient record with the FHIR ID
                databaseExecutor.execute(() -> {
                    try {
                        Patient localPatient = patientDao.getPatientByLocalUUID(item.getLocalId());
                        if (localPatient != null) {
                            localPatient.setFhirPatientId(fhirId);
                            localPatient.setSynced(true);
                            patientDao.update(localPatient);

                            // Best-effort: update Firestore ownership doc with FHIR ID
                            if (localPatient.getCreatedByUserId() != null && !localPatient.getCreatedByUserId().isEmpty()) {
                                firestore.collection("users")
                                        .document(localPatient.getCreatedByUserId())
                                        .collection("patients")
                                        .document(localPatient.getLocalUUID())
                                        .update(
                                                "fhirPatientId", fhirId,
                                                "synced", true
                                        );
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to update local Patient with FHIR ID", e);
                    }
                });
                return true;
            } else {
                item.setErrorMessage("Server error: " + response.code() + " - " + response.message());
                return false;
            }
        }
        else if ("ServiceRequest".equals(item.getResourceType())) {
            FhirServiceRequest serviceRequest = gson.fromJson(item.getJsonData(), FhirServiceRequest.class);

            // If the subject reference still uses an inline match URL (old format),
            // convert it to a direct Patient/{fhirId} reference using the local UUID.
            if (serviceRequest.subject != null &&
                    serviceRequest.subject.reference != null &&
                    serviceRequest.subject.reference.startsWith("Patient?identifier=")) {
                String localUUID = serviceRequest.subject.reference.replace("Patient?identifier=", "");
                Patient localPatient = patientDao.getPatientByLocalUUID(localUUID);
                if (localPatient != null && localPatient.getFhirPatientId() != null) {
                    serviceRequest.subject.reference = "Patient/" + localPatient.getFhirPatientId();
                } else {
                    Log.e(TAG, "Unable to resolve FHIR Patient ID for localUUID: " + localUUID);
                }
            }

            Response<FhirServiceRequest> response = apiService.createServiceRequest(serviceRequest).execute();
            if (response.isSuccessful() && response.body() != null) {
                String fhirId = response.body().getId();
                item.setFhirId(fhirId);

                // Mark matching local ConsultationRequest row as synced
                databaseExecutor.execute(() -> {
                    try {
                        ConsultationRequest request = consultationRequestDao.getRequestById(item.getLocalId());
                        if (request != null) {
                            request.setSynced(true);
                            request.setFhirServiceRequestId(fhirId);
                            consultationRequestDao.update(request);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to update local ConsultationRequest with FHIR ID", e);
                    }
                });
                return true;
            } else {
                item.setErrorMessage("Server error: " + response.code() + " - " + response.message());
                return false;
            }
        }
        else if ("Observation".equals(item.getResourceType())) {
            FhirObservation observation = gson.fromJson(item.getJsonData(), FhirObservation.class);
            Response<FhirObservation> response = apiService.createObservation(observation).execute();
            if (response.isSuccessful() && response.body() != null) {
                String fhirId = response.body().getId();
                item.setFhirId(fhirId);

                // Mark matching local ObservationDraft row as synced
                databaseExecutor.execute(() -> {
                    try {
                        ObservationDraft draft = observationDraftDao.getById(item.getLocalId());
                        if (draft != null) {
                            draft.setSynced(true);
                            observationDraftDao.update(draft);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to update local ObservationDraft as synced", e);
                    }
                });
                return true;
            } else {
                item.setErrorMessage("Server error: " + response.code() + " - " + response.message());
                return false;
            }
        }

        return false; // Return false for unhandled resource types
    }
}
