package rw.ac.auca.finalprojectgroupfa.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.adapters.ConsultationRequestAdapter;
import rw.ac.auca.finalprojectgroupfa.adapters.ConsultationsPagerAdapter;
import rw.ac.auca.finalprojectgroupfa.adapters.KPICardAdapter;
import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import rw.ac.auca.finalprojectgroupfa.models.KPICard;
import rw.ac.auca.finalprojectgroupfa.utils.HorizontalSpaceItemDecoration;
import rw.ac.auca.finalprojectgroupfa.viewmodels.DoctorDashboardViewModel;

public class DoctorDashboardActivity extends AppCompatActivity implements ConsultationRequestAdapter.OnConsultationActionListener {
    private DoctorDashboardViewModel doctorViewModel;
    private ProgressBar loadingProgress;
    private String currentDoctorId;
    private String currentDoctorName;

    private ViewPager2 consultationsViewPager;
    private TabLayout consultationsTabLayout;

    // KPI Views
    private RecyclerView kpiRecyclerView;
    private KPICardAdapter kpiAdapter;
    private TextView welcomeText;
    private TextView dashboardSummaryText;
    private MaterialButton viewPatientsButton;
    private MaterialButton startConsultationButton;
    private MaterialButton viewScheduleButton;
    private MaterialButton viewReportsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Doctor Dashboard");

