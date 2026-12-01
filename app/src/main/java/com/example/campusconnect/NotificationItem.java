package com.example.campusconnect;

/**
 * NotificationItem: Model class representing a campus alert or announcement.
 * Assignment 3 (Data Source & Adapters): Extended with SQLite primary key {@code id}
 * and {@code read} status while preserving the Assignment 2 constructor.
 */
public class NotificationItem {
    private final long id;
    private final int iconResId;
    private final String title;
    private final String message;
    private final String time;
    private final boolean read;

    public NotificationItem(int iconResId, String title, String message, String time) {
        this(-1L, iconResId, title, message, time, false);
    }

    public NotificationItem(long id, int iconResId, String title, String message, String time, boolean read) {
        this.id = id;
        this.iconResId = iconResId;
        this.title = title;
        this.message = message;
        this.time = time;
        this.read = read;
    }

    public long getId() {
        return id;
    }

    public int getIconResId() {
        return iconResId;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getTime() {
        return time;
    }

    public boolean isRead() {
        return read;
    }
}
