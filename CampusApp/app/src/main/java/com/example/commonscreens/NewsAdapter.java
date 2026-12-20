package com.example.commonscreens;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import java.util.List;

// Custom adapter for the web service data
public class NewsAdapter extends ArrayAdapter<Post> {

    public NewsAdapter(Context ctx, List<Post> data) {
        super(ctx, 0, data);
    }

    @NonNull
    @Override
    public View getView(int position, View row, @NonNull ViewGroup parent) {
        if (row == null) {
            row = LayoutInflater.from(getContext()).inflate(R.layout.item_news, parent, false);
        }
        Post p = getItem(position);
        ((TextView) row.findViewById(R.id.tvNewsTitle)).setText(p.title);
        ((TextView) row.findViewById(R.id.tvNewsBody)).setText(p.body);
        return row;
    }
}
