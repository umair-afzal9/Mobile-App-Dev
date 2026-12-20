package com.example.commonscreens;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import java.util.List;

// Custom adapter: shows each Course (and its sync status) as a row in the ListView
public class CourseAdapter extends ArrayAdapter<Course> {

    public interface OnMoreClick {
        void onClick(View anchor, Course course);
    }

    private final OnMoreClick listener;

    public CourseAdapter(Context ctx, List<Course> data, OnMoreClick listener) {
        super(ctx, 0, data);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, View row, @NonNull ViewGroup parent) {
        if (row == null) {
            row = LayoutInflater.from(getContext()).inflate(R.layout.item_course, parent, false);
        }
        Course c = getItem(position);
        String status = getContext().getString(c.synced ? R.string.status_synced : R.string.status_pending);

        ((TextView) row.findViewById(R.id.tvTitle)).setText(c.title);
        ((TextView) row.findViewById(R.id.tvTeacher)).setText(c.teacher + "  -  " + status);
        row.findViewById(R.id.tvStar).setVisibility(c.fav ? View.VISIBLE : View.GONE);
        row.findViewById(R.id.btnMore).setOnClickListener(v -> listener.onClick(v, c));
        return row;
    }
}
