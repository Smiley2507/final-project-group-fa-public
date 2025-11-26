package rw.ac.auca.finalprojectgroupfa.webrtc;

import android.util.Log;
import org.json.JSONException;
import org.json.JSONObject;
import io.socket.client.IO;
import io.socket.client.Socket;
import io.socket.emitter.Emitter;
import java.net.URISyntaxException;

public class SignalingClient {
    private static final String TAG = "SignalingClient";

    private Socket socket;
    private SignalingListener listener;
    private String roomId;
    private String userId;

    public interface SignalingListener {
        void onConnected();
        void onDisconnected();
        void onOfferReceived(String offer);
        void onAnswerReceived(String answer);
        void onIceCandidateReceived(String candidate, String sdpMid, int sdpMLineIndex);
        void onUserJoined(String userId);
        void onUserLeft(String userId);
        void onError(String error);
    }

    public SignalingClient(String serverUrl, String roomId, String userId) {
        this.roomId = roomId;
        this.userId = userId;

        try {
            IO.Options options = IO.Options.builder()
                    .setForceNew(true)
                    .build();

            socket = IO.socket(serverUrl, options);
            setupListeners();

        } catch (URISyntaxException e) {
            Log.e(TAG, "Invalid server URL: " + e.getMessage());
        }
    }

    private void setupListeners() {
        socket.on(Socket.EVENT_CONNECT, args -> {
            Log.d(TAG, "Connected to signaling server");
            joinRoom();
            if (listener != null) {
                listener.onConnected();
            }
        });

        socket.on(Socket.EVENT_DISCONNECT, args -> {
            Log.d(TAG, "Disconnected from signaling server");
            if (listener != null) {
                listener.onDisconnected();
            }
        });

        socket.on("user-joined", args -> {
            String joinedUserId = (String) args[0];
            Log.d(TAG, "User joined: " + joinedUserId);
            if (listener != null) {
                listener.onUserJoined(joinedUserId);
            }
        });

        socket.on("user-left", args -> {
            String leftUserId = (String) args[0];
            Log.d(TAG, "User left: " + leftUserId);
            if (listener != null) {
                listener.onUserLeft(leftUserId);
            }
        });

        socket.on("offer", args -> {
            try {
                JSONObject data = (JSONObject) args[0];
                String offer = data.getString("offer");
                Log.d(TAG, "Offer received");
                if (listener != null) {
                    listener.onOfferReceived(offer);
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing offer: " + e.getMessage());
            }
        });

        socket.on("answer", args -> {
            try {
                JSONObject data = (JSONObject) args[0];
                String answer = data.getString("answer");
                Log.d(TAG, "Answer received");
                if (listener != null) {
                    listener.onAnswerReceived(answer);
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing answer: " + e.getMessage());
            }
        });

        socket.on("ice-candidate", args -> {
            try {
                JSONObject data = (JSONObject) args[0];
                String candidate = data.getString("candidate");
                String sdpMid = data.getString("sdpMid");
                int sdpMLineIndex = data.getInt("sdpMLineIndex");
                Log.d(TAG, "ICE candidate received");
                if (listener != null) {
                    listener.onIceCandidateReceived(candidate, sdpMid, sdpMLineIndex);
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing ICE candidate: " + e.getMessage());
            }
        });
    }

    private void joinRoom() {
        try {
            JSONObject data = new JSONObject();
            data.put("roomId", roomId);
            data.put("userId", userId);
            socket.emit("join-room", data);
        } catch (JSONException e) {
            Log.e(TAG, "Error joining room: " + e.getMessage());
        }
    }

    public void connect() {
        if (socket != null && !socket.connected()) {
            socket.connect();
        }
    }

    public void disconnect() {
        if (socket != null && socket.connected()) {
            socket.disconnect();
        }
    }

    public void sendOffer(String offer) {
        try {
            JSONObject data = new JSONObject();
            data.put("roomId", roomId);
            data.put("offer", offer);
            socket.emit("offer", data);
        } catch (JSONException e) {
            Log.e(TAG, "Error sending offer: " + e.getMessage());
        }
    }

    public void sendAnswer(String answer) {
        try {
            JSONObject data = new JSONObject();
            data.put("roomId", roomId);
            data.put("answer", answer);
            socket.emit("answer", data);
        } catch (JSONException e) {
            Log.e(TAG, "Error sending answer: " + e.getMessage());
        }
    }

    public void sendIceCandidate(String candidate, String sdpMid, int sdpMLineIndex) {
        try {
            JSONObject data = new JSONObject();
            data.put("roomId", roomId);
            data.put("candidate", candidate);
            data.put("sdpMid", sdpMid);
            data.put("sdpMLineIndex", sdpMLineIndex);
            socket.emit("ice-candidate", data);
        } catch (JSONException e) {
            Log.e(TAG, "Error sending ICE candidate: " + e.getMessage());
        }
    }

    public void setSignalingListener(SignalingListener listener) {
        this.listener = listener;
    }

    public boolean isConnected() {
        return socket != null && socket.connected();
    }
}