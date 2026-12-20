package com.example.commonscreens;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

// Local data source (SQLite): courses (with sync flag) and cached news
public class DbHelper extends SQLiteOpenHelper {

    public DbHelper(Context c) {
        super(c, "campus.db", null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE courses(id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT, teacher TEXT, fav INTEGER DEFAULT 0, synced INTEGER DEFAULT 0)");
        db.execSQL("CREATE TABLE news(id INTEGER PRIMARY KEY, title TEXT, body TEXT)");

        String[][] seed = {
                {"Android Development", "Dr. Ali"},
                {"Machine Learning", "Dr. Sara"},
                {"Data Structures", "Dr. Khan"},
                {"Databases", "Dr. Noor"}
        };
        for (String[] s : seed) {
            db.execSQL("INSERT INTO courses(title,teacher,fav,synced) VALUES(?,?,0,0)", s);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS courses");
        db.execSQL("DROP TABLE IF EXISTS news");
        onCreate(db);
    }

    // ---------- Courses ----------
    private List<Course> readCourses(String where) {
        List<Course> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,title,teacher,fav,synced FROM courses" + where, null);
        while (c.moveToNext()) {
            list.add(new Course(c.getInt(0), c.getString(1), c.getString(2),
                    c.getInt(3) == 1, c.getInt(4) == 1));
        }
        c.close();
        return list;
    }

    public List<Course> getCourses(boolean favOnly) {
        return readCourses(favOnly ? " WHERE fav=1" : "");
    }

    public List<Course> getUnsynced() {
        return readCourses(" WHERE synced=0");
    }

    public void add(String title) {
        getWritableDatabase().execSQL(
                "INSERT INTO courses(title,teacher,fav,synced) VALUES(?,?,0,0)",
                new Object[]{title, "TBA"});
    }

    public void delete(int id) {
        getWritableDatabase().delete("courses", "id=?", new String[]{String.valueOf(id)});
    }

    public void setFav(int id, boolean fav) {
        getWritableDatabase().execSQL("UPDATE courses SET fav=? WHERE id=?",
                new Object[]{fav ? 1 : 0, id});
    }

    public void markSynced(int id) {
        getWritableDatabase().execSQL("UPDATE courses SET synced=1 WHERE id=?",
                new Object[]{id});
    }

    // ---------- News cache (offline copy of the web service data) ----------
    public void saveNews(List<Post> posts) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("news", null, null);
            for (Post p : posts) {
                db.execSQL("INSERT INTO news(id,title,body) VALUES(?,?,?)",
                        new Object[]{p.id, p.title, p.body});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<Post> getNews() {
        List<Post> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,title,body FROM news ORDER BY id", null);
        while (c.moveToNext()) {
            list.add(new Post(0, c.getInt(0), c.getString(1), c.getString(2)));
        }
        c.close();
        return list;
    }
}
