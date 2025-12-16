package rw.ac.auca.finalprojectgroupfa.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import rw.ac.auca.finalprojectgroupfa.database.AppDatabase;
import rw.ac.auca.finalprojectgroupfa.database.ObservationDraftDao;
import rw.ac.auca.finalprojectgroupfa.repositories.ConsultationRepository;
import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import rw.ac.auca.finalprojectgroupfa.models.ObservationDraft;

import java.util.List;

public class PatientDetailViewModel extends AndroidViewModel {

    private final ObservationDraftDao observationDao;
    private final ConsultationRepository consultationRepository;

    private LiveData<List<ObservationDraft>> vitals;
    private LiveData<List<ConsultationRequest>> consultations;

    public PatientDetailViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getDatabase(application);
        observationDao = database.observationDraftDao();
        consultationRepository = new ConsultationRepository(application);
    }

    public void loadPatientData(int patientId, String patientLocalUUID) {
        // Load local vitals from the Room database
        vitals = observationDao.getObservationsByPatientId(patientId);

        // Load consultation requests from local Room database (offline-first)
        consultations = consultationRepository.getRequestsByPatient(patientLocalUUID);
    }

    public LiveData<List<ObservationDraft>> getVitals() {
        return vitals;
    }

    public LiveData<List<ConsultationRequest>> getConsultations() {
        return consultations;
    }
}
