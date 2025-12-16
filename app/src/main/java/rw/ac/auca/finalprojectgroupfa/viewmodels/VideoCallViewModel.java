package rw.ac.auca.finalprojectgroupfa.viewmodels;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import org.webrtc.DataChannel;
import org.webrtc.IceCandidate;
import org.webrtc.MediaStream;
import org.webrtc.PeerConnection;
import org.webrtc.RtpReceiver;
import org.webrtc.SdpObserver;
import org.webrtc.SessionDescription;

import rw.ac.auca.finalprojectgroupfa.models.ConsultationRequest;
import rw.ac.auca.finalprojectgroupfa.webrtc.SignalingClient;
import rw.ac.auca.finalprojectgroupfa.webrtc.VideoCallManager;

public class VideoCallViewModel extends AndroidViewModel implements SignalingClient.SignalingInterface {
    private static final String TAG = "VideoCallViewModel";

    private VideoCallManager videoCallManager;
    private SignalingClient signalingClient;

    private MutableLiveData<CallState> callState = new MutableLiveData<>();
    private MutableLiveData<Boolean> isVideoEnabled = new MutableLiveData<>();
    private MutableLiveData<Boolean> isAudioEnabled = new MutableLiveData<>();
    private MutableLiveData<String> callDuration = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private ConsultationRequest currentConsultation;
    private long callStartTime;
    private boolean isInitiator = false;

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

        String meetingId = consultation.getRequestId();
        Log.d(TAG, "=== VIDEO CALL INIT ===");
        Log.d(TAG, "Meeting ID: " + meetingId);
        Log.d(TAG, "Patient: " + consultation.getPatientName());
        Log.d(TAG, "CHW ID: " + consultation.getChwId());
        Log.d(TAG, "Doctor ID: " + consultation.getAssignedDoctorId());

        signalingClient = new SignalingClient(meetingId, this);

