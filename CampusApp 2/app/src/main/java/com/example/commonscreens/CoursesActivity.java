package com.example.commonscreens;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Toast;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;

public class CoursesActivity extends AppCompatActivity {

    DrawerLayout drawer;
    ListView list;
    TabLayout tabs;
    DbHelper db;
    CourseAdapter adapter;
    List<Course> data = new ArrayList<>();
    boolean favOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_courses);
        db = new DbHelper(this);

        // Toolbar + Navigation Drawer
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawer = findViewById(R.id.drawer);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.open, R.string.close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView nav = findViewById(R.id.nav);
        nav.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                openScreen(DashboardActivity.class);
            } else if (id == R.id.nav_profile) {
                openScreen(ProfileActivity.class);
            } else if (id == R.id.nav_logout) {
                logout();
            }
            drawer.closeDrawers();
            return true;
        });

        // Tabs: All / Favorites
        tabs = findViewById(R.id.tabs);
        tabs.addTab(tabs.newTab().setText(R.string.tab_all));
        tabs.addTab(tabs.newTab().setText(R.string.tab_fav));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                favOnly = tab.getPosition() == 1;
                load();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        // ListView + custom adapter
        list = findViewById(R.id.list);
        adapter = new CourseAdapter(this, data, this::showPopup);
        list.setAdapter(adapter);
        registerForContextMenu(list);
        list.setOnItemClickListener((parent, view, pos, id) ->
                Toast.makeText(this, data.get(pos).title, Toast.LENGTH_SHORT).show());

        load();
    }

    // Reads from SQLite and refreshes the adapter
    void load() {
        data.clear();
        data.addAll(db.getCourses(favOnly));
        adapter.notifyDataSetChanged();
    }

    void openScreen(Class<?> target) {
        Intent i = new Intent(this, target);
        i.putExtra("name", UserStore.name);
        i.putExtra("email", UserStore.email);
        startActivity(i);
    }

    void logout() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }

    // ---------- Options menu (top bar) ----------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add) { showAddDialog(); return true; }
        if (id == R.id.action_refresh) { load(); return true; }
        if (id == R.id.action_logout) { logout(); return true; }
        return super.onOptionsItemSelected(item);
    }

    // ---------- Context menu (long-press on an item) ----------
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo info) {
        super.onCreateContextMenu(menu, v, info);
        getMenuInflater().inflate(R.menu.menu_context, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        Course c = data.get(info.position);
        if (item.getItemId() == R.id.ctx_delete) {
            db.delete(c.id);
            load();
            return true;
        }
        if (item.getItemId() == R.id.ctx_fav) {
            db.setFav(c.id, !c.fav);
            load();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // ---------- Popup menu (tap the dots on a row) ----------
    void showPopup(View anchor, Course c) {
        PopupMenu pm = new PopupMenu(this, anchor);
        pm.getMenuInflater().inflate(R.menu.menu_popup, pm.getMenu());
        pm.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.pop_fav) {
                db.setFav(c.id, !c.fav);
                load();
                return true;
            }
            if (item.getItemId() == R.id.pop_details) {
                Toast.makeText(this, c.title + " - " + c.teacher, Toast.LENGTH_LONG).show();
                return true;
            }
            return false;
        });
        pm.show();
    }

    void showAddDialog() {
        EditText et = new EditText(this);
        et.setHint(R.string.course_title_hint);
        new AlertDialog.Builder(this)
                .setTitle(R.string.add_course)
                .setView(et)
                .setPositiveButton(R.string.save, (d, w) -> {
                    String t = et.getText().toString().trim();
                    if (!t.isEmpty()) {
                        db.add(t);
                        load();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
