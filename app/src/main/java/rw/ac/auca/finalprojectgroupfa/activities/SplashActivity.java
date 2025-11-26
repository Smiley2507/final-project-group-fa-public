package rw.ac.auca.finalprojectgroupfa.activities;

import android.content.Intent;
import android.os.Bundle;import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import rw.ac.auca.finalprojectgroupfa.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash); // Create a simple layout for this

        // Use a Handler to delay the check, showing a splash screen briefly
        new Handler(Looper.getMainLooper()).postDelayed(this::checkUserStatus, 2000); // 2-second delay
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
                        if ("doctor".equals(role)) {
                            navigateTo(DoctorDashboardActivity.class);
                        } else if ("chw".equals(role)) {
                            navigateTo(ChwDashboardActivity.class);
                        } else {
                            // Role is not defined or invalid, default to login
                            navigateTo(LoginActivity.class);
                        }
                    } else {
                        // User document doesn't exist, which is an error state
                        // Sign them out and send to login
                        FirebaseAuth.getInstance().signOut();
                        navigateTo(LoginActivity.class);
                    }
                })
                .addOnFailureListener(e -> {
                    // Failed to get user role, default to login
                    navigateTo(LoginActivity.class);
                });
    }

    private void navigateTo(Class<?> activityClass) {
        Intent intent = new Intent(SplashActivity.this, activityClass);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
