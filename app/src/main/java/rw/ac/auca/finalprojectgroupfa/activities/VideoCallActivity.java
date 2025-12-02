//package rw.ac.auca.finalprojectgroupfa.activities;
//
//import android.Manifest;
//import android.content.pm.PackageManager;
//import android.os.Bundle;
//import android.view.View;
//import android.widget.*;
//import androidx.annotation.NonNull;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.core.app.ActivityCompat;
//import androidx.core.content.ContextCompat;
//import androidx.lifecycle.ViewModelProvider;
//import rw.ac.auca.finalprojectgroupfa.R;
//import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
//import rw.ac.auca.finalprojectgroupfa.viewmodels.VideoCallViewModel;
//import org.webrtc.SurfaceViewRenderer;
//
//public class VideoCallActivity extends AppCompatActivity {
//    private VideoCallViewModel videoCallViewModel;
//    private ConsultationRequest currentConsultation;
//
//    private SurfaceViewRenderer localVideoView;
//    private SurfaceViewRenderer remoteVideoView;
//    private TextView callDurationText;
//    private TextView callStatusText;
//    private TextView participantInfoText;
//    private Button toggleVideoButton;
//    private Button toggleAudioButton;
//    private Button switchCameraButton;
//    private Button endCallButton;
//    private LinearLayout controlsLayout;
//    private ProgressBar connectingProgress;
//
//    private static final int CAMERA_MIC_PERMISSION_REQUEST_CODE = 1001;
//    private static final String[] REQUIRED_PERMISSIONS = {
//            Manifest.permission.CAMERA,
//            Manifest.permission.RECORD_AUDIO
//    };
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_video_call);
//
//        // Get consultation data from intent
//        currentConsultation = (ConsultationRequest) getIntent().getSerializableExtra("CONSULTATION_REQUEST");
//        if (currentConsultation == null) {
//            Toast.makeText(this, "Consultation data not found", Toast.LENGTH_SHORT).show();
//            finish();
//            return;
//        }
//
//        initializeViews();
//        setupViewModel();
//
//        // Check and request permissions
//        if (hasPermissions()) {
//            startVideoCall();
//        } else {
//            requestPermissions();
//        }
//    }
//
//    private void initializeViews() {
//        localVideoView = findViewById(R.id.localVideoView);
//        remoteVideoView = findViewById(R.id.remoteVideoView);
//        callDurationText = findViewById(R.id.callDurationText);
//        callStatusText = findViewById(R.id.callStatusText);
//        participantInfoText = findViewById(R.id.participantInfoText);
//        toggleVideoButton = findViewById(R.id.toggleVideoButton);
//        toggleAudioButton = findViewById(R.id.toggleAudioButton);
//        switchCameraButton = findViewById(R.id.switchCameraButton);
//        endCallButton = findViewById(R.id.endCallButton);
//        controlsLayout = findViewById(R.id.controlsLayout);
//        connectingProgress = findViewById(R.id.connectingProgress);
//
//        // Set participant info
//        String participantInfo = String.format("Video Call with %s",
//                currentConsultation.getPatientName());
//        participantInfoText.setText(participantInfo);
//
//        // Setup button listeners
//        toggleVideoButton.setOnClickListener(v -> toggleVideo());
//        toggleAudioButton.setOnClickListener(v -> toggleAudio());
//        switchCameraButton.setOnClickListener(v -> switchCamera());
//        endCallButton.setOnClickListener(v -> endCall());
//    }
//
//    private void setupViewModel() {
//        videoCallViewModel = new ViewModelProvider(this).get(VideoCallViewModel.class);
//
//        // Initialize video call manager with views
//        videoCallViewModel.getVideoCallManager().initializeVideoViews(localVideoView, remoteVideoView);
//
//        // Observe call state
//        videoCallViewModel.getCallState().observe(this, callState -> {
//            updateUIForCallState(callState);
//        });
//
//        // Observe call duration
//        videoCallViewModel.getCallDuration().observe(this, duration -> {
//            callDurationText.setText(duration);
//        });
//
//        // Observe video/audio states
//        videoCallViewModel.getIsVideoEnabled().observe(this, isEnabled -> {
//            toggleVideoButton.setText(isEnabled ? "Video On" : "Video Off");
//            toggleVideoButton.setBackgroundColor(getColor(
//                    isEnabled ? android.R.color.holo_green_dark : android.R.color.holo_red_dark));
//            localVideoView.setVisibility(isEnabled ? View.VISIBLE : View.GONE);
//        });
//
//        videoCallViewModel.getIsAudioEnabled().observe(this, isEnabled -> {
//            toggleAudioButton.setText(isEnabled ? "Audio On" : "Audio Off");
//            toggleAudioButton.setBackgroundColor(getColor(
//                    isEnabled ? android.R.color.holo_green_dark : android.R.color.holo_red_dark));
//        });
//
//        // Observe errors
//        videoCallViewModel.getErrorMessage().observe(this, error -> {
//            if (error != null) {
//                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
//            }
//        });
//    }
//
//    private void startVideoCall() {
//        videoCallViewModel.initializeCall(currentConsultation);
//
//        // Start local video stream
//        videoCallViewModel.getVideoCallManager().startLocalStream();
//
//        // In a real implementation, you would connect to signaling server here
//        // For this demo, we'll simulate a successful connection after 2 seconds
//        new android.os.Handler().postDelayed(() -> {
//            videoCallViewModel.getCallState().setValue(VideoCallViewModel.CallState.CONNECTED);
//        }, 2000);
//    }
//
//    private void updateUIForCallState(VideoCallViewModel.CallState callState) {
//        switch (callState) {
//            case CONNECTING:
//                callStatusText.setText("Connecting...");
//                connectingProgress.setVisibility(View.VISIBLE);
//                controlsLayout.setVisibility(View.GONE);
//                break;
//
//            case CONNECTED:
//                callStatusText.setText("Connected");
//                connectingProgress.setVisibility(View.GONE);
//                controlsLayout.setVisibility(View.VISIBLE);
//                break;
//
//            case DISCONNECTED:
//                callStatusText.setText("Call Ended");
//                connectingProgress.setVisibility(View.GONE);
//                controlsLayout.setVisibility(View.GONE);
//                // Return to previous activity after a delay
//                new android.os.Handler().postDelayed(this::finish, 2000);
//                break;
//
//            case FAILED:
//                callStatusText.setText("Call Failed");
//                connectingProgress.setVisibility(View.GONE);
//                controlsLayout.setVisibility(View.GONE);
//                break;
//        }
//    }
//
//    private void toggleVideo() {
//        videoCallViewModel.toggleVideo();
//    }
//
//    private void toggleAudio() {
//        videoCallViewModel.toggleAudio();
//    }
//
//    private void switchCamera() {
//        videoCallViewModel.switchCamera();
//    }
//
//    private void endCall() {
//        videoCallViewModel.endCall();
//    }
//
//    private boolean hasPermissions() {
//        for (String permission : REQUIRED_PERMISSIONS) {
//            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
//                return false;
//            }
//        }
//        return true;
//    }
//
//    private void requestPermissions() {
//        ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, CAMERA_MIC_PERMISSION_REQUEST_CODE);
//    }
//
//    @Override
//    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//        if (requestCode == CAMERA_MIC_PERMISSION_REQUEST_CODE) {
//            boolean allGranted = true;
//            for (int result : grantResults) {
//                if (result != PackageManager.PERMISSION_GRANTED) {
//                    allGranted = false;
//                    break;
//                }
//            }
//
//            if (allGranted) {
//                startVideoCall();
//            } else {
//                Toast.makeText(this, "Camera and microphone permissions are required for video calls", Toast.LENGTH_LONG).show();
//                finish();
//            }
//        }
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        videoCallViewModel.cleanup();
//    }
//}


package rw.ac.auca.finalprojectgroupfa.activities;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;

public class VideoCallActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_call_disabled);

        ConsultationRequest currentConsultation = (ConsultationRequest) getIntent().getSerializableExtra("CONSULTATION_REQUEST");

        TextView messageText = findViewById(R.id.messageText);
        Button backButton = findViewById(R.id.backButton);

        if (currentConsultation != null) {
            messageText.setText("Video call with " + currentConsultation.getPatientName() + " is temporarily disabled");
        }

        backButton.setOnClickListener(v -> finish());
    }
}