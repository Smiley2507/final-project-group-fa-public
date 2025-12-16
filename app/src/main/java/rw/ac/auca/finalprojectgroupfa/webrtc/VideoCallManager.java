package rw.ac.auca.finalprojectgroupfa.webrtc;

import android.content.Context;
import android.util.Log;
import org.webrtc.*;
import java.util.ArrayList;
import java.util.List;

public class VideoCallManager {
    private static final String TAG = "VideoCallManager";

    private Context context;
    private PeerConnectionFactory factory;
    private VideoSource videoSource;
    private VideoTrack localVideoTrack;
    private AudioSource audioSource;
    private AudioTrack localAudioTrack;
    private SurfaceViewRenderer localVideoView;
    private SurfaceViewRenderer remoteVideoView;
    private EglBase eglBase;

    private boolean isVideoEnabled = true;
    private boolean isAudioEnabled = true;

    private List<PeerConnection.IceServer> iceServers;

    public interface CallStateListener {
        void onCallConnected();

        void onCallDisconnected();

        void onCallFailed(String error);

        void onLocalStreamAdded();

        void onRemoteStreamAdded();
    }

    private CallStateListener callStateListener;

    public VideoCallManager(Context context) {
        this.context = context;
        initializeWebRTC();
    }

    private void initializeWebRTC() {
        // Initialize WebRTC
        PeerConnectionFactory.initialize(
                PeerConnectionFactory.InitializationOptions.builder(context)
                        .setEnableInternalTracer(true)
                        .createInitializationOptions());

        // Create EGL base
        eglBase = EglBase.create();

        // Create peer connection factory
        PeerConnectionFactory.Options options = new PeerConnectionFactory.Options();
        factory = PeerConnectionFactory.builder()
                .setOptions(options)
                .createPeerConnectionFactory();

        // Configure ICE servers (STUN and TURN servers for cross-network connectivity)
        iceServers = new ArrayList<>();

        // Google's public STUN servers
        iceServers.add(PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer());
        iceServers.add(PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer());
        iceServers.add(PeerConnection.IceServer.builder("stun:stun2.l.google.com:19302").createIceServer());

        // Free public TURN servers for cross-network connectivity
        // OpenRelay - Free TURN server
        iceServers.add(PeerConnection.IceServer.builder("turn:openrelay.metered.ca:80")
                .setUsername("openrelayproject")
                .setPassword("openrelayproject")
                .createIceServer());

        iceServers.add(PeerConnection.IceServer.builder("turn:openrelay.metered.ca:443")
                .setUsername("openrelayproject")
                .setPassword("openrelayproject")
                .createIceServer());

        // Additional TURN server with TCP
        iceServers.add(PeerConnection.IceServer.builder("turn:openrelay.metered.ca:443?transport=tcp")
                .setUsername("openrelayproject")
                .setPassword("openrelayproject")
                .createIceServer());

        Log.d(TAG, "Configured " + iceServers.size() + " ICE servers (STUN + TURN)");
    }

    public void initializeVideoViews(SurfaceViewRenderer localView, SurfaceViewRenderer remoteView) {
        this.localVideoView = localView;
        this.remoteVideoView = remoteView;

        // Initialize video views
        localView.init(eglBase.getEglBaseContext(), null);
        localView.setMirror(true);
        localView.setEnableHardwareScaler(true);

        remoteView.init(eglBase.getEglBaseContext(), null);
        remoteView.setMirror(false);
        remoteView.setEnableHardwareScaler(true);
    }

    public SurfaceViewRenderer getRemoteVideoView() {
        return remoteVideoView;
    }

