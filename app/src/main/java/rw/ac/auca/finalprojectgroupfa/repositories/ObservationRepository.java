package rw.ac.auca.finalprojectgroupfa.repositories;

import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;
import rw.ac.auca.finalprojectgroupfa.database.AppDatabase;
import rw.ac.auca.finalprojectgroupfa.database.ObservationDraftDao;
import rw.ac.auca.finalprojectgroupfa.models.ObservationDraft;

public class ObservationRepository {
    private ObservationDraftDao observationDraftDao;
    // This LiveData will hold all observations for a specific patient.
    private LiveData<List<ObservationDraft>> allObservationsForPatient;

    public ObservationRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        observationDraftDao = db.observationDraftDao();
    }

    // This method will be called by the ViewModel to get observations for a
    // patient.
    // Room handles running this query on a background thread automatically.
    public LiveData<List<ObservationDraft>> getObservationsForPatient(int patientId) {
        allObservationsForPatient = observationDraftDao.getObservationsByPatientId(patientId);
        return allObservationsForPatient;
    }

    // The insert method correctly uses the executor to run on a background thread.
    public void insert(ObservationDraft observation) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            observationDraftDao.insert(observation);
        });
    }

    public void delete(ObservationDraft observation) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            observationDraftDao.delete(observation);
        });
    }

    public void update(ObservationDraft observation) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            observationDraftDao.update(observation);
        });
    }
}
