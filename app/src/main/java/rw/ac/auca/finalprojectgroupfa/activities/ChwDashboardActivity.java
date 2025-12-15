package rw.ac.auca.finalprojectgroupfa.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.adapters.KPICardAdapter;
import rw.ac.auca.finalprojectgroupfa.models.KPICard;
import rw.ac.auca.finalprojectgroupfa.utils.HorizontalSpaceItemDecoration;
import rw.ac.auca.finalprojectgroupfa.viewmodels.ChwDashboardViewModel;

public class ChwDashboardActivity extends AppCompatActivity {
    private ChwDashboardViewModel viewModel;
    private ProgressBar loadingProgress;
    private RecyclerView kpiRecyclerView;
    private KPICardAdapter kpiAdapter;
    private TextView welcomeText;
    private TextView dashboardSummaryText;
    private MaterialButton patientsButton;
    private MaterialButton consultationsButton;
    private MaterialButton addPatientButton;
    private MaterialButton recordVitalsButton;
    private MaterialButton requestConsultationButton;
    private MaterialButton viewPatientsButton;
    private String currentChwId;
    private String currentChwName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chw_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(R.string.chw_dashboard_title);

        // Initialize views
        initializeViews();
        
        // Setup ViewModel
        setupViewModel();
        
        // Load CHW profile and KPI data
        loadChwProfile();
    }

    private void initializeViews() {
        // Initialize UI elements
        loadingProgress = findViewById(R.id.loadingProgress);
        welcomeText = findViewById(R.id.welcomeText);
        dashboardSummaryText = findViewById(R.id.dashboardSummaryText);
        
        // Initialize buttons
        patientsButton = findViewById(R.id.patientsButton);
        consultationsButton = findViewById(R.id.consultationsButton);
        addPatientButton = findViewById(R.id.addPatientButton);
        recordVitalsButton = findViewById(R.id.recordVitalsButton);
        requestConsultationButton = findViewById(R.id.requestConsultationButton);
        viewPatientsButton = findViewById(R.id.viewPatientsButton);
        
        // Setup KPI RecyclerView
        setupKPIRecyclerView();
        
        // Set click listeners
        setupClickListeners();
    }

    private void setupKPIRecyclerView() {
        kpiRecyclerView = findViewById(R.id.kpiRecyclerView);
        kpiRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        kpiAdapter = new KPICardAdapter();
        kpiRecyclerView.setAdapter(kpiAdapter);
        
        // Add spacing between KPI cards
        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.kpi_card_spacing);
        kpiRecyclerView.addItemDecoration(new HorizontalSpaceItemDecoration(spacingInPixels));
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(ChwDashboardViewModel.class);

        // Observe loading state
        viewModel.getIsLoading().observe(this, isLoading -> {
            loadingProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
        
        // Observe KPI data
        viewModel.getChwKPIs().observe(this, kpiCards -> {
            if (kpiCards != null && !kpiCards.isEmpty()) {
                kpiAdapter.submitList(kpiCards);
                updateDashboardSummary(kpiCards);
            }
        });
        
        // Observe operation status for errors
        viewModel.getOperationStatus().observe(this, status -> {
            if (status != null && !status.isEmpty()) {
                Toast.makeText(this, status, Toast.LENGTH_SHORT).show();
                viewModel.clearStatus();
            }
        });
    }

    private void loadChwProfile() {
        // Get current user ID from Firebase Auth
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        this.currentChwId = userId;
        
        // In a real app, you would fetch the CHW's name from Firestore
        // For now, we'll use a placeholder
        this.currentChwName = "CHW User";
        welcomeText.setText(getString(R.string.welcome_chw, currentChwName));
        
        // Load KPI data
        viewModel.loadChwKPIs(currentChwId);
    }

    private void updateDashboardSummary(List<KPICard> kpiCards) {
        if (dashboardSummaryText == null) return;
        
        // Find the relevant KPIs
        int pendingRequests = 0;
        int activeConsultations = 0;
        int completedToday = 0;
        
        for (KPICard card : kpiCards) {
            if (card.getTitle().equals(getString(R.string.kpi_pending_requests))) {
                try {
                    pendingRequests = Integer.parseInt(card.getValue().replaceAll(",", ""));
                } catch (NumberFormatException e) {
                    Log.e("ChwDashboard", "Error parsing pending requests", e);
                }
            } else if (card.getTitle().equals(getString(R.string.kpi_active_consultations))) {
                try {
                    activeConsultations = Integer.parseInt(card.getValue().replaceAll(",", ""));
                } catch (NumberFormatException e) {
                    Log.e("ChwDashboard", "Error parsing active consultations", e);
                }
            } else if (card.getTitle().equals(getString(R.string.kpi_completed_today))) {
                try {
                    completedToday = Integer.parseInt(card.getValue().replaceAll(",", ""));
                } catch (NumberFormatException e) {
                    Log.e("ChwDashboard", "Error parsing completed today", e);
                }
            }
        }
        
        // Build the summary text
        StringBuilder summary = new StringBuilder();
        
        if (pendingRequests > 0) {
            summary.append(getResources().getQuantityString(
                R.plurals.pending_requests_summary, 
                pendingRequests, 
                pendingRequests
            ));
        }
        
        if (activeConsultations > 0) {
            if (summary.length() > 0) summary.append("\n");
            summary.append(getResources().getQuantityString(
                R.plurals.active_consultations_summary,
                activeConsultations,
                activeConsultations
            ));
        }
        
        if (completedToday > 0) {
            if (summary.length() > 0) summary.append("\n");
            summary.append(getResources().getQuantityString(
                R.plurals.completed_today_summary,
                completedToday,
                completedToday
            ));
        }
        
        // If no data yet, show a default message
        if (summary.length() == 0) {
            summary.append(getString(R.string.no_activity_summary));
        }
        
        dashboardSummaryText.setText(summary.toString());
    }

    private void setupClickListeners() {
        // Existing click listeners
        patientsButton.setOnClickListener(v -> {
            startActivity(new Intent(ChwDashboardActivity.this, PatientListActivity.class));
        });

        consultationsButton.setOnClickListener(v -> {
            startActivity(new Intent(ChwDashboardActivity.this, ChwConsultationListActivity.class));
        });

        // Add click listeners for quick action buttons
        if (addPatientButton != null) {
            addPatientButton.setOnClickListener(v -> {
                startActivity(new Intent(this, AddPatientActivity.class));
            });
        }

        if (recordVitalsButton != null) {
            recordVitalsButton.setOnClickListener(v -> {
                startActivity(new Intent(this, VitalsActivity.class));
            });
        }

        if (requestConsultationButton != null) {
            requestConsultationButton.setOnClickListener(v -> {
                startActivity(new Intent(this, ConsultationRequestActivity.class));
            });
        }

        if (viewPatientsButton != null) {
            viewPatientsButton.setOnClickListener(v -> {
                startActivity(new Intent(this, PatientListActivity.class));
            });
        }

        com.google.android.material.bottomnavigation.BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                // Already on Home
                return true;
            } else if (itemId == R.id.navigation_patients) {
                startActivity(new Intent(this, PatientListActivity.class));
                return true;
            } else if (itemId == R.id.navigation_consultations) {
                startActivity(new Intent(this, ChwConsultationListActivity.class));
                return true;
            } else if (itemId == R.id.navigation_reports) {
                 Toast.makeText(this, "Reports are for Doctors only.", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.navigation_profile) {
                Toast.makeText(this, "Profile feature not implemented yet.", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logoutUser();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logoutUser() {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(ChwDashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