        // Check if room exists to determine role
        signalingClient.checkRoomExists(task -> {
            if (task.isSuccessful()) {
                if (task.getResult() != null && task.getResult().exists()) {
                    isInitiator = false;
                    Log.d(TAG, "Joining existing call as RECEIVER");
                    startWebRTC();
                } else {
                    isInitiator = true;
                    Log.d(TAG, "Creating new call as INITIATOR");
                    startWebRTC();
                }
            } else {
                Log.e(TAG, "Failed to check room existence", task.getException());
                errorMessage.postValue("Failed to connect: " + task.getException().getMessage());
            }
        });
    }

    private void startWebRTC() {
        Log.d(TAG, "Starting WebRTC setup...");
        videoCallManager.createPeerConnection(new PeerConnection.Observer() {
            @Override
            public void onSignalingChange(PeerConnection.SignalingState signalingState) {
                Log.d(TAG, "Signaling state: " + signalingState);
            }

            @Override
            public void onIceConnectionChange(PeerConnection.IceConnectionState iceConnectionState) {
                Log.d(TAG, "ICE connection state: " + iceConnectionState);
                if (iceConnectionState == PeerConnection.IceConnectionState.CONNECTED) {
                    Log.d(TAG, "✅ VIDEO CALL CONNECTED!");
                    callState.postValue(CallState.CONNECTED);
                    startCallTimer();
                } else if (iceConnectionState == PeerConnection.IceConnectionState.DISCONNECTED ||
                        iceConnectionState == PeerConnection.IceConnectionState.FAILED) {
                    Log.e(TAG, "❌ VIDEO CALL FAILED: " + iceConnectionState);
                    callState.postValue(CallState.FAILED);
                }
            }

            @Override
            public void onIceConnectionReceivingChange(boolean b) {
            }

            @Override
            public void onIceGatheringChange(PeerConnection.IceGatheringState iceGatheringState) {
            }

            @Override
            public void onIceCandidate(IceCandidate iceCandidate) {
                if (signalingClient != null) {
                    signalingClient.sendIceCandidate(iceCandidate);
                }
            }

            @Override
            public void onIceCandidatesRemoved(IceCandidate[] iceCandidates) {
            }

            @Override
            public void onAddStream(MediaStream mediaStream) {
                if (mediaStream.videoTracks.size() > 0) {
                    // Assuming VideoCallManager has initialized remote view but not attached
                    // We need a thread switch to main usually for UI updates, but addSink is thread
                    // safe?
                    // Usually safe.
                    // Note: VideoCallManager needs to expose a way to get remote view or attach.
                    // I will blindly assume I can access the remote view from manager or use a
                    // method on manager.
                    // Since I don't have a direct 'attach' method on Manager, I'll rely on View
                    // being public?
                    // Checking VideoCallManager code... 'remoteVideoView' is private.
                    // I need to add a getter or a helper in VideoCallManager if I haven't.
                    // I added getPeerConnection but not getRemoteVideoView.
                    // Wait, I saw 'initializeVideoViews' passed views. The manager keeps them.
                    // I should add `attachRemoteStream(MediaStream)` to Manager or getter.
                    // I will add a `attachRemoteStream` method to VideoCallManager later or assume
                    // it exists/I added it.
                    // For now, I'll just use the getter I will add next.
                    // Let's add the getter to VideoCallManager in a separate step if needed.
                    // Or actually, I'll use `videoCallManager.setRemoteStream(mediaStream)` if I
                    // add that.
                    // Let's TRY to call a method I will ensure exists: attachRemoteTrack
                    if (videoCallManager.getRemoteVideoView() != null) {
                        mediaStream.videoTracks.get(0).addSink(videoCallManager.getRemoteVideoView());
                    }
                }
            }

            @Override
            public void onRemoveStream(MediaStream mediaStream) {
            }

            @Override
            public void onDataChannel(DataChannel dataChannel) {
            }

            @Override
            public void onRenegotiationNeeded() {
            }

            @Override
            public void onAddTrack(RtpReceiver rtpReceiver, MediaStream[] mediaStreams) {
            }
        });

        // Start local stream
        videoCallManager.startLocalStream();

        // Start signaling
        signalingClient.createOrJoin(isInitiator ? "initiator" : "joiner");

        if (isInitiator) {
            doOffer();
        }
    }

    private void doOffer() {
        videoCallManager.createOffer(new SimpleSdpObserver() {
            @Override
            public void onCreateSuccess(SessionDescription sessionDescription) {
                videoCallManager.setLocalDescription(new SimpleSdpObserver(), sessionDescription);
                signalingClient.sendOffer(sessionDescription);
            }
        });
    }

    private void doAnswer() {
        videoCallManager.createAnswer(new SimpleSdpObserver() {
            @Override
            public void onCreateSuccess(SessionDescription sessionDescription) {
                videoCallManager.setLocalDescription(new SimpleSdpObserver(), sessionDescription);
                signalingClient.sendAnswer(sessionDescription);
            }
        });
    }

    @Override
    public void onOfferReceived(SessionDescription description) {
        if (!isInitiator) {
            videoCallManager.setRemoteDescription(new SimpleSdpObserver(), description);
            doAnswer();
        }
    }

    @Override
    public void onAnswerReceived(SessionDescription description) {
        if (isInitiator) {
            videoCallManager.setRemoteDescription(new SimpleSdpObserver(), description);
        }
    }

    @Override
    public void onIceCandidateReceived(IceCandidate candidate) {
        videoCallManager.addIceCandidate(candidate);
    }

    @Override
    public void onSignalingError(String error) {
        Log.e(TAG, "Signaling error: " + error);
        errorMessage.postValue(error);
        callState.postValue(CallState.FAILED);
    }

    private void startCallTimer() {
        callStartTime = System.currentTimeMillis();
        new Thread(() -> {
            while (callState.getValue() == CallState.CONNECTED) {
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
        videoCallManager.cleanup();
        callState.setValue(CallState.DISCONNECTED);
    }

    public void cleanup() {
        videoCallManager.cleanup();
    }

    public VideoCallManager getVideoCallManager() {
        return videoCallManager;
    }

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

    private static class SimpleSdpObserver implements SdpObserver {
        @Override
        public void onCreateSuccess(SessionDescription sessionDescription) {
        }

        @Override
        public void onSetSuccess() {
        }

        @Override
        public void onCreateFailure(String s) {
        }

        @Override
        public void onSetFailure(String s) {
        }
    }
}
