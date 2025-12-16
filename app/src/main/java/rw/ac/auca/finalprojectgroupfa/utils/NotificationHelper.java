package rw.ac.auca.finalprojectgroupfa.utils;


import android.content.Context;
import android.util.Log;

import com.google.firebase.messaging.FirebaseMessaging;

public class NotificationHelper {
    private static final String TAG = "NotificationHelper";

    public static void subscribeToUserRole(Context context, String userRole, String userId) {
        // Subscribe to topics based on user role
        switch (userRole.toLowerCase()) {
            case "chw":
                FirebaseMessaging.getInstance().subscribeToTopic("chw_notifications")
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Log.d(TAG, "Subscribed to CHW notifications");
                            }
                        });
                // Subscribe to user-specific topic for direct messages
                FirebaseMessaging.getInstance().subscribeToTopic("user_" + userId)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Log.d(TAG, "Subscribed to user topic: user_" + userId);
                            }
                        });
                break;

            case "doctor":
            case "nurse":
                FirebaseMessaging.getInstance().subscribeToTopic("doctor_notifications")
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Log.d(TAG, "Subscribed to doctor notifications");
                            }
                        });
                FirebaseMessaging.getInstance().subscribeToTopic("user_" + userId)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Log.d(TAG, "Subscribed to user topic: user_" + userId);
                            }
                        });
                break;

            case "admin":
                FirebaseMessaging.getInstance().subscribeToTopic("admin_notifications")
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Log.d(TAG, "Subscribed to admin notifications");
                            }
                        });
                break;
        }
    }

    public static void unsubscribeFromAllTopics(String userId) {
        // Unsubscribe from all topics when user logs out
        String[] topics = {
                "chw_notifications",
                "doctor_notifications",
                "admin_notifications",
                "user_" + userId
        };

        for (String topic : topics) {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "Unsubscribed from topic: " + topic);
                        }
                    });
        }
    }
}