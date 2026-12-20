package com.example.commonscreens;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

// Map screen using OpenStreetMap (osmdroid). No API key needed.
public class MapActivity extends AppCompatActivity {

    // Change these two numbers to your own campus location
    private static final double CAMPUS_LAT = 34.0151;
    private static final double CAMPUS_LON = 71.5249;

    MapView map;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // osmdroid setup must happen before the layout is created
        Configuration.getInstance().load(getApplicationContext(),
                getSharedPreferences("osmdroid", MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_map);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        map = findViewById(R.id.map);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);

        GeoPoint campus = new GeoPoint(CAMPUS_LAT, CAMPUS_LON);
        map.getController().setZoom(15.0);
        map.getController().setCenter(campus);

        Marker marker = new Marker(map);
        marker.setPosition(campus);
        marker.setTitle(getString(R.string.campus_marker));
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        map.getOverlays().add(marker);
        marker.showInfoWindow();

        // Open the same place in Google Maps (or any maps app) with an Intent
        findViewById(R.id.btnOpenMaps).setOnClickListener(v -> {
            Uri uri = Uri.parse("geo:" + CAMPUS_LAT + "," + CAMPUS_LON
                    + "?q=" + CAMPUS_LAT + "," + CAMPUS_LON
                    + "(" + Uri.encode(getString(R.string.campus_marker)) + ")");
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, R.string.no_map_app, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        map.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        map.onPause();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
