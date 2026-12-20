package com.example.commonscreens;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Web service screen: loads news from a REST API and keeps an offline copy in SQLite
public class NewsActivity extends AppCompatActivity {

    DbHelper db;
    NewsAdapter adapter;
    List<Post> data = new ArrayList<>();
    TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_news);
        db = new DbHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tvStatus = findViewById(R.id.tvStatus);
        ListView list = findViewById(R.id.list);
        list.setEmptyView(findViewById(R.id.tvEmpty));
        adapter = new NewsAdapter(this, data);
        list.setAdapter(adapter);

        showSaved();     // 1. show the offline copy first
        refresh();       // 2. then try to update it from the internet
    }

    void showSaved() {
        data.clear();
        data.addAll(db.getNews());
        adapter.notifyDataSetChanged();
    }

    void refresh() {
        if (!NetUtils.isOnline(this)) {
            tvStatus.setText(R.string.news_offline);
            return;
        }
        tvStatus.setText(R.string.news_loading);

        ApiClient.get().getPosts().enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(Call<List<Post>> call, Response<List<Post>> response) {
                if (isDestroyed()) return;
                if (response.isSuccessful() && response.body() != null) {
                    db.saveNews(response.body());   // update the offline copy
                    showSaved();
                    tvStatus.setText(R.string.news_updated);
                } else {
                    tvStatus.setText(R.string.news_error);
                }
            }

            @Override
            public void onFailure(Call<List<Post>> call, Throwable t) {
                if (isDestroyed()) return;
                tvStatus.setText(R.string.news_error);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_news, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_refresh) {
            refresh();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
