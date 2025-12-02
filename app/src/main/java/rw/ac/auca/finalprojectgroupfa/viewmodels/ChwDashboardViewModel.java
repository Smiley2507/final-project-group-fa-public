package rw.ac.auca.finalprojectgroupfa.viewmodels;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.database.AppDatabase;
import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import rw.ac.auca.finalprojectgroupfa.models.KPICard;
import rw.ac.auca.finalprojectgroupfa.repositories.ConsultationRepository;

public class ChwDashboardViewModel extends AndroidViewModel {
    private ConsultationRepository consultationRepository;
    private MutableLiveData<List<KPICard>> chwKPIs = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> operationStatus = new MutableLiveData<>();
    
    // Executor for database operations
    private Executor executor = Executors.newSingleThreadExecutor();

    public ChwDashboardViewModel(@NonNull Application application) {
        super(application);
        consultationRepository = new ConsultationRepository(application);
    }

    // All consultations for the CHW, regardless of status
    public LiveData<List<ConsultationRequest>> getAllConsultations() {
        return consultationRepository.getAllRequests();
    }
    
    public LiveData<List<KPICard>> getChwKPIs() {
        return chwKPIs;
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
     * Loads KPI data for the CHW dashboard
     * @param chwId The ID of the CHW
     */
    public void loadChwKPIs(String chwId) {
        isLoading.setValue(true);
        
        executor.execute(() -> {
            try {
                // Get counts from the local database
                int totalPatients = AppDatabase.getDatabase(getApplication())
                        .patientDao().getPatientCount();
                        
                int pendingRequests = AppDatabase.getDatabase(getApplication())
                        .consultationRequestDao().getRequestCountByStatus("pending");
                        
                int activeConsultations = AppDatabase.getDatabase(getApplication())
                        .consultationRequestDao().getRequestCountByStatus("accepted");
                        
                int completedToday = AppDatabase.getDatabase(getApplication())
                        .consultationRequestDao().getCompletedConsultationsCountForToday();
                
                // Create KPI cards specific to CHW
                List<KPICard> kpiCards = new ArrayList<>();
                
                // Total Patients
                kpiCards.add(new KPICard(
                    "1",
                    getApplication().getString(R.string.kpi_total_patients),
                    String.format("%,d", totalPatients),
                    "Under your care",
                    R.drawable.ic_people
                ));
                
                // Pending Requests
                kpiCards.add(new KPICard(
                    "2",
                    getApplication().getString(R.string.kpi_pending_requests),
                    String.format("%,d", pendingRequests),
                    "Awaiting response",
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
                    "Consultations completed",
                    R.drawable.ic_check_circle
                ));
                
                // Update LiveData on the main thread
                chwKPIs.postValue(kpiCards);
                
            } catch (Exception e) {
                Log.e("ChwDashboardVM", "Error loading KPIs", e);
                operationStatus.postValue("Error loading dashboard data");
            } finally {
                isLoading.postValue(false);
            }
        });
    }
}
