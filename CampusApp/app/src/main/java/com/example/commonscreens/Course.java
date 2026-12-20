package com.example.commonscreens;

public class Course {
    public int id;
    public String title, teacher;
    public boolean fav, synced;

    public Course(int id, String title, String teacher, boolean fav, boolean synced) {
        this.id = id;
        this.title = title;
        this.teacher = teacher;
        this.fav = fav;
        this.synced = synced;
    }
}
