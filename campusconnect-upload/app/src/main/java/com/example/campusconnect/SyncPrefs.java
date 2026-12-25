package com.example.campusconnect;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

/** SharedPreferences bookkeeping for offline-first sync. */
public final class SyncPrefs {

    private static final String KEY_CLOUD_URL = "cloud_url";
    private static final String KEY_LOCAL_REVISION = "local_revision";
    private static final String KEY_SYNCED_REVISION = "synced_revision";
    private static final String KEY_LAST_SYNC = "last_sync";
    private static final String KEY_SEEN = "seen_announcements";

    private SyncPrefs() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(CampusConnectApp.PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String getCloudUrl(Context context) {
        return prefs(context).getString(KEY_CLOUD_URL, "");
    }

    public static void setCloudUrl(Context context, String url) {
        String clean = url == null ? "" : url.trim();
        while (clean.endsWith("/")) {
            clean = clean.substring(0, clean.length() - 1);
        }
        prefs(context).edit().putString(KEY_CLOUD_URL, clean).apply();
    }

    public static long getLocalRevision(Context context) {
        return prefs(context).getLong(KEY_LOCAL_REVISION, 0);
    }

    /** Call after every local course change so the next sync uploads it. */
    public static void markLocalChange(Context context) {
        prefs(context).edit().putLong(KEY_LOCAL_REVISION, getLocalRevision(context) + 1).apply();
    }

    public static boolean hasPendingChanges(Context context) {
        return getLocalRevision(context) != prefs(context).getLong(KEY_SYNCED_REVISION, 0);
    }

    public static void markSynced(Context context, long revision) {
        prefs(context).edit()
                .putLong(KEY_SYNCED_REVISION, revision)
                .putLong(KEY_LAST_SYNC, System.currentTimeMillis())
                .apply();
    }

    public static long getLastSync(Context context) {
        return prefs(context).getLong(KEY_LAST_SYNC, 0);
    }

    public static Set<String> getSeenAnnouncements(Context context) {
        return new HashSet<>(prefs(context).getStringSet(KEY_SEEN, new HashSet<>()));
    }

    public static void setSeenAnnouncements(Context context, Set<String> ids) {
        prefs(context).edit().putStringSet(KEY_SEEN, ids).apply();
    }

    public static void clearSeenAnnouncements(Context context) {
        prefs(context).edit().remove(KEY_SEEN).apply();
    }
}
