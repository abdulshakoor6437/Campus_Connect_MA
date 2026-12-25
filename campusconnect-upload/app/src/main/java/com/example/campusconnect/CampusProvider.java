package com.example.campusconnect;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

/** Internal (not exported) ContentProvider over the courses and notifications tables. */
public class CampusProvider extends ContentProvider {

    public static final String AUTHORITY = "com.example.campusconnect.provider";
    public static final Uri COURSES_URI = Uri.parse("content://" + AUTHORITY + "/courses");
    public static final Uri NOTIFICATIONS_URI = Uri.parse("content://" + AUTHORITY + "/notifications");

    private static final int COURSES = 1;
    private static final int COURSE_ID = 2;
    private static final int NOTIFICATIONS = 3;
    private static final int NOTIFICATION_ID = 4;

    private static final UriMatcher MATCHER = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        MATCHER.addURI(AUTHORITY, "courses", COURSES);
        MATCHER.addURI(AUTHORITY, "courses/#", COURSE_ID);
        MATCHER.addURI(AUTHORITY, "notifications", NOTIFICATIONS);
        MATCHER.addURI(AUTHORITY, "notifications/#", NOTIFICATION_ID);
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    private CampusDbHelper db() {
        return CampusDbHelper.getInstance(getContext());
    }

    private String table(Uri uri) {
        switch (MATCHER.match(uri)) {
            case COURSES:
            case COURSE_ID:
                return CampusDbHelper.TABLE_COURSES;
            case NOTIFICATIONS:
            case NOTIFICATION_ID:
                return CampusDbHelper.TABLE_NOTIFICATIONS;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }

    private boolean isSingleItem(Uri uri) {
        int match = MATCHER.match(uri);
        return match == COURSE_ID || match == NOTIFICATION_ID;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sortOrder) {
        String table = table(uri);
        if (isSingleItem(uri)) {
            selection = "id = ?";
            args = new String[]{String.valueOf(ContentUris.parseId(uri))};
        }
        Cursor cursor = db().getReadableDatabase()
                .query(table, projection, selection, args, null, null, sortOrder);
        cursor.setNotificationUri(getContext().getContentResolver(), uri);
        return cursor;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        SQLiteDatabase database = db().getWritableDatabase();
        long id = database.insertOrThrow(table(uri), null, values);
        changed(uri);
        return ContentUris.withAppendedId(uri, id);
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] args) {
        if (isSingleItem(uri)) {
            selection = "id = ?";
            args = new String[]{String.valueOf(ContentUris.parseId(uri))};
        }
        int count = db().getWritableDatabase().update(table(uri), values, selection, args);
        changed(uri);
        return count;
    }

    @Override
    public int delete(Uri uri, String selection, String[] args) {
        if (isSingleItem(uri)) {
            selection = "id = ?";
            args = new String[]{String.valueOf(ContentUris.parseId(uri))};
        }
        int count = db().getWritableDatabase().delete(table(uri), selection, args);
        changed(uri);
        return count;
    }

    private void changed(Uri uri) {
        if (CampusDbHelper.TABLE_COURSES.equals(table(uri))) {
            SyncPrefs.markLocalChange(getContext());
        }
        getContext().getContentResolver().notifyChange(uri, null);
    }

    @Override
    public String getType(Uri uri) {
        String kind = isSingleItem(uri) ? "item" : "dir";
        return "vnd.android.cursor." + kind + "/vnd." + AUTHORITY + "." + table(uri);
    }
}