        initializeViews();
        setupViewModel();
        loadDoctorProfile();
        setupViewPager();
        setupClickListeners();
    }

    private void initializeViews() {
        loadingProgress = findViewById(R.id.loadingProgress);
        consultationsTabLayout = findViewById(R.id.consultationsTabLayout);
        consultationsViewPager = findViewById(R.id.consultationsViewPager);

        // Initialize KPI and dashboard views
        welcomeText = findViewById(R.id.welcomeText);
        dashboardSummaryText = findViewById(R.id.dashboardSummaryText);
        viewPatientsButton = findViewById(R.id.viewPatientsButton);
        startConsultationButton = findViewById(R.id.startConsultationButton);
        viewScheduleButton = findViewById(R.id.viewScheduleButton);
        viewReportsButton = findViewById(R.id.viewReportsButton);

        setupKPIRecyclerView();
    }

    private void setupViewModel() {
        doctorViewModel = new ViewModelProvider(this).get(DoctorDashboardViewModel.class);

        doctorViewModel.getIsLoading().observe(this, isLoading -> {
            loadingProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        doctorViewModel.getDoctorKPIs().observe(this, kpiCards -> {
            if (kpiCards != null && !kpiCards.isEmpty()) {
                kpiAdapter.submitList(kpiCards);
                updateDashboardSummary(kpiCards);
            }
        });

        doctorViewModel.getOperationStatus().observe(this, status -> {
            if (status != null && !status.isEmpty()) {
                Toast.makeText(this, status, Toast.LENGTH_SHORT).show();
                doctorViewModel.clearStatus();
            }
        });
    }

    private void loadDoctorProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            this.currentDoctorId = user.getUid();
            FirebaseFirestore.getInstance().collection("users").document(currentDoctorId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            this.currentDoctorName = documentSnapshot.getString("name");
                            if (welcomeText != null) {
                                welcomeText.setText(getString(R.string.welcome_doctor, this.currentDoctorName));
                            }
                            doctorViewModel.loadDoctorKPIs(currentDoctorId);
                        } else {
                            Toast.makeText(this, "Doctor profile not found.", Toast.LENGTH_SHORT).show();
                            this.currentDoctorName = "Unknown Doctor";
                            if (welcomeText != null) {
                                welcomeText.setText(getString(R.string.welcome_doctor, this.currentDoctorName));
                            }
                            doctorViewModel.loadDoctorKPIs(currentDoctorId);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to load doctor name.", Toast.LENGTH_SHORT).show();
                        this.currentDoctorName = "Unknown Doctor";
                        if (welcomeText != null) {
                            welcomeText.setText(getString(R.string.welcome_doctor, this.currentDoctorName));
                        }
                        doctorViewModel.loadDoctorKPIs(currentDoctorId);
                    });
        } else {
            Toast.makeText(this, "Error: No authenticated user found.", Toast.LENGTH_SHORT).show();
            logoutUser();
        }
    }

    private void setupViewPager() {
        ConsultationsPagerAdapter adapter = new ConsultationsPagerAdapter(this);
        consultationsViewPager.setAdapter(adapter);

        new TabLayoutMediator(consultationsTabLayout, consultationsViewPager,
                (tab, position) -> {
                    if (position == 0) {
                        tab.setText("Pending");
                    } else {
                        tab.setText("Active");
                    }
                }
        ).attach();
    }

    private void setupKPIRecyclerView() {
        kpiRecyclerView = findViewById(R.id.kpiRecyclerView);
        kpiRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        kpiAdapter = new KPICardAdapter();
        kpiRecyclerView.setAdapter(kpiAdapter);

        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.kpi_card_spacing);
        kpiRecyclerView.addItemDecoration(new HorizontalSpaceItemDecoration(spacingInPixels));
    }

    private void updateDashboardSummary(List<KPICard> kpiCards) {
        if (dashboardSummaryText == null) return;

        int pendingRequests = 0;
        int activeConsultations = 0;

        for (KPICard card : kpiCards) {
            if (card.getTitle().equals(getString(R.string.kpi_pending_requests))) {
                try {
                    pendingRequests = Integer.parseInt(card.getValue().replaceAll(",", ""));
                } catch (NumberFormatException e) {
                    Log.e("DoctorDashboard", "Error parsing pending requests", e);
                }
            } else if (card.getTitle().equals(getString(R.string.kpi_active_consultations))) {
                try {
                    activeConsultations = Integer.parseInt(card.getValue().replaceAll(",", ""));
                } catch (NumberFormatException e) {
                    Log.e("DoctorDashboard", "Error parsing active consultations", e);
                }
            }
        }

        String summary = getString(R.string.doctor_dashboard_summary, pendingRequests, activeConsultations);
        dashboardSummaryText.setText(summary);
    }

    private void setupClickListeners() {
        viewPatientsButton.setOnClickListener(v -> {
            startActivity(new Intent(this, PatientListActivity.class));
        });

        startConsultationButton.setOnClickListener(v -> {
            // You can decide where this should lead. Maybe to the active consultations tab?
            consultationsViewPager.setCurrentItem(1);
        });

        viewScheduleButton.setOnClickListener(v -> {
            Toast.makeText(this, "Schedule feature not implemented yet.", Toast.LENGTH_SHORT).show();
        });

        viewReportsButton.setOnClickListener(v -> {
            startActivity(new Intent(this, ReportsActivity.class));
        });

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
                // Scroll to consultations tab
                consultationsViewPager.setCurrentItem(0);
                return true;
            } else if (itemId == R.id.navigation_reports) {
                startActivity(new Intent(this, ReportsActivity.class));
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
        Intent intent = new Intent(DoctorDashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onAcceptRequest(ConsultationRequest request) {
        if (currentDoctorId == null || currentDoctorName == null) {
            Toast.makeText(this, "Cannot accept request: doctor data not loaded.", Toast.LENGTH_SHORT).show();
            return;
        }
        doctorViewModel.acceptConsultationRequest(request, currentDoctorId, currentDoctorName);
    }

    @Override
    public void onDeclineRequest(ConsultationRequest request) {
        showDeclineReasonDialog(request);
    }

    @Override
    public void onStartConsultation(ConsultationRequest request) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("CONSULTATION_REQUEST", request);
        startActivity(intent);
    }

    private void showDeclineReasonDialog(ConsultationRequest request) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Decline Consultation");
        builder.setMessage("Please provide a reason for declining this consultation:");

        final EditText input = new EditText(this);
        input.setHint("Reason for declining...");
        builder.setView(input);

        builder.setPositiveButton("Decline", (dialog, which) -> {
            String reason = input.getText().toString().trim();
            if (reason.isEmpty()) {
                reason = "No reason provided";
            }
            doctorViewModel.declineConsultationRequest(request, reason);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }


    @Override
    public void onCompleteConsultation(ConsultationRequest request) {
        doctorViewModel.completeConsultation(request);
    }

    @Override
    public void onViewDetails(ConsultationRequest request) {
        // Implementation can be added to show more details
        Toast.makeText(this, "Viewing details for " + request.getPatientName(), Toast.LENGTH_SHORT).show();
    }
}
