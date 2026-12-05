package com.example.commonscreens;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

// Data source: SQLite database (internal data)
public class DbHelper extends SQLiteOpenHelper {

    public DbHelper(Context c) {
        super(c, "campus.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE courses(id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT, teacher TEXT, fav INTEGER DEFAULT 0)");
        String[][] seed = {
                {"Android Development", "Dr. Ali"},
                {"Machine Learning", "Dr. Sara"},
                {"Data Structures", "Dr. Khan"},
                {"Databases", "Dr. Noor"}
        };
        for (String[] s : seed) {
            db.execSQL("INSERT INTO courses(title,teacher,fav) VALUES(?,?,0)", s);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS courses");
        onCreate(db);
    }

    public List<Course> getCourses(boolean favOnly) {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT id,title,teacher,fav FROM courses"
                + (favOnly ? " WHERE fav=1" : "");
        Cursor c = getReadableDatabase().rawQuery(sql, null);
        while (c.moveToNext()) {
            list.add(new Course(c.getInt(0), c.getString(1), c.getString(2), c.getInt(3) == 1));
        }
        c.close();
        return list;
    }

    public void add(String title) {
        getWritableDatabase().execSQL(
                "INSERT INTO courses(title,teacher,fav) VALUES(?,?,0)",
                new Object[]{title, "TBA"});
    }

    public void delete(int id) {
        getWritableDatabase().delete("courses", "id=?", new String[]{String.valueOf(id)});
    }

    public void setFav(int id, boolean fav) {
        getWritableDatabase().execSQL("UPDATE courses SET fav=? WHERE id=?",
                new Object[]{fav ? 1 : 0, id});
    }
}
