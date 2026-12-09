
package com.example.smartlostandfound;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;

public class SearchItemsActivity extends AppCompatActivity {

    EditText etSearchItem, etSearchCategory;
    Button btnSearch;
    LinearLayout llSearchResults;

    int matchCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_items);

        etSearchItem = findViewById(R.id.etSearchItem);
        etSearchCategory = findViewById(R.id.etSearchCategory);
        btnSearch = findViewById(R.id.btnSearch);
        llSearchResults = findViewById(R.id.llSearchResults);

        btnSearch.setOnClickListener(v -> searchItems());
    }

    private void searchItems() {

        String item = etSearchItem.getText().toString()
                .trim().toLowerCase();

        String category = etSearchCategory.getText().toString()
                .trim().toLowerCase();

        if (item.isEmpty() && category.isEmpty()) {
            etSearchItem.setError("Enter item name or category");
            return;
        }

        llSearchResults.removeAllViews();
        matchCount = 0;

        SharedPreferences userPreferences =
                getSharedPreferences("AllUsers", MODE_PRIVATE);

        String usersData =
                userPreferences.getString("users", "[]");

        SharedPreferences reportPreferences =
                getSharedPreferences("ReportsData", MODE_PRIVATE);

        try {

            JSONArray users = new JSONArray(usersData);

            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.getJSONObject(i);

                String email = user.optString("email", "")
                        .trim().toLowerCase();

                if (email.isEmpty()) {
                    continue;
                }

                String lostData = reportPreferences.getString(
                        "lostReports_" + email, "[]");

                searchInReports(lostData, "LOST", item, category);

                String foundData = reportPreferences.getString(
                        "foundReports_" + email, "[]");

                searchInReports(foundData, "FOUND", item, category);
            }

            if (matchCount == 0) {
                showMessage(
                        "No matching items found.\n\n" +
                                "Try another item name or category.");
            }

        } catch (Exception e) {

            showMessage("Unable to search items. Please try again.");
        }
    }

    private void searchInReports(
            String reportData,
            String reportType,
            String item,
            String category) {

        try {

            JSONArray reports = new JSONArray(reportData);

            for (int i = 0; i < reports.length(); i++) {

                JSONObject report = reports.getJSONObject(i);

                String savedName = report.optString(
                        "itemName", "").toLowerCase();

                String savedCategory = report.optString(
                        "category", "").toLowerCase();

                boolean itemMatch =
                        item.isEmpty() || savedName.contains(item);

                boolean categoryMatch =
                        category.isEmpty() ||
                                savedCategory.contains(category);

                if (itemMatch && categoryMatch) {

                    matchCount++;

                    String imagePath = report.optString(
                            "imagePath", "");

                    JSONArray photos =
                            report.optJSONArray("imagePaths");

                    if (photos != null && photos.length() > 0) {
                        imagePath = photos.optString(0, imagePath);
                    }

                    addResultCard(report, reportType, imagePath);
                }
            }

        } catch (Exception e) {
            // Skip invalid report data
        }
    }

    private void addResultCard(
            JSONObject report,
            String reportType,
            String imagePath) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(15), dp(15), dp(15));

        card.setBackgroundColor(
                ContextCompat.getColor(this, R.color.colorSurface));

        card.setElevation(dp(3));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        cardParams.bottomMargin = dp(16);

        llSearchResults.addView(card, cardParams);

        // Item photo
        if (imagePath != null && !imagePath.trim().isEmpty()) {

            File imageFile = new File(imagePath);

            if (imageFile.exists()) {

                ImageView imageView = new ImageView(this);

                LinearLayout.LayoutParams imageParams =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                dp(190));

                imageParams.bottomMargin = dp(12);

                imageView.setLayoutParams(imageParams);
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

                BitmapFactory.Options options =
                        new BitmapFactory.Options();

                options.inSampleSize = 2;

                Bitmap bitmap = BitmapFactory.decodeFile(
                        imagePath, options);

                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    card.addView(imageView);
                }
            }
        }

        addText(card, reportType + " ITEM", true);

        addText(card,
                "Item Name: " + report.optString("itemName", ""),
                true);

        addText(card,
                "Category: " + report.optString("category", ""),
                false);

        addText(card,
                "Description: " +
                        report.optString("description", ""),
                false);

        addText(card,
                "Location: " + report.optString("location", ""),
                false);

        addText(card,
                "Date: " + report.optString("date", ""),
                false);

        addText(card,
                "Contact Email: " +
                        report.optString("ownerEmail", ""),
                false);
    }

    private void addText(
            LinearLayout parent,
            String value,
            boolean bold) {

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(14);
        textView.setTextColor(
                ContextCompat.getColor(this, R.color.colorText));

        textView.setPadding(0, dp(5), 0, dp(5));

        if (bold) {
            textView.setTypeface(null, android.graphics.Typeface.BOLD);
        }

        parent.addView(textView);
    }

    private void showMessage(String message) {

        TextView textView = new TextView(this);

        textView.setText(message);
        textView.setTextSize(14);
        textView.setTextColor(
                ContextCompat.getColor(
                        this, R.color.colorTextSecondary));

        textView.setPadding(dp(18), dp(18), dp(18), dp(18));

        textView.setBackgroundColor(
                ContextCompat.getColor(this, R.color.colorSurface));

        llSearchResults.addView(textView);
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }
}
