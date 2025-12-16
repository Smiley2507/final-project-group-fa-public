package rw.ac.auca.finalprojectgroupfa.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import rw.ac.auca.finalprojectgroupfa.models.ObservationDraft;
import rw.ac.auca.finalprojectgroupfa.models.Patient;
import rw.ac.auca.finalprojectgroupfa.models.SyncItem;
import rw.ac.auca.finalprojectgroupfa.models.fhir.FhirObservation;
import rw.ac.auca.finalprojectgroupfa.repositories.FhirRepository;
import rw.ac.auca.finalprojectgroupfa.repositories.ObservationRepository;
import rw.ac.auca.finalprojectgroupfa.repositories.SyncRepository;
import rw.ac.auca.finalprojectgroupfa.utils.FhirMapper;
import com.google.gson.Gson;

public class VitalsViewModel extends AndroidViewModel {
    private SyncRepository syncRepository;
    private FhirRepository fhirRepository;
    private ObservationRepository observationRepository;
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private MutableLiveData<String> operationStatus = new MutableLiveData<>();
    private MutableLiveData<Boolean> isOnline = new MutableLiveData<>();
    private Gson gson;

    public VitalsViewModel(Application application) {
        super(application);
        syncRepository = new SyncRepository(application);
        fhirRepository = new FhirRepository();
        observationRepository = new ObservationRepository(application);
        gson = new Gson();
        isLoading.setValue(false);
        isOnline.setValue(true); // Default to online
    }

    public void submitVitals(ObservationDraft observation, Patient patient, boolean isOnlineMode) {
        isLoading.setValue(true);

        if (isOnlineMode) {
            // Online mode - submit directly to FHIR server
            submitVitalsOnline(observation, patient);
        } else {
            // Offline mode - save to sync queue
            submitVitalsOffline(observation, patient);
        }
    }

    private void submitVitalsOnline(ObservationDraft observation, Patient patient) {
        // Check if patient has FHIR ID
        if (patient.getFhirPatientId() == null) {
            operationStatus.setValue("Error: Patient not synced with server");
            isLoading.setValue(false);
            return;
        }

        FhirObservation fhirObservation = FhirMapper.mapObservationToFhir(observation, patient.getFhirPatientId());

        fhirRepository.createObservation(fhirObservation, new FhirRepository.FhirCallback<FhirObservation>() {
            @Override
            public void onSuccess(FhirObservation result) {
                // Mark local record as synced and persist it so it appears in history
                observation.setSynced(true);
                observationRepository.insert(observation);
                operationStatus.postValue("Vitals submitted successfully!");
                isLoading.postValue(false);
            }

            @Override
            public void onError(String error) {
                // Fallback to offline mode if online submission fails
                operationStatus.postValue("Online submission failed, saving offline: " + error);
                submitVitalsOffline(observation, patient);
            }
        });
    }

    private void submitVitalsOffline(ObservationDraft observation, Patient patient) {
        try {
            // Persist the local observation so PatientDetail can display it immediately
            observation.setSynced(false);
            observationRepository.insert(observation);

            // Create FHIR observation for sync queue
            FhirObservation fhirObservation = FhirMapper.mapObservationToFhir(observation,
                    patient.getFhirPatientId() != null ? patient.getFhirPatientId() : patient.getLocalUUID());

            String observationJson = gson.toJson(fhirObservation);

            // Create sync item
            SyncItem syncItem = new SyncItem();
            syncItem.setResourceType("Observation");
            syncItem.setJsonData(observationJson);
            syncItem.setLocalId(observation.getObservationId());

            syncRepository.addToSyncQueue(syncItem);
            operationStatus.postValue("Vitals saved offline. Will sync when online.");
            isLoading.postValue(false);

        } catch (Exception e) {
            operationStatus.postValue("Error saving vitals: " + e.getMessage());
            isLoading.postValue(false);
        }
    }

    public void updateVitals(ObservationDraft observation, Patient patient, boolean isOnline) {
        isLoading.setValue(true);
        try {
            // Requirement: "mark synced=false and (optional) enqueue a SyncItem"
            observation.setSynced(false);
            observationRepository.update(observation);

            // Re-enqueue for sync
            // Create FHIR observation for sync queue
            FhirObservation fhirObservation = FhirMapper.mapObservationToFhir(observation,
                    patient.getFhirPatientId() != null ? patient.getFhirPatientId() : patient.getLocalUUID());

            // If the observation has a remote FHIR ID, we should ensure the mapped object
            // includes it (logic depends on mapper)
            // But usually SyncWorker handles "upsert" or we just push a new observation?
            // FHIR observations are immutable usually, but we can update if we know ID.
            // For now, we just push the data.

            String observationJson = gson.toJson(fhirObservation);

            SyncItem syncItem = new SyncItem();
            syncItem.setResourceType("Observation");
            syncItem.setJsonData(observationJson);
            syncItem.setLocalId(observation.getObservationId());

            syncRepository.addToSyncQueue(syncItem);
            operationStatus.postValue("Vitals updated locally. Queued for sync.");
            isLoading.postValue(false);

        } catch (Exception e) {
            operationStatus.postValue("Error updating vitals: " + e.getMessage());
            isLoading.postValue(false);
        }
    }

    public void validateVitals(double temperature, int systolicBP, int diastolicBP,
            int heartRate, int respiratoryRate) {
        StringBuilder errors = new StringBuilder();

        // Temperature validation (30-45°C)
        if (temperature < 30 || temperature > 45) {
            errors.append("Temperature must be between 30°C and 45°C\n");
        }

        // Blood pressure validation
        if (systolicBP < 60 || systolicBP > 250) {
            errors.append("Systolic BP must be between 60 and 250 mmHg\n");
        }

        if (diastolicBP < 40 || diastolicBP > 150) {
            errors.append("Diastolic BP must be between 40 and 150 mmHg\n");
        }

        if (systolicBP <= diastolicBP) {
            errors.append("Systolic BP must be greater than diastolic BP\n");
        }

        // Heart rate validation (30-200 bpm)
        if (heartRate < 30 || heartRate > 200) {
            errors.append("Heart rate must be between 30 and 200 bpm\n");
        }

        // Respiratory rate validation (8-60 breaths/min)
        if (respiratoryRate < 8 || respiratoryRate > 60) {
            errors.append("Respiratory rate must be between 8 and 60 breaths/min\n");
        }

        if (errors.length() > 0) {
            operationStatus.setValue(errors.toString());
        }
    }

    // Getters for LiveData
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getOperationStatus() {
        return operationStatus;
    }

    public LiveData<Boolean> getIsOnline() {
        return isOnline;
    }

    public void setOnlineStatus(boolean online) {
        isOnline.setValue(online);
    }

    public void clearStatus() {
        operationStatus.setValue(null);
    }
}