package rw.ac.auca.finalprojectgroupfa.services;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import rw.ac.auca.finalprojectgroupfa.R;
import rw.ac.auca.finalprojectgroupfa.activities.ChatActivity;
import rw.ac.auca.finalprojectgroupfa.activities.DoctorDashboardActivity;
import rw.ac.auca.finalprojectgroupfa.activities.PatientListActivity;
import java.util.Map;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private static final String TAG = "FCMService";
    private static final String CHANNEL_ID = "telehealth_notifications";
    private static final String CHANNEL_NAME = "Telehealth Notifications";

    @Override
    public void onNewToken(String token) {
        Log.d(TAG, "Refreshed token: " + token);
        // Send the token to your server if needed
        sendRegistrationToServer(token);
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        Log.d(TAG, "From: " + remoteMessage.getFrom());

        // Check if message contains a data payload
        if (remoteMessage.getData().size() > 0) {
            Log.d(TAG, "Message data payload: " + remoteMessage.getData());
            handleDataMessage(remoteMessage.getData());
        }

        // Check if message contains a notification payload
        if (remoteMessage.getNotification() != null) {
            Log.d(TAG, "Message Notification Body: " + remoteMessage.getNotification().getBody());
            sendNotification(
                    remoteMessage.getNotification().getTitle(),
                    remoteMessage.getNotification().getBody(),
                    remoteMessage.getData()
            );
        }
    }

    private void handleDataMessage(Map<String, String> data) {
        try {
            String type = data.get("type");
            String title = data.get("title");
            String message = data.get("message");
            String consultationId = data.get("consultationId");
            String patientName = data.get("patientName");

            Log.d(TAG, "Received data message - Type: " + type + ", Title: " + title);

            // Handle different notification types
            switch (type != null ? type : "") {
                case "new_consultation":
                    handleNewConsultationNotification(title, message, consultationId, patientName);
                    break;
                case "consultation_accepted":
                    handleConsultationAcceptedNotification(title, message, consultationId);
                    break;
                case "consultation_completed":
                    handleConsultationCompletedNotification(title, message, consultationId);
                    break;
                case "new_message":
                    handleNewMessageNotification(title, message, consultationId);
                    break;
                default:
                    sendNotification(title, message, data);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error handling data message: " + e.getMessage());
        }
    }

    private void handleNewConsultationNotification(String title, String message, String consultationId, String patientName) {
        // This notification is for doctors - new consultation request
        Intent intent = new Intent(this, DoctorDashboardActivity.class);
        intent.putExtra("SHOW_PENDING", true);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        sendNotification(title, message, intent);
    }

    private void handleConsultationAcceptedNotification(String title, String message, String consultationId) {
        // This notification is for CHWs - doctor accepted consultation
        Intent intent = new Intent(this, PatientListActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        sendNotification(title, message, intent);
    }

    private void handleConsultationCompletedNotification(String title, String message, String consultationId) {
        // Notification for both CHW and Doctor
        Intent intent = new Intent(this, PatientListActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        sendNotification(title, message, intent);
    }

    private void handleNewMessageNotification(String title, String message, String consultationId) {
        // Notification for new chat message
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("CONSULTATION_ID", consultationId);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        sendNotification(title, message, intent);
    }

    private void sendNotification(String title, String message, Intent intent) {
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        NotificationCompat.Builder notificationBuilder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setAutoCancel(true)
                        .setSound(defaultSoundUri)
                        .setContentIntent(pendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Telehealth application notifications");
            notificationManager.createNotificationChannel(channel);
        }

        // Use consultation ID or random ID for notification
        int notificationId = (int) System.currentTimeMillis();
        notificationManager.notify(notificationId, notificationBuilder.build());
    }

    private void sendNotification(String title, String message, Map<String, String> data) {
        // Default notification handler
        Intent intent = new Intent(this, PatientListActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        sendNotification(title, message, intent);
    }

    private void sendRegistrationToServer(String token) {
        // TODO: Send token to your server to associate with user
        Log.d(TAG, "Send token to server: " + token);

        // For now, we'll just log it. In production, you'd send this to your backend
        // to associate the FCM token with the user's account for targeted notifications
    }
}