    public void startLocalStream() {
        try {
            // Create video source
            VideoCapturer capturer = createCameraCapturer();
            videoSource = factory.createVideoSource(false);

            // Create video capturer
            SurfaceTextureHelper surfaceTextureHelper = SurfaceTextureHelper.create("CaptureThread",
                    eglBase.getEglBaseContext());
            capturer.initialize(surfaceTextureHelper, context, videoSource.getCapturerObserver());
            capturer.startCapture(640, 480, 30);

            // Create video track
            localVideoTrack = factory.createVideoTrack("100", videoSource);
            localVideoTrack.addSink(localVideoView);

            // Create audio source and track
            audioSource = factory.createAudioSource(new MediaConstraints());
            localAudioTrack = factory.createAudioTrack("101", audioSource);

            if (callStateListener != null) {
                callStateListener.onLocalStreamAdded();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error starting local stream: " + e.getMessage());
            if (callStateListener != null) {
                callStateListener.onCallFailed("Failed to start camera: " + e.getMessage());
            }
        }
    }

    private VideoCapturer createCameraCapturer() {
        Camera2Enumerator enumerator = new Camera2Enumerator(context);
        String[] deviceNames = enumerator.getDeviceNames();

        // Prefer front camera
        for (String deviceName : deviceNames) {
            if (enumerator.isFrontFacing(deviceName)) {
                VideoCapturer capturer = enumerator.createCapturer(deviceName, null);
                if (capturer != null) {
                    return capturer;
                }
            }
        }

        // Fallback to any camera
        for (String deviceName : deviceNames) {
            if (!enumerator.isFrontFacing(deviceName)) {
                VideoCapturer capturer = enumerator.createCapturer(deviceName, null);
                if (capturer != null) {
                    return capturer;
                }
            }
        }

        return null;
    }

    public void toggleVideo() {
        isVideoEnabled = !isVideoEnabled;
        if (localVideoTrack != null) {
            localVideoTrack.setEnabled(isVideoEnabled);
        }
    }

    public void toggleAudio() {
        isAudioEnabled = !isAudioEnabled;
        if (localAudioTrack != null) {
            localAudioTrack.setEnabled(isAudioEnabled);
        }
    }

    public void switchCamera() {
        // Implementation would require recreating the video capturer
        // For simplicity, we'll just toggle between front/back
        Log.d(TAG, "Camera switch requested - would need to reinitialize capturer");
    }

    public void stopLocalStream() {
        try {
            if (localVideoTrack != null) {
                localVideoTrack.setEnabled(false);
                localVideoTrack.dispose();
                localVideoTrack = null;
            }

            if (videoSource != null) {
                videoSource.dispose();
                videoSource = null;
            }

            if (localAudioTrack != null) {
                localAudioTrack.setEnabled(false);
                localAudioTrack.dispose();
                localAudioTrack = null;
            }

            if (audioSource != null) {
                audioSource.dispose();
                audioSource = null;
            }

        } catch (Exception e) {
            Log.e(TAG, "Error stopping local stream: " + e.getMessage());
        }
    }

    private PeerConnection peerConnection;

    public void createPeerConnection(PeerConnection.Observer observer) {
        if (factory == null) {
            initializeWebRTC();
        }

        PeerConnection.RTCConfiguration rtcConfig = new PeerConnection.RTCConfiguration(iceServers);
        peerConnection = factory.createPeerConnection(rtcConfig, observer);

        // Add streams
        if (localVideoTrack != null && localAudioTrack != null) {
            MediaStream stream = factory.createLocalMediaStream("102");
            stream.addTrack(localVideoTrack);
            stream.addTrack(localAudioTrack);
            peerConnection.addStream(stream);
        }
    }

    public void createOffer(SdpObserver sdpObserver) {
        if (peerConnection != null) {
            peerConnection.createOffer(sdpObserver, new MediaConstraints());
        }
    }

    public void createAnswer(SdpObserver sdpObserver) {
        if (peerConnection != null) {
            peerConnection.createAnswer(sdpObserver, new MediaConstraints());
        }
    }

    public void setLocalDescription(SdpObserver sdpObserver, SessionDescription sdp) {
        if (peerConnection != null) {
            peerConnection.setLocalDescription(sdpObserver, sdp);
        }
    }

    public void setRemoteDescription(SdpObserver sdpObserver, SessionDescription sdp) {
        if (peerConnection != null) {
            peerConnection.setRemoteDescription(sdpObserver, sdp);
        }
    }

    public void addIceCandidate(IceCandidate candidate) {
        if (peerConnection != null) {
            peerConnection.addIceCandidate(candidate);
        }
    }

    public PeerConnection getPeerConnection() {
        return peerConnection;
    }

    // ... existing startLocalStream, toggle, switch, cleanup methods ...

    public void closePeerConnection() {
        if (peerConnection != null) {
            peerConnection.close();
            peerConnection = null;
        }
    }

    public void cleanup() {
        closePeerConnection();
        stopLocalStream();

        if (localVideoView != null) {
            localVideoView.release();
            localVideoView = null;
        }

        if (remoteVideoView != null) {
            remoteVideoView.release();
            remoteVideoView = null;
        }

        if (eglBase != null) {
            eglBase.release();
            eglBase = null;
        }

        if (factory != null) {
            factory.dispose();
            factory = null;
        }
    }

    public void setCallStateListener(CallStateListener listener) {
        this.callStateListener = listener;
    }

    public boolean isVideoEnabled() {
        return isVideoEnabled;
    }

    public boolean isAudioEnabled() {
        return isAudioEnabled;
    }

    public List<PeerConnection.IceServer> getIceServers() {
        return iceServers;
    }

    public PeerConnectionFactory getFactory() {
        return factory;
    }

    public EglBase getEglBase() {
        return eglBase;
    }
}