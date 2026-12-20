# Campus App - Android Assignments 2, 3 and 4

An Android app (Java + XML). It started with the common screens (Assignment 2), then got a data module with menus, tabs and a drawer (Assignment 3), and now has offline support, web services, a WebView browser, a map, notifications and an AI text scanner (Assignment 4).

## Assignment 2 (common screens)
- Splash, Login, Register, Forgot Password, Reset Password, Dashboard, Profile with Logout
- Input validation, explicit Intents, light and dark mode, all text in `strings.xml`
- LinearLayout, GridLayout and ConstraintLayout

## Assignment 3 (adapter, data, menus, tabs, drawer)
- Courses screen with a custom adapter (`CourseAdapter`) and a SQLite database
- Options menu, context menu (long-press), popup menu (three dots)
- Tabs (All / Favorites) and a navigation drawer

## Assignment 4 (new)

| # | Component | Where it is in the app |
|---|---|---|
| 1 | Offline support (SharedPreferences + SQLite) | Login session, last sync time and last web page in SharedPreferences. Courses and news saved in SQLite |
| 1 | Cloud sync | Courses saved offline are sent to the cloud API with **Sync** (Dashboard card or Courses options menu) |
| 2 | Web services | **News** screen loads data from a REST API with Retrofit and keeps an offline copy. Test the API in Postman |
| 3 | WebView | **Browser** screen: address bar, progress bar, back navigation, and a local page from `assets` |
| 4 | Map (optional) | **Map** screen with OpenStreetMap (no API key) and an "Open in Maps app" button |
| 5 | Notifications (optional) | `NotificationHelper.show(context, title, text)`: one function used in many places |
| 6 | AI (optional) | **Scan Text** screen: Google ML Kit OCR reads text from a photo |

### Offline-first flow
```
Add a course -> saved in SQLite (Pending sync)
Tap Sync     -> online? -> POST each pending course to the API -> mark Synced -> notification
Open News    -> show saved news -> online? -> GET from API -> save in SQLite -> refresh the list
```

### Data storage

| Storage | Used for |
|---|---|
| SharedPreferences | user account, login session, last sync time, last browser URL |
| SQLite (`campus.db`) | `courses` table (with a `synced` flag) and `news` table (offline copy) |
| Cloud (web service) | courses are sent with a POST request |

**About the cloud:** the app uses the free test API `https://jsonplaceholder.typicode.com`. It accepts the requests and returns a response, but it does not really store the data. This shows the full sync flow without needing a server. To use a real cloud database (for example Firebase Firestore), replace the code in `SyncManager`.

### Test the API in Postman
1. Open Postman and choose **Import**, then select `postman/Campus_API.postman_collection.json`.
2. Run the three requests and take screenshots of each response:

| Request | Method and URL | Expected |
|---|---|---|
| GET news | `GET https://jsonplaceholder.typicode.com/posts?_limit=15` | `200 OK` and a JSON list of 15 posts |
| GET one post | `GET https://jsonplaceholder.typicode.com/posts/1` | `200 OK` and one post |
| POST course sync | `POST https://jsonplaceholder.typicode.com/posts` with a JSON body | `201 Created` and the new post with `id: 101` |

3. The app uses the same URLs: see `ApiService.java`.

### Permissions (AndroidManifest.xml)
- `INTERNET`: web service, WebView, map tiles
- `ACCESS_NETWORK_STATE`: checks if the phone is online
- `POST_NOTIFICATIONS`: notifications on Android 13 and newer (the app asks once on the Dashboard)

## Navigation Flow
```
Splash -> Login -> Dashboard
   |                  |-- Courses (drawer, tabs, 3 menus, Sync)
   |                  |-- News (web service + offline copy)
   |                  |-- Browser (WebView)
   |                  |-- Map
   |                  |-- Scan Text (OCR) -> can save a course
   |                  |-- Sync
   |                  |-- Notifications (test alert)
   |                  +-- Profile -> Logout -> Login
   +-- Dashboard (if already logged in)
Login -> Register -> Login
Login -> Forgot Password -> Reset Password -> Login
```
The drawer in the Courses screen also opens News, Browser, Map and Scan Text.

## Test Account
- Email: `student@test.com`
- Password: `123456`

## Project Structure
```
app/src/main/
|-- java/com/example/commonscreens/
|   |-- CampusApp, UserStore, AppPrefs        (SharedPreferences)
|   |-- DbHelper, Course, CourseAdapter       (SQLite + adapter)
|   |-- Post, ApiService, ApiClient           (web service, Retrofit)
|   |-- SyncManager, NetUtils                 (cloud sync, internet check)
|   |-- NotificationHelper                    (reusable alert function)
|   |-- Splash, Login, Register, ForgotPassword, ResetPassword, Dashboard, Profile
|   +-- Courses, News, Browser, Map, Scan activities
|-- res/ (layout, menu, drawable, values, values-night)
|-- assets/campus.html                        (local page for the WebView)
+-- AndroidManifest.xml
postman/Campus_API.postman_collection.json
```

## How to Run
1. Open the project folder in Android Studio and wait for Gradle sync (it needs internet to download libraries).
2. Run on an emulator or a phone (API 24+). The first run of Scan Text and Map needs internet.
3. Login, then try each card on the Dashboard.

## Quick Test Guide
- **Offline:** turn on airplane mode, open News (saved news still shows), add a course (it shows "Pending sync").
- **Sync:** turn the internet on, tap Sync. The course changes to "Synced" and a notification appears.
- **Browser:** tap Local Page to open the page from the assets folder.
- **Scan Text:** pick a photo with text, then tap Save as Course.

## Tech
Java, XML, SQLite, SharedPreferences, Retrofit + Gson, WebView, osmdroid (OpenStreetMap), Google ML Kit text recognition, Material Components. Min SDK 24.
