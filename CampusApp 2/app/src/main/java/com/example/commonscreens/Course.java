package com.example.commonscreens;

public class Course {
    public int id;
    public String title, teacher;
    public boolean fav;

    public Course(int id, String title, String teacher, boolean fav) {
        this.id = id;
        this.title = title;
        this.teacher = teacher;
        this.fav = fav;
    }
}
