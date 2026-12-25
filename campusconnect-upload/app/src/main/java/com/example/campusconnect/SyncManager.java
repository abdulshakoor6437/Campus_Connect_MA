package com.example.campusconnect;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Cloud sync and web services. SQLite is the source used by the UI, so the app works offline.
 *
 * <p>Sync rule: unsent local changes are uploaded (local wins); otherwise the cloud copy is
 * downloaded. The cloud is a Firebase Realtime Database used through its REST API.
 */
public final class SyncManager {

    public interface Callback {
        void onDone(String message);
    }

    private static final String DEMO_API = "https://jsonplaceholder.typicode.com";

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private SyncManager() {
    }

    public static void syncCourses(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            String message;
            try {
                message = doSync(app);
            } catch (IOException e) {
                message = app.getString(R.string.sync_offline);
            } catch (JSONException | IllegalArgumentException | ClassCastException e) {
                message = app.getString(R.string.sync_bad_data);
            }
            deliver(callback, message);
        });
    }

    private static String doSync(Context context) throws IOException, JSONException {
        String base = SyncPrefs.getCloudUrl(context);
        if (!base.startsWith("https://")) {
            return context.getString(R.string.sync_no_url);
        }
        String endpoint = base + "/campusconnect/courses.json";
        CampusDbHelper db = CampusDbHelper.getInstance(context);
        long revision = SyncPrefs.getLocalRevision(context);

        if (!SyncPrefs.hasPendingChanges(context)) {
            String remote = ApiClient.request("GET", endpoint, null).trim();
            if (!remote.equals("null")) {
                List<Course> courses = parseCourses(new JSONObject(remote));
                if (db.replaceCoursesIfUnchanged(courses, revision)) {
                    SyncPrefs.markSynced(context, revision);
                    return context.getString(R.string.sync_downloaded, courses.size());
                }
                return context.getString(R.string.sync_changed_meanwhile);
            }
        }

        List<Course> local = db.getAllCourses();
        ApiClient.request("PUT", endpoint, toJson(local).toString());
        SyncPrefs.markSynced(context, revision);
        NotificationHelper.broadcast(context,
                context.getString(R.string.alert_sync_title),
                context.getString(R.string.sync_uploaded, local.size()));
        return context.getString(R.string.sync_uploaded, local.size());
    }

    static JSONObject toJson(List<Course> courses) throws JSONException {
        JSONArray array = new JSONArray();
        for (Course course : courses) {
            array.put(new JSONObject()
                    .put("id", course.getId())
                    .put("name", course.getName())
                    .put("code", course.getCode())
                    .put("instructor", course.getInstructor())
                    .put("creditHours", course.getCreditHours())
                    .put("favorite", course.isFavorite()));
        }
        return new JSONObject().put("updatedAt", System.currentTimeMillis()).put("courses", array);
    }

    static List<Course> parseCourses(JSONObject root) throws JSONException {
        // "updatedAt" proves this is our document. Firebase drops empty arrays.
        root.getLong("updatedAt");
        List<Course> courses = new ArrayList<>();
        JSONArray array = root.optJSONArray("courses");
        for (int i = 0; array != null && i < array.length(); i++) {
            JSONObject item = array.getJSONObject(i);
            courses.add(new Course(
                    item.getLong("id"),
                    item.getString("name"),
                    item.getString("code"),
                    item.getString("instructor"),
                    item.getInt("creditHours"),
                    item.optBoolean("favorite")));
        }
        return courses;
    }

    /** GET: stores new announcements in SQLite (readable offline) and raises a device alert. */
    public static void fetchAnnouncements(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            String message;
            try {
                int added = doFetch(app);
                message = app.getString(R.string.announcements_added, added);
            } catch (IOException e) {
                message = app.getString(R.string.sync_offline);
            } catch (JSONException e) {
                message = app.getString(R.string.sync_bad_data);
            }
            deliver(callback, message);
        });
    }

    private static int doFetch(Context context) throws IOException, JSONException {
        String base = SyncPrefs.getCloudUrl(context);
        Set<String> seen = SyncPrefs.getSeenAnnouncements(context);
        List<String[]> found = new ArrayList<>();

        if (base.startsWith("https://")) {
            String body = ApiClient.request("GET", base + "/campusconnect/announcements.json", null).trim();
            if (!body.equals("null")) {
                JSONObject root = new JSONObject(body);
                for (Iterator<String> keys = root.keys(); keys.hasNext(); ) {
                    String key = keys.next();
                    JSONObject item = root.getJSONObject(key);
                    found.add(new String[]{"cloud:" + key, item.getString("title"), item.getString("message")});
                }
            }
        } else {
            JSONArray posts = new JSONArray(ApiClient.request("GET", DEMO_API + "/posts?_limit=3", null));
            for (int i = 0; i < posts.length(); i++) {
                JSONObject post = posts.getJSONObject(i);
                found.add(new String[]{"demo:" + post.getInt("id"), post.getString("title"), post.getString("body")});
            }
        }

        CampusDbHelper db = CampusDbHelper.getInstance(context);
        int added = 0;
        String latestTitle = null;
        for (String[] announcement : found) {
            if (seen.add(announcement[0])) {
                db.insertNotification(new NotificationItem(
                        R.drawable.ic_notifications,
                        announcement[1],
                        announcement[2],
                        context.getString(R.string.time_just_now)));
                latestTitle = announcement[1];
                added++;
            }
        }
        SyncPrefs.setSeenAnnouncements(context, seen);
        if (added > 0) {
            NotificationHelper.broadcast(context, context.getString(R.string.alert_announcement_title), latestTitle);
        }
        return added;
    }

    /** POST: sends student feedback to the cloud (or to the demo API). */
    public static void sendFeedback(Context context, String text, Callback callback) {
        Context app = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            String message;
            try {
                String base = SyncPrefs.getCloudUrl(app);
                String url = base.startsWith("https://")
                        ? base + "/campusconnect/feedback.json"
                        : DEMO_API + "/posts";
                JSONObject body = new JSONObject()
                        .put("message", text)
                        .put("createdAt", System.currentTimeMillis());
                ApiClient.request("POST", url, body.toString());
                message = app.getString(R.string.feedback_sent);
            } catch (IOException e) {
                message = app.getString(R.string.feedback_failed);
            } catch (JSONException | IllegalArgumentException e) {
                message = app.getString(R.string.sync_bad_data);
            }
            deliver(callback, message);
        });
    }

    private static void deliver(Callback callback, String message) {
        if (callback != null) {
            MAIN.post(() -> callback.onDone(message));
        }
    }
}
