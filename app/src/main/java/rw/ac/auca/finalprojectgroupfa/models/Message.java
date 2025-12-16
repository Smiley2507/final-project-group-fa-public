package rw.ac.auca.finalprojectgroupfa.models;

import java.util.Date;

public class Message {
    private String text;
    private String senderId;
    private String senderName;
    private String senderRole;
    private Date timestamp; // Use java.util.Date for Firestore

    // IMPORTANT: Firestore requires a no-argument constructor for deserialization
    public Message() {
    }

    public Message(String text, String senderId, String senderName, String senderRole, Date timestamp) {
        this.text = text;
        this.senderId = senderId;
        this.senderName = senderName;
        this.senderRole = senderRole;
        this.timestamp = timestamp;
    }

    // --- Getters ---
    public String getText() {
        return text;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getSenderRole() {
        return senderRole;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    // --- Setters (optional but good practice) ---
    public void setText(String text) {
        this.text = text;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public void setSenderRole(String senderRole) {
        this.senderRole = senderRole;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
