# CampusConnect - Campus Management & Student Portal

**CampusConnect** is a native Android application built with Java, Material 3 Design components, and Android ViewBinding. It serves as an integrated student portal providing authentication, course navigation, notifications, account management, and campus resources.

---

## 🚀 Features

- **Branded Splash Screen**:
  - Displays the CampusConnect logo and branding using **ConstraintLayout**.
  - Automatically transitions to the Login screen after ~2 seconds using `Handler` and `postDelayed()`.
  - Removes itself from the back stack via `finish()`.
- **Authentication & Validation**:
  - Simulated local authentication with hardcoded credentials (`user@example.com` / `Password@123`).
  - Clear error indications using `TextInputLayout.setError()` and `EditText.setError()`.
  - Password visibility toggle (`app:endIconMode="password_toggle"`).
  - Clears the navigation back stack upon login (`FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`).
- **User Registration**:
  - Vertical form layout demonstrating **LinearLayout**.
  - Validates full name, email format (`Patterns.EMAIL_ADDRESS`), password length (minimum 6 characters), and password matching.
  - Success feedback via `Toast` and returns to the Login screen.
- **Self-Service Password Recovery Flow**:
  - **Forgot Password Screen** built using **ConstraintLayout** with email validation.
  - Simulates sending a password recovery link with instant feedback (`Toast`/`Snackbar`).
  - **Reset Password Screen** validating new password strength and matching confirmation.
- **Interactive Dashboard**:
  - Demonstrates a 2-column **GridLayout** containing interactive `MaterialCardView` cards.
  - 6 Campus modules: **Profile**, **Courses**, **Notifications**, **Settings**, **Reports**, and **Help**.
  - Clicking any module displays a feedback `Toast`.
  - Profile card and top toolbar action menu navigate directly to `ProfileActivity`.
- **Student Profile**:
  - Built with **ConstraintLayout** displaying student name and email received via explicit `Intent` extras from `LoginActivity`.
  - **Logout Action**: Cleans up the back stack with `Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK`, returning to `LoginActivity`.
- **Theming & Alternative Resources**:
  - **Dark Mode (Night Mode)**: Supported via dedicated color palettes in `res/values/colors.xml` and `res/values-night/colors.xml`.
  - **Internationalization (i18n)**: English (default) in `res/values/strings.xml` and Spanish in `res/values-es/strings.xml`.
  - **Landscape Orientation**: Alternative layout `res/layout-land/activity_dashboard.xml` providing an optimized 3-column grid in landscape mode.
  - **Zero Hardcoded Strings**: 100% of user-facing text is extracted into `strings.xml`.

---

## 📐 Mandatory Layout Demonstration

The codebase explicitly showcases the three required Android layout systems:

1. **`LinearLayout` (Vertical Form)**:
   - [`activity_login.xml`](app/src/main/res/layout/activity_login.xml): Vertical login form with inputs and action buttons.
   - [`activity_register.xml`](app/src/main/res/layout/activity_register.xml): Vertical registration form with input controls.
2. **`ConstraintLayout`**:
   - [`activity_splash.xml`](app/src/main/res/layout/activity_splash.xml): Responsive centering and vertical chains for logo and title.
   - [`activity_forgot_password.xml`](app/src/main/res/layout/activity_forgot_password.xml): Flexible constraints positioning header, form card, and actions.
   - [`activity_profile.xml`](app/src/main/res/layout/activity_profile.xml): Centered avatar, badge, details card, and bottom-pinned logout button.
3. **`GridLayout` (2 Columns)**:
   - [`activity_dashboard.xml`](app/src/main/res/layout/activity_dashboard.xml): 2-column grid (`columnCount="2"`) displaying module cards with equal column and row weights.

---

## 🔤 Input Controls Specification

- **Person Name**: `inputType="textPersonName"` (Register screen)
- **Email Address**: `inputType="textEmailAddress"` (Login, Register, and Forgot Password screens)
- **Password**: `inputType="textPassword"` with `app:endIconMode="password_toggle"` (Login, Register, and Reset Password screens)

---

## 🗺️ Navigation Flows

All transitions between activities are performed using explicit `Intent`s:

```
1. Main Flow:
   SplashActivity (2s auto-nav) ──> LoginActivity ──> DashboardActivity ──> ProfileActivity ──> Logout (clears back stack to LoginActivity)

2. Registration Flow:
   LoginActivity ──> RegisterActivity ──> Toast + finish() ──> LoginActivity

3. Password Recovery Flow:
   LoginActivity ──> ForgotPasswordActivity ──> Toast + ResetPasswordActivity ──> Toast + finish() ──> LoginActivity
```

---

## 🔑 Demo Credentials

| Field | Value | Notes |
|---|---|---|
| **Email** | `user@example.com` | Hardcoded demo account |
| **Password** | `Password@123` | Case-sensitive password |
| **User Name** | `Abdul Shakoor` | Default student name passed to Dashboard & Profile |

---

## 🛠️ How to Build and Run

### Prerequisites
- JDK 11 or higher (or Android Studio bundled JBR)
- Android SDK installed (`compileSdk = 37`, `minSdk = 24`)

