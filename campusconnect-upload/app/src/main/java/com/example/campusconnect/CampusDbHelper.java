package com.example.campusconnect;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * CampusDbHelper: Internal SQLite database helper managing persistent storage
 * for {@link Course} and {@link NotificationItem} records.
 *
 * <p>Assignment 3 (Data Source - SQLite): Replaces hardcoded lists with a local SQLite
 * database seeded from {@code strings.xml} on initial creation, and exposes CRUD operations
 * plus a reset-to-defaults operation.
 */
public class CampusDbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "campusconnect.db";
    public static final int DATABASE_VERSION = 1;

    // Courses table & columns
    public static final String TABLE_COURSES = "courses";
    public static final String COL_COURSE_ID = "id";
    public static final String COL_COURSE_NAME = "name";
    public static final String COL_COURSE_CODE = "code";
    public static final String COL_COURSE_INSTRUCTOR = "instructor";
    public static final String COL_COURSE_CREDITS = "credit_hours";
    public static final String COL_COURSE_FAVORITE = "is_favorite";

    // Notifications table & columns
    public static final String TABLE_NOTIFICATIONS = "notifications";
    public static final String COL_NOTIF_ID = "id";
    public static final String COL_NOTIF_ICON_RES_ID = "icon_res_id";
    public static final String COL_NOTIF_TITLE = "title";
    public static final String COL_NOTIF_MESSAGE = "message";
    public static final String COL_NOTIF_TIME = "time";
    public static final String COL_NOTIF_IS_READ = "is_read";

    private static volatile CampusDbHelper instance;
    private final Context appContext;

    /**
     * Returns the application-scoped singleton instance of {@link CampusDbHelper}.
     */
    public static CampusDbHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (CampusDbHelper.class) {
                if (instance == null) {
                    instance = new CampusDbHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private CampusDbHelper(Context appContext) {
        super(appContext, DATABASE_NAME, null, DATABASE_VERSION);
        this.appContext = appContext;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createCoursesTable = "CREATE TABLE " + TABLE_COURSES + " ("
                + COL_COURSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_COURSE_NAME + " TEXT NOT NULL, "
                + COL_COURSE_CODE + " TEXT NOT NULL, "
                + COL_COURSE_INSTRUCTOR + " TEXT NOT NULL, "
                + COL_COURSE_CREDITS + " INTEGER NOT NULL, "
                + COL_COURSE_FAVORITE + " INTEGER NOT NULL DEFAULT 0"
                + ")";

        String createNotificationsTable = "CREATE TABLE " + TABLE_NOTIFICATIONS + " ("
                + COL_NOTIF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOTIF_ICON_RES_ID + " INTEGER NOT NULL, "
                + COL_NOTIF_TITLE + " TEXT NOT NULL, "
                + COL_NOTIF_MESSAGE + " TEXT NOT NULL, "
                + COL_NOTIF_TIME + " TEXT NOT NULL, "
                + COL_NOTIF_IS_READ + " INTEGER NOT NULL DEFAULT 0"
                + ")";

        db.execSQL(createCoursesTable);
        db.execSQL(createNotificationsTable);

        seedDefaultData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATIONS);
        onCreate(db);
    }

    /**
     * Seeds the initial 5 courses and 6 notifications from {@code strings.xml}
     * so the initial UI matches Assignment 2.
     */
    private void seedDefaultData(SQLiteDatabase db) {
        insertCourseInternal(db, new Course(
                appContext.getString(R.string.course_1_name),
                appContext.getString(R.string.course_1_code),
                appContext.getString(R.string.course_1_instructor),
                3
        ));
        insertCourseInternal(db, new Course(
                appContext.getString(R.string.course_2_name),
                appContext.getString(R.string.course_2_code),
                appContext.getString(R.string.course_2_instructor),
                4
        ));
        insertCourseInternal(db, new Course(
                appContext.getString(R.string.course_3_name),
                appContext.getString(R.string.course_3_code),
                appContext.getString(R.string.course_3_instructor),
                3
        ));
        insertCourseInternal(db, new Course(
                appContext.getString(R.string.course_4_name),
                appContext.getString(R.string.course_4_code),
                appContext.getString(R.string.course_4_instructor),
                3
        ));
        insertCourseInternal(db, new Course(
                appContext.getString(R.string.course_5_name),
                appContext.getString(R.string.course_5_code),
                appContext.getString(R.string.course_5_instructor),
                4
        ));

        insertNotificationInternal(db, new NotificationItem(
                R.drawable.ic_assignment,
                appContext.getString(R.string.notif_1_title),
                appContext.getString(R.string.notif_1_msg),
                appContext.getString(R.string.notif_1_time)
        ));
        insertNotificationInternal(db, new NotificationItem(
                R.drawable.ic_schedule,
                appContext.getString(R.string.notif_2_title),
                appContext.getString(R.string.notif_2_msg),
                appContext.getString(R.string.notif_2_time)
        ));
        insertNotificationInternal(db, new NotificationItem(
                R.drawable.ic_reports,
                appContext.getString(R.string.notif_3_title),
                appContext.getString(R.string.notif_3_msg),
                appContext.getString(R.string.notif_3_time)
        ));
        insertNotificationInternal(db, new NotificationItem(
                R.drawable.ic_courses,
                appContext.getString(R.string.notif_4_title),
                appContext.getString(R.string.notif_4_msg),
                appContext.getString(R.string.notif_4_time)
        ));
        insertNotificationInternal(db, new NotificationItem(
                R.drawable.ic_notifications,
                appContext.getString(R.string.notif_5_title),
                appContext.getString(R.string.notif_5_msg),
                appContext.getString(R.string.notif_5_time)
        ));
        insertNotificationInternal(db, new NotificationItem(
                R.drawable.ic_profile,
                appContext.getString(R.string.notif_6_title),
                appContext.getString(R.string.notif_6_msg),
                appContext.getString(R.string.notif_6_time)
        ));
    }

    private long insertCourseInternal(SQLiteDatabase db, Course course) {
        ContentValues values = new ContentValues();
        values.put(COL_COURSE_NAME, course.getName());
        values.put(COL_COURSE_CODE, course.getCode());
        values.put(COL_COURSE_INSTRUCTOR, course.getInstructor());
        values.put(COL_COURSE_CREDITS, course.getCreditHours());
        values.put(COL_COURSE_FAVORITE, course.isFavorite() ? 1 : 0);
        return db.insert(TABLE_COURSES, null, values);
    }

    private long insertNotificationInternal(SQLiteDatabase db, NotificationItem item) {
        ContentValues values = new ContentValues();
        values.put(COL_NOTIF_ICON_RES_ID, item.getIconResId());
        values.put(COL_NOTIF_TITLE, item.getTitle());
        values.put(COL_NOTIF_MESSAGE, item.getMessage());
        values.put(COL_NOTIF_TIME, item.getTime());
        values.put(COL_NOTIF_IS_READ, item.isRead() ? 1 : 0);
        return db.insert(TABLE_NOTIFICATIONS, null, values);
    }

    private boolean isDrawable(int resId) {
        try {
            return "drawable".equals(appContext.getResources().getResourceTypeName(resId));
        } catch (android.content.res.Resources.NotFoundException e) {
            return false;
        }
    }

    /**
     * Replaces local courses with the cloud copy, unless the user edited something while the
     * download was running.
     */
    public synchronized boolean replaceCoursesIfUnchanged(List<Course> courses, long expectedRevision) {
        if (SyncPrefs.getLocalRevision(appContext) != expectedRevision) {
            return false;
        }
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_COURSES, null, null);
            for (Course course : courses) {
                ContentValues values = new ContentValues();
                values.put(COL_COURSE_ID, course.getId());
                values.put(COL_COURSE_NAME, course.getName());
                values.put(COL_COURSE_CODE, course.getCode());
                values.put(COL_COURSE_INSTRUCTOR, course.getInstructor());
                values.put(COL_COURSE_CREDITS, course.getCreditHours());
                values.put(COL_COURSE_FAVORITE, course.isFavorite() ? 1 : 0);
                db.insertOrThrow(TABLE_COURSES, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return true;
    }

    /** Stores a notification received from a web service. */
    public long insertNotification(NotificationItem item) {
        return insertNotificationInternal(getWritableDatabase(), item);
    }

    // ==================== Courses CRUD ====================

    /**
     * Fetches all courses stored in SQLite ordered by insertion ID.
     */
    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_COURSES,
                null,
                null,
                null,
                null,
                null,
                COL_COURSE_ID + " ASC"
        )) {
            int idxId = cursor.getColumnIndexOrThrow(COL_COURSE_ID);
            int idxName = cursor.getColumnIndexOrThrow(COL_COURSE_NAME);
            int idxCode = cursor.getColumnIndexOrThrow(COL_COURSE_CODE);
            int idxInstructor = cursor.getColumnIndexOrThrow(COL_COURSE_INSTRUCTOR);
            int idxCredits = cursor.getColumnIndexOrThrow(COL_COURSE_CREDITS);
            int idxFavorite = cursor.getColumnIndexOrThrow(COL_COURSE_FAVORITE);

            while (cursor.moveToNext()) {
                courses.add(new Course(
                        cursor.getLong(idxId),
                        cursor.getString(idxName),
                        cursor.getString(idxCode),
                        cursor.getString(idxInstructor),
                        cursor.getInt(idxCredits),
                        cursor.getInt(idxFavorite) == 1
                ));
            }
        }
        return courses;
    }

    /**
     * Inserts a new course and returns its generated row ID.
     */
    public synchronized long insertCourse(Course course) {
        SQLiteDatabase db = getWritableDatabase();
        long id = insertCourseInternal(db, course);
        SyncPrefs.markLocalChange(appContext);
        return id;
    }

    /**
     * Updates an existing course matching {@code course.getId()}.
     */
    public synchronized int updateCourse(Course course) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_COURSE_NAME, course.getName());
        values.put(COL_COURSE_CODE, course.getCode());
        values.put(COL_COURSE_INSTRUCTOR, course.getInstructor());
        values.put(COL_COURSE_CREDITS, course.getCreditHours());
        values.put(COL_COURSE_FAVORITE, course.isFavorite() ? 1 : 0);
        int rows = db.update(
                TABLE_COURSES,
                values,
                COL_COURSE_ID + " = ?",
                new String[]{String.valueOf(course.getId())}
        );
        SyncPrefs.markLocalChange(appContext);
        return rows;
    }

    /**
     * Updates only the favorite/completed flag for a given course ID.
     */
    public synchronized int updateCourseFavorite(long courseId, boolean isFavorite) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_COURSE_FAVORITE, isFavorite ? 1 : 0);
        int rows = db.update(
                TABLE_COURSES,
                values,
                COL_COURSE_ID + " = ?",
                new String[]{String.valueOf(courseId)}
        );
        SyncPrefs.markLocalChange(appContext);
        return rows;
    }

    /**
     * Deletes a course by its SQLite row ID.
     */
    public synchronized int deleteCourse(long courseId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(
                TABLE_COURSES,
                COL_COURSE_ID + " = ?",
                new String[]{String.valueOf(courseId)}
        );
        SyncPrefs.markLocalChange(appContext);
        return rows;
    }

    // ==================== Notifications CRUD ====================

    /**
     * Fetches all notifications stored in SQLite ordered by insertion ID.
     */
    public List<NotificationItem> getAllNotifications() {
        List<NotificationItem> notifications = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_NOTIFICATIONS,
                null,
                null,
                null,
                null,
                null,
                COL_NOTIF_ID + " ASC"
        )) {
            int idxId = cursor.getColumnIndexOrThrow(COL_NOTIF_ID);
            int idxIcon = cursor.getColumnIndexOrThrow(COL_NOTIF_ICON_RES_ID);
            int idxTitle = cursor.getColumnIndexOrThrow(COL_NOTIF_TITLE);
            int idxMsg = cursor.getColumnIndexOrThrow(COL_NOTIF_MESSAGE);
            int idxTime = cursor.getColumnIndexOrThrow(COL_NOTIF_TIME);
            int idxRead = cursor.getColumnIndexOrThrow(COL_NOTIF_IS_READ);

            while (cursor.moveToNext()) {
                int iconResId = cursor.getInt(idxIcon);
                // Resource ids can change between builds; fall back if the stored one is stale.
                if (!isDrawable(iconResId)) {
                    iconResId = R.drawable.ic_notifications;
                }
                notifications.add(new NotificationItem(
                        cursor.getLong(idxId),
                        iconResId,
                        cursor.getString(idxTitle),
                        cursor.getString(idxMsg),
                        cursor.getString(idxTime),
                        cursor.getInt(idxRead) == 1
                ));
            }
        }
        return notifications;
    }

    /**
     * Deletes a notification by its SQLite row ID.
     */
    public int deleteNotification(long notificationId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(
                TABLE_NOTIFICATIONS,
                COL_NOTIF_ID + " = ?",
                new String[]{String.valueOf(notificationId)}
        );
    }

    /**
     * Marks a notification as read (or unread) in SQLite.
     */
    public int markNotificationRead(long notificationId, boolean isRead) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOTIF_IS_READ, isRead ? 1 : 0);
        return db.update(
                TABLE_NOTIFICATIONS,
                values,
                COL_NOTIF_ID + " = ?",
                new String[]{String.valueOf(notificationId)}
        );
    }

    /**
     * Convenience overload marking a notification as read.
     */
    public int markNotificationRead(long notificationId) {
        return markNotificationRead(notificationId, true);
    }

    /**
     * Clears both tables and re-seeds the default 5 courses and 6 notifications
     * inside a single database transaction.
     */
    public synchronized void resetDatabase() {
        SyncPrefs.clearSeenAnnouncements(appContext);
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_COURSES, null, null);
            db.delete(TABLE_NOTIFICATIONS, null, null);
            seedDefaultData(db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        SyncPrefs.markLocalChange(appContext);
    }
}

