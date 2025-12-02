package rw.ac.auca.finalprojectgroupfa.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import java.util.List;
import rw.ac.auca.finalprojectgroupfa.models.ObservationDraft;
import rw.ac.auca.finalprojectgroupfa.repositories.ObservationRepository;

public class VitalsHistoryViewModel extends AndroidViewModel {
    private ObservationRepository repository;
    private LiveData<List<ObservationDraft>> allObservations;

    public VitalsHistoryViewModel(Application application) {
        super(application);
        repository = new ObservationRepository(application);
    }

    // Call this method from the Activity to load data for a specific patient.
    public void loadObservationsForPatient(int patientId) {
        allObservations = repository.getObservationsForPatient(patientId);
    }

    // The Activity will observe this LiveData to get the list of observations.
    public LiveData<List<ObservationDraft>> getAllObservations() {
        return allObservations;
    }

    public void deleteObservation(ObservationDraft observation) {
        repository.delete(observation);
    }
}
