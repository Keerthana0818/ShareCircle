package com.sharecircle.model;

import java.sql.Timestamp;

/**
 * Represents an in-app notification for a user.
 */
public class Notification {
    private int notificationId;
    private int userId;
    private String type; // REQUEST_NEW, REQUEST_ACCEPTED, REQUEST_REJECTED, RETURN_REMINDER, EXCHANGE_COMPLETED, ANNOUNCEMENT
    private String title;
    private String message;
    private String linkUrl;
    private boolean read;
    private Timestamp createdAt;

    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getLinkUrl() { return linkUrl; }
    public void setLinkUrl(String linkUrl) { this.linkUrl = linkUrl; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getTypeBadgeLabel() {
        if (type == null) return "Update";
        switch (type) {
            case "REQUEST_NEW": return "New Request";
            case "REQUEST_ACCEPTED": return "Accepted";
            case "REQUEST_REJECTED": return "Declined";
            case "RETURN_REMINDER": return "Return Reminder";
            case "EXCHANGE_COMPLETED": return "Completed";
            case "ANNOUNCEMENT": return "Announcement";
            default: return "Update";
        }
    }
}
