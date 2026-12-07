
package com.example.smartlostandfound;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class SearchItemsActivity extends AppCompatActivity {

    EditText etSearchItem, etSearchCategory;
    Button btnSearch;
    TextView tvSearchResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_items);

        etSearchItem = findViewById(R.id.etSearchItem);
        etSearchCategory = findViewById(R.id.etSearchCategory);
        btnSearch = findViewById(R.id.btnSearch);
        tvSearchResult = findViewById(R.id.tvSearchResult);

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

        // Get all registered users
        SharedPreferences userPreferences =
                getSharedPreferences("AllUsers", MODE_PRIVATE);

        String usersData =
                userPreferences.getString("users", "[]");

        // Get all saved reports
        SharedPreferences reportPreferences =
                getSharedPreferences("ReportsData", MODE_PRIVATE);

        StringBuilder results = new StringBuilder();

        int matchCount = 0;

        try {

            JSONArray users = new JSONArray(usersData);

            // Loop through all registered accounts
            for (int i = 0; i < users.length(); i++) {

                JSONObject user = users.getJSONObject(i);

                String email = user.getString("email")
                        .trim().toLowerCase();

                // Read this account's lost reports
                String lostData = reportPreferences.getString(
                        "lostReports_" + email, "[]");

                matchCount += searchInReports(
                        lostData, "LOST",
                        item, category, results);

                // Read this account's found reports
                String foundData = reportPreferences.getString(
                        "foundReports_" + email, "[]");

                matchCount += searchInReports(
                        foundData, "FOUND",
                        item, category, results);
            }

            if (matchCount > 0) {

                tvSearchResult.setText(
                        "Matching Items: " + matchCount +
                                "\n\n" + results);

            } else {

                tvSearchResult.setText(
                        "No matching items found.\n\n" +
                                "Try another item name or category.");
            }

        } catch (Exception e) {

            tvSearchResult.setText(
                    "Unable to search items. Please try again.");
        }
    }

    private int searchInReports(
            String reportData,
            String reportType,
            String item,
            String category,
            StringBuilder results) {

        int count = 0;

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

                    count++;

                    results.append("Report Type: ")
                            .append(reportType)
                            .append("\n");

                    results.append("Item Name: ")
                            .append(report.optString("itemName"))
                            .append("\n");

                    results.append("Category: ")
                            .append(report.optString("category"))
                            .append("\n");

                    results.append("Description: ")
                            .append(report.optString("description"))
                            .append("\n");

                    results.append("Location: ")
                            .append(report.optString("location"))
                            .append("\n");

                    results.append("Date: ")
                            .append(report.optString("date"))
                            .append("\n");

                    results.append("Contact Email: ")
                            .append(report.optString("ownerEmail"))
                            .append("\n");

                    results.append(
                            "------------------------------\n\n");
                }
            }

        } catch (Exception e) {
            // Skip invalid report data
        }

        return count;
    }
}
