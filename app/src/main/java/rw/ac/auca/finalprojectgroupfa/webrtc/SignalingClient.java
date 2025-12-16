package rw.ac.auca.finalprojectgroupfa.webrtc;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import org.webrtc.IceCandidate;
import org.webrtc.SessionDescription;

import java.util.HashMap;
import java.util.Map;

public class SignalingClient {
    private static final String TAG = "SignalingClient";
    private static final String CALLS_COLLECTION = "calls";
    private static final String CANDIDATES_COLLECTION = "candidates";

    private FirebaseFirestore db;
    private String meetingID;
    private SignalingInterface callback;

    public interface SignalingInterface {
        void onOfferReceived(SessionDescription description);

        void onAnswerReceived(SessionDescription description);

        void onIceCandidateReceived(IceCandidate candidate);

        void onSignalingError(String error);
    }

    public SignalingClient(String meetingID, SignalingInterface callback) {
        this.db = FirebaseFirestore.getInstance();
        this.meetingID = meetingID;
        this.callback = callback;
    }

    public void createOrJoin(String role) {
        Log.d(TAG, "createOrJoin called with role: " + role + ", meetingID: " + meetingID);
        // Simple logic: if role is "initiator", clear previous call data
        if ("initiator".equals(role)) {
            Log.d(TAG, "Clearing previous call data for initiator");
            db.collection(CALLS_COLLECTION).document(meetingID).delete();
        }

        // Listen for changes
        listenForSignalingEvents();
    }

    private void listenForSignalingEvents() {
        db.collection(CALLS_COLLECTION).document(meetingID)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        Log.e(TAG, "Listen failed: " + e);
                        if (callback != null) {
                            callback.onSignalingError("Firestore connection failed: " + e.getMessage());
                        }
                        return;
                    }

                    if (snapshot != null && snapshot.exists()) {
                        handleSignalingSnapshot(snapshot);
                    }
                });

        db.collection(CALLS_COLLECTION).document(meetingID)
                .collection(CANDIDATES_COLLECTION)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        Log.e(TAG, "ICE candidates listen failed: " + e);
                        if (callback != null) {
                            callback.onSignalingError("Failed to receive ICE candidates: " + e.getMessage());
                        }
                        return;
                    }

                    if (snapshots != null) {
                        for (com.google.firebase.firestore.DocumentChange dc : snapshots.getDocumentChanges()) {
                            if (dc.getType() == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                                handleIceCandidate(dc.getDocument());
                            }
                        }
                    }
                });
    }

    private void handleSignalingSnapshot(DocumentSnapshot snapshot) {
        if (snapshot.contains("type") && snapshot.contains("sdp")) {
            String type = snapshot.getString("type");
            String sdp = snapshot.getString("sdp");

            SessionDescription.Type sdpType;
            if ("OFFER".equalsIgnoreCase(type)) {
                sdpType = SessionDescription.Type.OFFER;
                callback.onOfferReceived(new SessionDescription(sdpType, sdp));
            } else if ("ANSWER".equalsIgnoreCase(type)) {
                sdpType = SessionDescription.Type.ANSWER;
                callback.onAnswerReceived(new SessionDescription(sdpType, sdp));
            }
        }
    }

    private void handleIceCandidate(DocumentSnapshot document) {
        String sdpMid = document.getString("sdpMid");
        Long sdpMLineIndex = document.getLong("sdpMLineIndex");
        String sdp = document.getString("sdp");

        if (sdpMid != null && sdpMLineIndex != null && sdp != null) {
            IceCandidate candidate = new IceCandidate(sdpMid, sdpMLineIndex.intValue(), sdp);
            callback.onIceCandidateReceived(candidate);
        }
    }

    public void sendOffer(SessionDescription sessionDescription) {
        Map<String, Object> offerMap = new HashMap<>();
        offerMap.put("type", "OFFER");
        offerMap.put("sdp", sessionDescription.description);

        db.collection(CALLS_COLLECTION).document(meetingID)
                .set(offerMap, SetOptions.merge())
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Offer sent"))
                .addOnFailureListener(e -> Log.e(TAG, "Error sending offer", e));
    }

    public void sendAnswer(SessionDescription sessionDescription) {
        Map<String, Object> answerMap = new HashMap<>();
        answerMap.put("type", "ANSWER");
        answerMap.put("sdp", sessionDescription.description);

        db.collection(CALLS_COLLECTION).document(meetingID)
                .set(answerMap, SetOptions.merge())
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Answer sent"))
                .addOnFailureListener(e -> Log.e(TAG, "Error sending answer", e));
    }

    public void sendIceCandidate(IceCandidate iceCandidate) {
        Map<String, Object> candidateMap = new HashMap<>();
        candidateMap.put("sdp", iceCandidate.sdp);
        candidateMap.put("sdpMid", iceCandidate.sdpMid);
        candidateMap.put("sdpMLineIndex", iceCandidate.sdpMLineIndex);

        db.collection(CALLS_COLLECTION).document(meetingID)
                .collection(CANDIDATES_COLLECTION)
                .add(candidateMap)
                .addOnSuccessListener(ref -> Log.d(TAG, "ICE Candidate sent"))
                .addOnFailureListener(e -> Log.e(TAG, "Error sending ICE", e));
    }

    public void checkRoomExists(com.google.android.gms.tasks.OnCompleteListener<DocumentSnapshot> listener) {
        db.collection(CALLS_COLLECTION).document(meetingID).get().addOnCompleteListener(listener);
    }
}