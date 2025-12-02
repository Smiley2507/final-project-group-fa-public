package rw.ac.auca.finalprojectgroupfa.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import rw.ac.auca.finalprojectgroupfa.models.Patient;
import rw.ac.auca.finalprojectgroupfa.repositories.PatientRepository;
import java.util.List;
import java.util.UUID;

public class PatientViewModel extends AndroidViewModel {
    private PatientRepository patientRepository;
    private LiveData<List<Patient>> allPatients;
    private MutableLiveData<String> searchQuery = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private MutableLiveData<String> operationStatus = new MutableLiveData<>();

    public PatientViewModel(Application application) {
        super(application);
        patientRepository = new PatientRepository(application);
        allPatients = patientRepository.getAllPatients();
        isLoading.setValue(false);
    }

    public LiveData<List<Patient>> getAllPatients() {
        return allPatients;
    }

    public LiveData<List<Patient>> getSearchResults() {
        return patientRepository.searchPatients(searchQuery.getValue() != null ? searchQuery.getValue() : "");
    }

    public void insert(Patient patient) {
        isLoading.setValue(true);
        new Thread(() -> {
            try {
//                // Generate patient ID if not set
//                if (patient.getPatientId() == null) {
//                    patient.setPatientId("patient-" + UUID.randomUUID().toString());
//                }
                patientRepository.insert(patient);
                operationStatus.postValue("Patient added successfully!");
            } catch (Exception e) {
                operationStatus.postValue("Error adding patient: " + e.getMessage());
            } finally {
                isLoading.postValue(false);
            }
        }).start();
    }

    public void update(Patient patient) {
        isLoading.setValue(true);
        new Thread(() -> {
            try {
                patientRepository.update(patient);
                operationStatus.postValue("Patient updated successfully!");
            } catch (Exception e) {
                operationStatus.postValue("Error updating patient: " + e.getMessage());
            } finally {
                isLoading.postValue(false);
            }
        }).start();
    }

    public void delete(Patient patient) {
        isLoading.setValue(true);
        new Thread(() -> {
            try {
                patientRepository.delete(patient);
                operationStatus.postValue("Patient deleted successfully!");
            } catch (Exception e) {
                operationStatus.postValue("Error deleting patient: " + e.getMessage());
            } finally {
                isLoading.postValue(false);
            }
        }).start();
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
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
}