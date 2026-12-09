
package com.example.smartlostandfound;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

public class ReportFoundActivity extends AppCompatActivity {

    private static final int MAX_PHOTOS = 5;

    EditText etFoundItemName, etFoundCategory;
    EditText etFoundDescription, etFoundLocation, etFoundDate;

    Button btnSubmitFound, btnChooseGallery, btnTakePhoto;

    LinearLayout llPhotoPreviews;

    ArrayList<String> selectedImagePaths = new ArrayList<>();

    File cameraImageFile;

    ActivityResultLauncher<String> galleryLauncher;
    ActivityResultLauncher<Uri> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_found);

        etFoundItemName = findViewById(R.id.etFoundItemName);
        etFoundCategory = findViewById(R.id.etFoundCategory);
        etFoundDescription = findViewById(R.id.etFoundDescription);
        etFoundLocation = findViewById(R.id.etFoundLocation);
        etFoundDate = findViewById(R.id.etFoundDate);

        btnSubmitFound = findViewById(R.id.btnSubmitFound);
        btnChooseGallery = findViewById(R.id.btnChooseGallery);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);

        llPhotoPreviews = findViewById(R.id.llPhotoPreviews);

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetMultipleContents(),
                uris -> {

                    if (uris == null || uris.isEmpty()) return;

                    int remaining = MAX_PHOTOS - selectedImagePaths.size();

                    if (remaining <= 0) {
                        showMessage("Maximum 5 photos allowed!");
                        return;
                    }

                    int added = 0;

                    for (Uri uri : uris) {

                        if (added >= remaining) break;

                        if (copyGalleryImage(uri)) {
                            added++;
                        }
                    }

                    updatePhotoPreviews();

                    showMessage(added + " photo(s) added!");

                    if (uris.size() > remaining) {
                        showMessage("Only 5 photos are allowed.");
                    }
                }
        );

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {

                    if (success && cameraImageFile != null
                            && cameraImageFile.exists()
                            && cameraImageFile.length() > 0) {

                        selectedImagePaths.add(
                                cameraImageFile.getAbsolutePath()
                        );

                        updatePhotoPreviews();

                        showMessage("Photo captured successfully!");

                    } else {

                        if (cameraImageFile != null) {
                            cameraImageFile.delete();
                        }

                        showMessage("Camera capture cancelled!");
                    }

                    cameraImageFile = null;
                }
        );

        btnChooseGallery.setOnClickListener(v -> {

            if (selectedImagePaths.size() >= MAX_PHOTOS) {
                showMessage("Maximum 5 photos allowed!");
                return;
            }

            galleryLauncher.launch("image/*");
        });

        btnTakePhoto.setOnClickListener(v -> openCamera());

        btnSubmitFound.setOnClickListener(v -> saveFoundReport());
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private File getImageDirectory() throws Exception {

        File directory = new File(getFilesDir(), "item_images");

        if (!directory.exists() && !directory.mkdirs()) {
            throw new Exception("Cannot create image folder");
        }

        return directory;
    }

    private void openCamera() {

        if (selectedImagePaths.size() >= MAX_PHOTOS) {
            showMessage("Maximum 5 photos allowed!");
            return;
        }

        try {

            cameraImageFile = new File(
                    getImageDirectory(),
                    "found_" + System.nanoTime() + ".jpg"
            );

            Uri cameraUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    cameraImageFile
            );

            cameraLauncher.launch(cameraUri);

        } catch (Exception e) {

            showMessage("Unable to open camera!");
        }
    }

    private boolean copyGalleryImage(Uri uri) {

        File imageFile = null;

        try {

            imageFile = new File(
                    getImageDirectory(),
                    "found_" + System.nanoTime() + ".jpg"
            );

            try (
                    InputStream inputStream =
                            getContentResolver().openInputStream(uri);

                    OutputStream outputStream =
                            new FileOutputStream(imageFile)
            ) {

                if (inputStream == null) {
                    throw new Exception("Unable to read image");
                }

                byte[] buffer = new byte[8192];
                int length;

                while ((length = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, length);
                }
            }

            selectedImagePaths.add(imageFile.getAbsolutePath());

            return true;

        } catch (Exception e) {

            if (imageFile != null) {
                imageFile.delete();
            }

            return false;
        }
    }

    private void updatePhotoPreviews() {

        llPhotoPreviews.removeAllViews();

        for (int i = 0; i < selectedImagePaths.size(); i++) {

            final String path = selectedImagePaths.get(i);

            Bitmap bitmap = BitmapFactory.decodeFile(path);

            if (bitmap == null) continue;

            FrameLayout frameLayout = new FrameLayout(this);

            LinearLayout.LayoutParams frameParams =
                    new LinearLayout.LayoutParams(
                            dpToPx(105),
                            dpToPx(105)
                    );

            frameParams.setMargins(
                    dpToPx(5), dpToPx(5),
                    dpToPx(8), dpToPx(5)
            );

            frameLayout.setLayoutParams(frameParams);

            ImageView imageView = new ImageView(this);

            FrameLayout.LayoutParams imageParams =
                    new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                    );

            imageView.setLayoutParams(imageParams);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.setImageBitmap(bitmap);

            frameLayout.addView(imageView);

            TextView removeButton = new TextView(this);

            FrameLayout.LayoutParams removeParams =
                    new FrameLayout.LayoutParams(
                            dpToPx(30),
                            dpToPx(30),
                            Gravity.TOP | Gravity.END
                    );

            removeButton.setLayoutParams(removeParams);
            removeButton.setText("×");
            removeButton.setTextSize(23);
            removeButton.setTextColor(Color.WHITE);
            removeButton.setTypeface(null, Typeface.BOLD);
            removeButton.setGravity(Gravity.CENTER);

            android.graphics.drawable.GradientDrawable circle =
                    new android.graphics.drawable.GradientDrawable();

            circle.setShape(
                    android.graphics.drawable.GradientDrawable.OVAL
            );

            circle.setColor(Color.RED);

            removeButton.setBackground(circle);
            removeButton.setContentDescription("Remove photo");

            removeButton.setOnClickListener(v -> {

                selectedImagePaths.remove(path);

                File removedFile = new File(path);

                if (removedFile.exists()) {
                    removedFile.delete();
                }

                updatePhotoPreviews();

                showMessage("Photo removed. You can add another.");
            });

            frameLayout.addView(removeButton);

            llPhotoPreviews.addView(frameLayout);
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources()
                .getDisplayMetrics().density);
    }

    private void saveFoundReport() {

        String itemName = etFoundItemName.getText().toString().trim();
        String category = etFoundCategory.getText().toString().trim();
        String description = etFoundDescription.getText().toString().trim();
        String location = etFoundLocation.getText().toString().trim();
        String date = etFoundDate.getText().toString().trim();

        if (itemName.isEmpty()) {
            etFoundItemName.setError("Enter item name");
            etFoundItemName.requestFocus();
            return;
        }

        if (category.isEmpty()) {
            etFoundCategory.setError("Enter category");
            etFoundCategory.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            etFoundDescription.setError("Enter description");
            etFoundDescription.requestFocus();
            return;
        }

        if (location.isEmpty()) {
            etFoundLocation.setError("Enter found location");
            etFoundLocation.requestFocus();
            return;
        }

        if (date.isEmpty()) {
            etFoundDate.setError("Enter found date");
            etFoundDate.requestFocus();
            return;
        }

        SharedPreferences userData =
                getSharedPreferences("UserData", MODE_PRIVATE);

        String email = userData.getString("email", "")
                .trim().toLowerCase();

        if (email.isEmpty()) {
            showMessage("Please login first!");
            return;
        }

        SharedPreferences preferences =
                getSharedPreferences("ReportsData", MODE_PRIVATE);

        String reportKey = "foundReports_" + email;

        String savedReports =
                preferences.getString(reportKey, "[]");

        try {

            JSONArray reports = new JSONArray(savedReports);

            JSONObject report = new JSONObject();

            report.put("itemName", itemName);
            report.put("category", category);
            report.put("description", description);
            report.put("location", location);
            report.put("date", date);
            report.put("ownerEmail", email);
            report.put("type", "FOUND");

            JSONArray imagePaths = new JSONArray();

            for (String path : selectedImagePaths) {
                imagePaths.put(path);
            }

            report.put("imagePaths", imagePaths);

            // Backward compatibility with existing screens
            report.put(
                    "imagePath",
                    selectedImagePaths.isEmpty()
                            ? ""
                            : selectedImagePaths.get(0)
            );

            reports.put(report);

            preferences.edit()
                    .putString(reportKey, reports.toString())
                    .apply();

            showMessage("Found Item Report Saved Successfully!");

            finish();

        } catch (Exception e) {

            showMessage("Unable to save report!");
        }
    }
}
