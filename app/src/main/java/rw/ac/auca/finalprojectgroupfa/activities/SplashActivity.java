package rw.ac.auca.finalprojectgroupfa.activities;

import android.content.Intent;
import android.os.Bundle;import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import android.widget.Toast;

import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Data;

import rw.ac.auca.finalprojectgroupfa.workers.PatientOwnershipSyncWorker;

import rw.ac.auca.finalprojectgroupfa.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash); // Create a simple layout for this

        boolean skipDelay = getIntent() != null && getIntent().getBooleanExtra("skipDelay", false);
        if (skipDelay) {
            checkUserStatus();
        } else {
            // Use a Handler to delay the check, showing a splash screen briefly
            new Handler(Looper.getMainLooper()).postDelayed(this::checkUserStatus, 2000); // 2-second delay
        }
    }

    private void checkUserStatus() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            // No user is logged in, go to LoginActivity
            navigateTo(LoginActivity.class);
        } else {
            // User is logged in, check their role from Firestore
            checkUserRoleAndNavigate(currentUser.getUid());
        }
    }

    private void checkUserRoleAndNavigate(String userId) {
        FirebaseFirestore.getInstance().collection("users").document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String role = documentSnapshot.getString("role");
                        String status = documentSnapshot.getString("status");
                        if (status == null) status = "pending";

                        if (!"approved".equalsIgnoreCase(status)) {
                            // Don't sign the user out; keep them authenticated and show a "pending approval" screen.
                            navigateTo(PendingApprovalActivity.class);
                            return;
                        }

                        // Rehydrate this user's patients from Firestore into Room (cross-device ownership)
                        enqueuePatientOwnershipSync(userId);

                        if ("doctor".equals(role)) {
                            navigateTo(DoctorDashboardActivity.class);
                        } else if ("chw".equals(role)) {
                            navigateTo(ChwDashboardActivity.class);
                        } else if ("admin".equals(role)) {
                            navigateTo(AdminPanelActivity.class);
                        } else {
                            // Role is not defined or invalid, default to login
                            navigateTo(LoginActivity.class);
                        }
                    } else {
                        // User doc missing: send them to profile creation (don't force sign-out).
                        navigateTo(CreateProfileActivity.class);
                    }
                })
                .addOnFailureListener(e -> {
                    // Failed to get user role, default to login
                    navigateTo(LoginActivity.class);
                });
    }

    private void enqueuePatientOwnershipSync(String userId) {
        try {
            if (userId == null || userId.isEmpty()) return;

            Data input = new Data.Builder()
                    .putString(PatientOwnershipSyncWorker.KEY_USER_ID, userId)
                    .build();

            OneTimeWorkRequest work = new OneTimeWorkRequest.Builder(PatientOwnershipSyncWorker.class)
                    .setInputData(input)
                    .build();

            WorkManager.getInstance(getApplicationContext())
                    .enqueueUniqueWork("patient_ownership_sync_" + userId, androidx.work.ExistingWorkPolicy.KEEP, work);
        } catch (Exception ignored) {
        }
    }

    private void navigateTo(Class<?> activityClass) {
        Intent intent = new Intent(SplashActivity.this, activityClass);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
