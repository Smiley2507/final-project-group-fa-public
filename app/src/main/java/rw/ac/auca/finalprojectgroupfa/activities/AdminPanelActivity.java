package rw.ac.auca.finalprojectgroupfa.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.adapters.AdminUsersAdapter;
import rw.ac.auca.finalprojectgroupfa.models.AdminUser;
import rw.ac.auca.finalprojectgroupfa.viewmodels.AdminViewModel;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class AdminPanelActivity extends AppCompatActivity implements AdminUsersAdapter.OnUserActionListener {
    private AdminViewModel adminViewModel;
    private AdminUsersAdapter pendingUsersAdapter;

    // Layout references
    private LinearLayout userManagementLayout, analyticsLayout, systemLogsLayout;
    private RecyclerView pendingUsersRecyclerView;
    private TextView emptyPendingText;
    private ProgressBar loadingProgress;
    private Button forceSyncButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_panel);

        initializeViews();
        setupViewModel();
        setupRecyclerView();
        showUserManagement(); // Show user management by default
    }

    private void initializeViews() {
        // Initialize layout sections
        userManagementLayout = findViewById(R.id.userManagementLayout);
        analyticsLayout = findViewById(R.id.analyticsLayout);
        systemLogsLayout = findViewById(R.id.systemLogsLayout);

        // Initialize user management views
        pendingUsersRecyclerView = findViewById(R.id.pendingUsersRecyclerView);
        emptyPendingText = findViewById(R.id.emptyPendingText);
        loadingProgress = findViewById(R.id.loadingProgress);

        // Initialize analytics views
        forceSyncButton = findViewById(R.id.forceSyncButton);
        forceSyncButton.setOnClickListener(v -> forceSync());

        // Setup tab functionality
        setupTabs();
    }

    private void setupTabs() {
        // Simple tab implementation without ViewPager
        Button userManagementTab = findViewById(R.id.userManagementTab);
        Button analyticsTab = findViewById(R.id.analyticsTab);
        Button systemLogsTab = findViewById(R.id.systemLogsTab);

        userManagementTab.setOnClickListener(v -> showUserManagement());
        analyticsTab.setOnClickListener(v -> showAnalytics());
        systemLogsTab.setOnClickListener(v -> showSystemLogs());
    }

    private void setupViewModel() {
        adminViewModel = new ViewModelProvider(this).get(AdminViewModel.class);

        // Observe pending users
        adminViewModel.getPendingUsers().observe(this, users -> {
            if (users != null && !users.isEmpty()) {
                pendingUsersAdapter.setUsers(users);
                emptyPendingText.setVisibility(View.GONE);
                pendingUsersRecyclerView.setVisibility(View.VISIBLE);
            } else {
                emptyPendingText.setVisibility(View.VISIBLE);
                pendingUsersRecyclerView.setVisibility(View.GONE);
            }
        });

        // Observe loading state
        adminViewModel.getIsLoading().observe(this, isLoading -> {
            loadingProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        // Observe operation status
        adminViewModel.getOperationStatus().observe(this, status -> {
            if (status != null) {
                Toast.makeText(this, status, Toast.LENGTH_SHORT).show();
                adminViewModel.clearStatus();
            }
        });
    }

    private void setupRecyclerView() {
        pendingUsersAdapter = new AdminUsersAdapter(null, this);
        pendingUsersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        pendingUsersRecyclerView.setAdapter(pendingUsersAdapter);
    }

    private void showUserManagement() {
        userManagementLayout.setVisibility(View.VISIBLE);
        analyticsLayout.setVisibility(View.GONE);
        systemLogsLayout.setVisibility(View.GONE);

        // Update tab states
        updateTabStates(R.id.userManagementTab);
    }

    private void showAnalytics() {
        userManagementLayout.setVisibility(View.GONE);
        analyticsLayout.setVisibility(View.VISIBLE);
        systemLogsLayout.setVisibility(View.GONE);

        displayAnalytics();
        updateTabStates(R.id.analyticsTab);
    }

    private void showSystemLogs() {
        userManagementLayout.setVisibility(View.GONE);
        analyticsLayout.setVisibility(View.GONE);
        systemLogsLayout.setVisibility(View.VISIBLE);
        updateTabStates(R.id.systemLogsTab);
    }

    private void updateTabStates(int selectedTabId) {
        // Reset all tabs
        Button userManagementTab = findViewById(R.id.userManagementTab);
        Button analyticsTab = findViewById(R.id.analyticsTab);
        Button systemLogsTab = findViewById(R.id.systemLogsTab);

        userManagementTab.setBackgroundColor(getColor(android.R.color.transparent));
        analyticsTab.setBackgroundColor(getColor(android.R.color.transparent));
        systemLogsTab.setBackgroundColor(getColor(android.R.color.transparent));

        // Highlight selected tab
        Button selectedTab = findViewById(selectedTabId);
        selectedTab.setBackgroundColor(getColor(R.color.blue));
    }

    private void displayAnalytics() {
        adminViewModel.getSystemAnalytics().observe(this, analytics -> {
            if (analytics != null) {
                TextView totalUsersText = findViewById(R.id.totalUsersText);
                TextView totalPatientsText = findViewById(R.id.totalPatientsText);
                TextView totalConsultationsText = findViewById(R.id.totalConsultationsText);
                TextView activeConsultationsText = findViewById(R.id.activeConsultationsText);
                TextView syncQueueText = findViewById(R.id.syncQueueText);

                totalUsersText.setText(String.valueOf(analytics.getTotalUsers()));
                totalPatientsText.setText(String.valueOf(analytics.getTotalPatients()));
                totalConsultationsText.setText(String.valueOf(analytics.getTotalConsultations()));
                activeConsultationsText.setText(String.valueOf(analytics.getActiveConsultations()));
                syncQueueText.setText(String.valueOf(analytics.getSyncQueueSize()));
            }
        });
    }

    private void forceSync() {
        adminViewModel.forceSync();
    }

    @Override
    public void onApproveUser(AdminUser user) {
        String currentAdmin = "admin_001"; // In production, get from authentication
        adminViewModel.approveUser(user.getUserId(), currentAdmin);
    }

    @Override
    public void onRejectUser(AdminUser user) {
        showRejectReasonDialog(user);
    }

    @Override
    public void onViewUserDetails(AdminUser user) {
        showUserDetails(user);
    }

    private void showRejectReasonDialog(AdminUser user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Reject User");
        builder.setMessage("Please provide a reason for rejecting this user:");

        final EditText input = new EditText(this);
        input.setHint("Reason for rejection...");
        builder.setView(input);

        builder.setPositiveButton("Reject", (dialog, which) -> {
            String reason = input.getText().toString().trim();
            if (reason.isEmpty()) {
                reason = "No reason provided";
            }
            String currentAdmin = "admin_001";
            adminViewModel.rejectUser(user.getUserId(), currentAdmin, reason);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showUserDetails(AdminUser user) {
        String details = String.format(
                "User Details\n\n" +
                        "Name: %s\n" +
                        "Email: %s\n" +
                        "Role: %s\n" +
                        "Status: %s\n" +
                        "Phone: %s\n" +
                        "Created: %s\n" +
                        "Qualification: %s\n" +
                        "License: %s\n" +
                        "District: %s",
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getPhoneNumber() != null ? user.getPhoneNumber() : "Not provided",
                new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(user.getCreatedAt()),
                user.getQualification() != null ? user.getQualification() : "N/A",
                user.getLicenseNumber() != null ? user.getLicenseNumber() : "N/A",
                user.getDistrict() != null ? user.getDistrict() : "N/A"
        );

        new AlertDialog.Builder(this)
                .setTitle("User Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }
}