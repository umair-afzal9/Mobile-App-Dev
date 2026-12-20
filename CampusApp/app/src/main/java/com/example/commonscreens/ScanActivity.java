package com.example.commonscreens;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import java.io.IOException;

// AI feature: Google ML Kit OCR reads text from a photo (runs on the device)
public class ScanActivity extends AppCompatActivity {

    ImageView imgPreview;
    TextView tvResult;
    TextRecognizer recognizer;
    DbHelper db;
    String extracted = "";

    // Pick a picture from the gallery
    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) readFromUri(uri);
            });

    // Take a photo with the camera app (returns a small preview picture)
    private final ActivityResultLauncher<Void> takePhoto =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) readFromBitmap(bitmap);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);
        db = new DbHelper(this);
        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        imgPreview = findViewById(R.id.imgPreview);
        tvResult = findViewById(R.id.tvResult);

        findViewById(R.id.btnPick).setOnClickListener(v -> pickImage.launch("image/*"));
        findViewById(R.id.btnCamera).setOnClickListener(v -> takePhoto.launch(null));

        findViewById(R.id.btnCopy).setOnClickListener(v -> {
            if (extracted.isEmpty()) {
                Toast.makeText(this, R.string.scan_no_text, Toast.LENGTH_SHORT).show();
                return;
            }
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("scan", extracted));
            Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnSaveCourse).setOnClickListener(v -> saveAsCourse());
    }

    private void readFromUri(Uri uri) {
        imgPreview.setImageURI(uri);
        try {
            recognize(InputImage.fromFilePath(this, uri));
        } catch (IOException e) {
            Toast.makeText(this, R.string.scan_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void readFromBitmap(Bitmap bitmap) {
        imgPreview.setImageBitmap(bitmap);
        recognize(InputImage.fromBitmap(bitmap, 0));
    }

    private void recognize(InputImage image) {
        tvResult.setText(R.string.scan_reading);
        extracted = "";
        recognizer.process(image)
                .addOnSuccessListener(result -> {
                    String text = result.getText().trim();
                    if (text.isEmpty()) {
                        tvResult.setText(R.string.scan_no_text);
                    } else {
                        extracted = text;
                        tvResult.setText(text);
                    }
                })
                .addOnFailureListener(e -> tvResult.setText(R.string.scan_failed));
    }

    // Uses the first line of the scanned text as a new course
    private void saveAsCourse() {
        if (extracted.isEmpty()) {
            Toast.makeText(this, R.string.scan_no_text, Toast.LENGTH_SHORT).show();
            return;
        }
        String title = extracted.split("\\n")[0].trim();
        if (title.length() > 60) title = title.substring(0, 60);
        db.add(title);
        String msg = getString(R.string.saved_course, title);
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        NotificationHelper.show(this, getString(R.string.alert_title), msg);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        recognizer.close();
        super.onDestroy();
    }
}