### Build Debug APK
Run the Gradle wrapper from the project root:
```bash
./gradlew assembleDebug
```
On Windows PowerShell:
```powershell
.\gradlew.bat assembleDebug
```
The output APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`

### Run Unit Tests
```powershell
.\gradlew.bat test
```

### Install and Launch on Emulator / Physical Device
```powershell
.\gradlew.bat installDebug
```
Or open the project in **Android Studio** and click the **Run ('app')** button (`Shift + F10`).

---

## 📱 Assignment 3 — Persistence, Adapters, Menus, Tabs & Navigation Drawer

### Features Added
- **Internal SQLite Data Persistence (`CampusDbHelper`)**:
  - Replaced hardcoded in-memory lists with an internal SQLite database (`campusconnect.db`) containing `courses` (`id`, `name`, `code`, `instructor`, `credit_hours`, `is_favorite`) and `notifications` (`id`, `icon_res_id`, `title`, `message`, `time`, `is_read`).
  - Automatically seeds the initial 5 courses and 6 notifications from `strings.xml` on first creation so the initial UI matches Assignment 2.
  - Supports full CRUD (`getAllCourses`, `insertCourse`, `updateCourse`, `updateCourseFavorite`, `deleteCourse`, `getAllNotifications`, `markNotificationRead`, `deleteNotification`, and transactional `resetDatabase`).
- **Default & Custom Adapters**:
  - **Custom RecyclerView Adapters** (`CoursesAdapter`, `NotificationsAdapter`) using `DiffUtil` for animated updates and listener interfaces for item click, long-press, and three-dot "more" button clicks.
  - **Default Adapter (`ArrayAdapter<String>`)** powering the `MaterialAutoCompleteTextView` filter/sort dropdown on the Courses tab (*All Courses*, *3 Credit Hours*, *4 Credit Hours*, *Favorites / Completed*, *Sort: Name (A–Z)*, *Sort: Credits (High–Low)*).
- **Tab Navigation (`TabLayout` + `ViewPager2` + `FragmentStateAdapter`)**:
  - `DashboardActivity` now hosts 3 tabs via `DashboardPagerAdapter` and `TabLayoutMediator`: **Home** (`HomeFragment`), **Courses** (`CoursesFragment`), and **Notifications** (`NotificationsFragment`).
  - `CoursesActivity` and `NotificationsActivity` remain thin host activities embedding `CoursesFragment` and `NotificationsFragment` so existing explicit Intents continue to work.
  - Home module cards for Courses and Notifications switch directly to the corresponding Dashboard tab.
- **Navigation Drawer (`DrawerLayout` + `NavigationView`)**:
  - Header (`nav_header_dashboard.xml`) shows the signed-in user's name and email.
  - Drawer items sync with the active tab, open Profile / Settings / Reports / Help activities, or log out (clearing the back stack to `LoginActivity`).
  - Integrates `ActionBarDrawerToggle` and an `OnBackPressedCallback` so pressing Back closes an open drawer first.
- **Menus (Options, Context, and Popup)**:
  - **Options Menu** (`menu_dashboard.xml`): Profile, Search Courses (`SearchView`), Add Course, Reset Demo Data (with confirmation dialog), Settings, and Logout; tab-specific actions toggle dynamically via `invalidateOptionsMenu()`.
  - **Context Menu** (`context_course.xml`): Long-pressing a course card triggers `View.OnCreateContextMenuListener` in `CoursesAdapter.CourseViewHolder` and `onContextItemSelected` in `CoursesFragment` for View Details, Edit, and Delete (with confirmation dialog).
  - **Popup Menus** (`popup_course.xml`, `popup_notification.xml`): Three-dot `ImageButton` on each card opens a `PopupMenu` for Course Details / `ACTION_SEND` Share / Favorite toggle, and Notification Mark as Read / Delete.
- **Add / Edit Course Dialog & Empty States**:
  - `dialog_course_edit.xml` with `MaterialAlertDialogBuilder` validates name, code, instructor, and credit hours (`1–6`) via `ValidationUtils` without dismissing on validation errors, plus empty-state views (`tvEmptyCourses`, `tvEmptyNotifications`).

### Data-Source Choice
- **SQLite (`SQLiteOpenHelper`)** was chosen as an internal, zero-dependency, relational persistence mechanism built into the Android SDK. It supports structured queries, row-level updates (e.g., `is_read` and `is_favorite` flags), transactional reset/re-seeding, and persistence across full app restarts without external libraries or network calls.

### Requirement-to-Implementation Mapping

| Requirement | Implementing Files / Classes |
|---|---|
| **Data Source (SQLite)** | [`CampusDbHelper.java`](app/src/main/java/com/example/campusconnect/CampusDbHelper.java), [`Course.java`](app/src/main/java/com/example/campusconnect/Course.java), [`NotificationItem.java`](app/src/main/java/com/example/campusconnect/NotificationItem.java) |
| **Adapters (Custom + Default)** | [`CoursesAdapter.java`](app/src/main/java/com/example/campusconnect/CoursesAdapter.java), [`NotificationsAdapter.java`](app/src/main/java/com/example/campusconnect/NotificationsAdapter.java), `ArrayAdapter` in [`CoursesFragment.java`](app/src/main/java/com/example/campusconnect/CoursesFragment.java) |
| **Tab Navigation** | [`DashboardActivity.java`](app/src/main/java/com/example/campusconnect/DashboardActivity.java), [`DashboardPagerAdapter.java`](app/src/main/java/com/example/campusconnect/DashboardPagerAdapter.java), [`HomeFragment.java`](app/src/main/java/com/example/campusconnect/HomeFragment.java), [`CoursesFragment.java`](app/src/main/java/com/example/campusconnect/CoursesFragment.java), [`NotificationsFragment.java`](app/src/main/java/com/example/campusconnect/NotificationsFragment.java), [`CoursesActivity.java`](app/src/main/java/com/example/campusconnect/CoursesActivity.java), [`NotificationsActivity.java`](app/src/main/java/com/example/campusconnect/NotificationsActivity.java) |
| **Navigation Drawer** | [`DashboardActivity.java`](app/src/main/java/com/example/campusconnect/DashboardActivity.java), [`activity_dashboard.xml`](app/src/main/res/layout/activity_dashboard.xml), [`layout-land/activity_dashboard.xml`](app/src/main/res/layout-land/activity_dashboard.xml), [`nav_header_dashboard.xml`](app/src/main/res/layout/nav_header_dashboard.xml), [`menu_drawer.xml`](app/src/main/res/menu/menu_drawer.xml) |
| **Options Menu (Toolbar)** | [`DashboardActivity.java`](app/src/main/java/com/example/campusconnect/DashboardActivity.java), [`menu_dashboard.xml`](app/src/main/res/menu/menu_dashboard.xml), [`menu_courses_standalone.xml`](app/src/main/res/menu/menu_courses_standalone.xml) |
| **Context Menu (Long-Press)** | [`CoursesAdapter.java`](app/src/main/java/com/example/campusconnect/CoursesAdapter.java), [`CoursesFragment.java`](app/src/main/java/com/example/campusconnect/CoursesFragment.java), [`context_course.xml`](app/src/main/res/menu/context_course.xml) |
| **Popup Menu (Three-Dot)** | [`CoursesFragment.java`](app/src/main/java/com/example/campusconnect/CoursesFragment.java), [`NotificationsFragment.java`](app/src/main/java/com/example/campusconnect/NotificationsFragment.java), [`item_course.xml`](app/src/main/res/layout/item_course.xml), [`item_notification.xml`](app/src/main/res/layout/item_notification.xml), [`popup_course.xml`](app/src/main/res/menu/popup_course.xml), [`popup_notification.xml`](app/src/main/res/menu/popup_notification.xml) |
| **Add / Edit Course & Validation** | [`dialog_course_edit.xml`](app/src/main/res/layout/dialog_course_edit.xml), [`CoursesFragment.java`](app/src/main/java/com/example/campusconnect/CoursesFragment.java), [`ValidationUtils.java`](app/src/main/java/com/example/campusconnect/ValidationUtils.java), [`ValidationUtilsTest.java`](app/src/test/java/com/example/campusconnect/ValidationUtilsTest.java) |


---

## 📥 Download the APK

[**Download CampusConnect.apk**](https://github.com/abdulshakoor6437/Campus_Connect_MA/releases/latest/download/CampusConnect.apk)

GitHub Actions builds it on every push to `main`. The link works after the first successful run. If an older copy signed with another key is installed, uninstall it first.

## 🧰 Smart Tools (open the navigation drawer)

| Requirement | Where it is |
|---|---|
| Offline storage | `CampusDbHelper` (SQLite), `SyncPrefs` (SharedPreferences), `CampusProvider` (ContentProvider) |
| Cloud sync | `SyncManager` with Firebase Realtime Database REST API |
| Web services (GET/PUT/POST) | `ApiClient`, `SyncManager`, `postman/` |
| WebView mini browser | `BrowserActivity`, `assets/portal.html` |
| Map | `MapActivity` (OpenStreetMap + Leaflet) |
| Notifications and broadcast | `NotificationHelper.broadcast(context, title, message)`, `AlertReceiver` |

### Cloud setup (Firebase)
1. In the [Firebase console](https://console.firebase.google.com/), create a project, then create a **Realtime Database** in test mode.
2. Copy the database URL (`https://…firebaseio.com` or `https://…firebasedatabase.app`).
3. In the app open **Cloud Sync & Alerts**, paste the URL and tap **Sync courses now**.

Test mode lets anyone who has the URL read and write, and it expires. Use it for demo data only; real use needs authentication and security rules.

Sync rule: unsent local changes are uploaded and replace the cloud copy; if there are none, the cloud copy is downloaded. Without a URL, announcements and feedback use the public demo API (`jsonplaceholder.typicode.com`), which returns placeholder Latin text and does not store what you send.

### Postman testing
Import `postman/CampusConnect.postman_collection.json`, set the `baseUrl` collection variable to your database URL, and run the requests. To demo alerts, run **Publish announcement**, then tap **Fetch announcements** in the app.
