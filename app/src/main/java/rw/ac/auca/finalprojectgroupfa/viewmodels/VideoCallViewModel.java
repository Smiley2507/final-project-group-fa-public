package rw.ac.auca.finalprojectgroupfa.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import rw.ac.auca.finalprojectgroupfa.webrtc.VideoCallManager;
//import org.webrtc.*;

public class VideoCallViewModel extends AndroidViewModel {
    private VideoCallManager videoCallManager;
    private MutableLiveData<CallState> callState = new MutableLiveData<>();
    private MutableLiveData<Boolean> isVideoEnabled = new MutableLiveData<>();
    private MutableLiveData<Boolean> isAudioEnabled = new MutableLiveData<>();
    private MutableLiveData<String> callDuration = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private ConsultationRequest currentConsultation;
    private long callStartTime;

    public enum CallState {
        CONNECTING,
        CONNECTED,
        DISCONNECTED,
        FAILED
    }

    public VideoCallViewModel(Application application) {
        super(application);
        videoCallManager = new VideoCallManager(application);
        callState.setValue(CallState.DISCONNECTED);
        isVideoEnabled.setValue(true);
        isAudioEnabled.setValue(true);
        callDuration.setValue("00:00");
    }

    public void initializeCall(ConsultationRequest consultation) {
        this.currentConsultation = consultation;
        callState.setValue(CallState.CONNECTING);
        callStartTime = System.currentTimeMillis();

        // Start timer to update call duration
        startCallTimer();
    }

    private void startCallTimer() {
        new Thread(() -> {
            while (callState.getValue() == CallState.CONNECTED ||
                    callState.getValue() == CallState.CONNECTING) {
                try {
                    Thread.sleep(1000);
                    updateCallDuration();
                } catch (InterruptedException e) {
                    break;
                }
            }
        }).start();
    }

    private void updateCallDuration() {
        if (callStartTime > 0) {
            long duration = System.currentTimeMillis() - callStartTime;
            long seconds = (duration / 1000) % 60;
            long minutes = (duration / (1000 * 60)) % 60;
            long hours = (duration / (1000 * 60 * 60)) % 24;

            String durationText;
            if (hours > 0) {
                durationText = String.format("%02d:%02d:%02d", hours, minutes, seconds);
            } else {
                durationText = String.format("%02d:%02d", minutes, seconds);
            }

            callDuration.postValue(durationText);
        }
    }

    public void toggleVideo() {
        videoCallManager.toggleVideo();
        isVideoEnabled.setValue(videoCallManager.isVideoEnabled());
    }

    public void toggleAudio() {
        videoCallManager.toggleAudio();
        isAudioEnabled.setValue(videoCallManager.isAudioEnabled());
    }

    public void switchCamera() {
        videoCallManager.switchCamera();
    }

    public void endCall() {
        videoCallManager.stopLocalStream();
        callState.setValue(CallState.DISCONNECTED);
        callStartTime = 0;
        callDuration.setValue("00:00");
    }

    public void cleanup() {
        videoCallManager.cleanup();
    }

    // Getters for LiveData
    public MutableLiveData<CallState> getCallState() {
        return callState;
    }

    public MutableLiveData<Boolean> getIsVideoEnabled() {
        return isVideoEnabled;
    }

    public MutableLiveData<Boolean> getIsAudioEnabled() {
        return isAudioEnabled;
    }

    public MutableLiveData<String> getCallDuration() {
        return callDuration;
    }

    public MutableLiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public VideoCallManager getVideoCallManager() {
        return videoCallManager;
    }

    public ConsultationRequest getCurrentConsultation() {
        return currentConsultation;
    }
}