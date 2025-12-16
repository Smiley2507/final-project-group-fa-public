package rw.ac.auca.finalprojectgroupfa.viewmodels;

import android.app.Activity;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.concurrent.TimeUnit;
import rw.ac.auca.finalprojectgroupfa.models.User;

public class AuthViewModel extends ViewModel {
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    private MutableLiveData<User> currentUser = new MutableLiveData<>();
    private MutableLiveData<String> authError = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    // --- NEW AND MODIFIED LIVE DATA ---
    private MutableLiveData<Boolean> isOtpSent = new MutableLiveData<>();
    private MutableLiveData<String> verificationId = new MutableLiveData<>(); // To store the verification ID

    public AuthViewModel() {
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        isLoading.setValue(false);
        isOtpSent.setValue(false); // Initialize to false
    }

    // --- NEW METHOD: Implement real Firebase Phone Auth ---
    public void sendOtpToPhone(Activity activity, String phoneNumber) {
        isLoading.setValue(true);

        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(firebaseAuth)
                        .setPhoneNumber(phoneNumber)       // Phone number to verify
                        .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
                        .setActivity(activity)             // Activity (for challenges)
                        .setCallbacks(mCallbacks)          // OnVerificationStateChangedCallbacks
                        .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    // --- NEW: Add callbacks for the phone auth process ---
    private PhoneAuthProvider.OnVerificationStateChangedCallbacks mCallbacks =
            new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                @Override
                public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                    // This callback is fired for instant verification or auto-retrieval.
                    // For a consistent user flow, we don't handle auto-login here.
                    // The user will still be directed to the OTP screen.
                    isLoading.setValue(false);
                }

                @Override
                public void onVerificationFailed(@NonNull FirebaseException e) {
                    // This callback is fired for an invalid request, like a wrong phone number.
                    isLoading.setValue(false);
                    authError.setValue("Phone number verification failed: " + e.getMessage());
                }

                @Override
                public void onCodeSent(@NonNull String newVerificationId,
                                       @NonNull PhoneAuthProvider.ForceResendingToken token) {
                    // The SMS has been sent to the user's phone.
                    // We now have a verification ID that we must use to sign in.
                    isLoading.setValue(false);
                    verificationId.setValue(newVerificationId); // Store the ID
                    isOtpSent.setValue(true); // Trigger navigation in the activity
                }
            };


    // Email authentication for Doctor/Admin (Unchanged)
    public void loginWithEmail(String email, String password, String role) {
        isLoading.setValue(true);
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    isLoading.setValue(false);
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            // Trigger UI navigation immediately; role/status routing happens in SplashActivity.
                            currentUser.setValue(new User());
                            fetchUserData(firebaseUser.getUid());
                        }
                    } else {
                        authError.setValue("Login failed: " + task.getException().getMessage());
                    }
                });
    }

    // --- DEPRECATED: The simulated verifyOtp method is no longer needed. ---
    // The OtpVerificationActivity now handles this directly.
    /*
    public void verifyOtp(String otp) { ... }
    */

    private void fetchUserData(String userId) {
        firestore.collection("users").document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    User user = documentSnapshot.toObject(User.class);
                    if (user != null) {
                        currentUser.setValue(user);
                    }
                })
                .addOnFailureListener(e -> {
                    authError.setValue("Failed to fetch user data: " + e.getMessage());
                });
    }

    // --- NEW METHOD: To reset the LiveData flag after navigation ---
    public void resetOtpSentState() {
        isOtpSent.setValue(false);
    }


    // --- LiveData getters ---
    public LiveData<User> getCurrentUser() { return currentUser; }
    public LiveData<String> getAuthError() { return authError; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getIsOtpSent() { return isOtpSent; }
    public LiveData<String> getVerificationId() { return verificationId; } // Getter for the ID
}
