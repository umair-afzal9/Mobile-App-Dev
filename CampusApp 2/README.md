# Campus App - Android Assignments 2 and 3

An Android app (Java + XML). Assignment 2 added the common screens (login, register, dashboard and so on).
Assignment 3 extends the same app with a Courses module that has an adapter, a database, menus, tabs and a drawer.

## Assignment 2 Features (still working)
- Splash screen, then Login (email and password validation)
- Register, Forgot Password (simulated) and Reset Password
- Dashboard with a 2x2 grid of cards
- Profile screen with Logout
- Light and dark mode (`values-night/colors.xml`), all text in `strings.xml`
- LinearLayout, GridLayout and ConstraintLayout, explicit Intents

## Assignment 3 Features (new)
| Feature | Where |
|---|---|
| Custom adapter | `CourseAdapter` (extends `ArrayAdapter`) shows courses in a `ListView` |
| Data source | SQLite database `campus.db`, table `courses` (`DbHelper.java`) |
| Options menu | Top bar: Add Course, Refresh, Logout |
| Context menu | Long-press a course: Delete, Toggle Favorite |
| Popup menu | Tap the three dots on a course: Toggle Favorite, Details |
| Tab navigation | `TabLayout` with two tabs: All and Favorites |
| Navigation drawer | `DrawerLayout` + `NavigationView`: Dashboard, Courses, Profile, Logout |

## Data Source
SQLite (internal data). `DbHelper` extends `SQLiteOpenHelper`.
- `onCreate()` creates the `courses` table (id, title, teacher, fav) and adds 4 starting courses.
- Methods: `getCourses()`, `add()`, `delete()`, `setFav()`.

## Navigation Flow
```
Splash -> Login -> Dashboard -> Courses (tap the Courses card)
                       |             |-- Drawer: Dashboard / Courses / Profile / Logout
                       |             |-- Tabs: All | Favorites
                       |             |-- Options menu, Context menu, Popup menu
                       +-> Profile -> Logout -> Login
Login -> Register -> Login
Login -> Forgot Password -> Reset Password -> Login
```

## Test Account
- Email: `student@test.com`
- Password: `123456`

## How to Run
1. Open the project folder in Android Studio.
2. Wait for Gradle sync to finish.
3. Run on an emulator or a real phone.
4. Login, tap **Courses** on the Dashboard, then try the drawer, tabs and menus.

## Tech
Java, XML, SQLite, Material Components. Min SDK 24.
