package com.example.smartlostandfound;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class MyReportsActivity extends AppCompatActivity {

    private TextView tvLostReports, tvFoundReports;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reports);

        tvLostReports = findViewById(R.id.tvLostReports);
        tvFoundReports = findViewById(R.id.tvFoundReports);

        loadReports();
    }

    private void loadReports() {

        SharedPreferences userData =
                getSharedPreferences("UserData", MODE_PRIVATE);

        String email = userData.getString("email", "")
                .trim().toLowerCase();

        if (email.isEmpty()) {
            tvLostReports.setText("Please login first.");
            tvFoundReports.setText("Please login first.");
            return;
        }

        SharedPreferences preferences =
                getSharedPreferences("ReportsData", MODE_PRIVATE);

        String lostData = preferences.getString(
                "lostReports_" + email, "[]");

        String foundData = preferences.getString(
                "foundReports_" + email, "[]");

        try {
            JSONArray lostArray = new JSONArray(lostData);
            JSONArray foundArray = new JSONArray(foundData);

            tvLostReports.setText(
                    formatReports(lostArray, "Lost"));

            tvFoundReports.setText(
                    formatReports(foundArray, "Found"));

        } catch (Exception e) {

            tvLostReports.setText(
                    "Unable to load lost reports.");

            tvFoundReports.setText(
                    "Unable to load found reports.");

            e.printStackTrace();
        }
    }

    private String formatReports(JSONArray array, String type) {

        StringBuilder builder = new StringBuilder();

        builder.append("Total ")
                .append(type)
                .append(" Reports: ")
                .append(array.length())
                .append("\n\n");

        if (array.length() == 0) {
            builder.append("No ")
                    .append(type.toLowerCase())
                    .append(" item reports yet.");

            return builder.toString();
        }

        for (int i = 0; i < array.length(); i++) {

            try {
                Object item = array.get(i);

                JSONObject report;

                if (item instanceof JSONObject) {
                    report = (JSONObject) item;

                } else {
                    report = new JSONObject(item.toString());
                }

                builder.append(formatReport(report, i + 1));

            } catch (Exception e) {

                builder.append("Report ")
                        .append(i + 1)
                        .append(": Unable to read this report.\n\n");
            }
        }

        return builder.toString();
    }

    private String formatReport(JSONObject report, int number) {

        StringBuilder builder = new StringBuilder();

        builder.append("REPORT ")
                .append(number)
                .append("\n")
                .append("------------------------------\n");

        appendField(builder, "Item Name",
                getDisplayValue(report, "itemName"));

        appendField(builder, "Category",
                getDisplayValue(report, "category"));

        appendField(builder, "Description",
                getDisplayValue(report, "description"));

        appendField(builder, "Location",
                getDisplayValue(report, "location"));

        appendField(builder, "Date",
                getDisplayValue(report, "date"));

        JSONArray imagePaths = report.optJSONArray("imagePaths");

        if (imagePaths != null && imagePaths.length() > 0) {

            appendField(builder, "Photos",
                    imagePaths.length() + " photo(s) attached");

        } else if (!report.optString("imagePath", "").isEmpty()) {

            appendField(builder, "Photos", "1 photo attached");
        }

        builder.append("\n");

        return builder.toString();
    }

    private String getDisplayValue(JSONObject report, String key) {

        String value = report.optString(key, "");

        if (value == null || value.trim().isEmpty()) {
            return "";
        }

        value = value.trim();

        // Handle nested JSON stored inside a field.
        if (value.startsWith("{") && value.endsWith("}")) {

            try {
                JSONObject nestedObject = new JSONObject(value);

                String extractedValue =
                        nestedObject.optString(key, "");

                if (!extractedValue.isEmpty()) {
                    return extractedValue;
                }

                // Try common report fields if the JSON is nested.
                String[] possibleKeys = {
                        "itemName",
                        "category",
                        "description",
                        "location",
                        "date"
                };

                StringBuilder result = new StringBuilder();

                for (String nestedKey : possibleKeys) {

                    String nestedValue =
                            nestedObject.optString(nestedKey, "");

                    if (!nestedValue.isEmpty()) {

                        if (result.length() > 0) {
                            result.append(", ");
                        }

                        result.append(nestedValue);
                    }
                }

                if (result.length() > 0) {
                    return result.toString();
                }

            } catch (Exception ignored) {
                // Keep original value if it is not valid JSON.
            }
        }

        return value;
    }

    private void appendField(
            StringBuilder builder,
            String label,
            String value) {

        if (value != null && !value.trim().isEmpty()) {

            builder.append(label)
                    .append(": ")
                    .append(value.trim())
                    .append("\n\n");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (tvLostReports != null && tvFoundReports != null) {
            loadReports();
        }
    }
}
