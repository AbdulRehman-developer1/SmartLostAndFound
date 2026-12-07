
package com.example.smartlostandfound;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class ReportLostActivity extends AppCompatActivity {

    EditText etItemName, etCategory, etDescription;
    EditText etLocation, etDate;
    Button btnSubmitLost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_lost);

        etItemName = findViewById(R.id.etItemName);
        etCategory = findViewById(R.id.etCategory);
        etDescription = findViewById(R.id.etDescription);
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);

        btnSubmitLost = findViewById(R.id.btnSubmitLost);

        btnSubmitLost.setOnClickListener(v -> {

            String itemName = etItemName.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String date = etDate.getText().toString().trim();

            if (itemName.isEmpty()) {
                etItemName.setError("Enter item name");
                etItemName.requestFocus();
            } else if (category.isEmpty()) {
                etCategory.setError("Enter category");
                etCategory.requestFocus();
            } else if (description.isEmpty()) {
                etDescription.setError("Enter description");
                etDescription.requestFocus();
            } else if (location.isEmpty()) {
                etLocation.setError("Enter lost location");
                etLocation.requestFocus();
            } else if (date.isEmpty()) {
                etDate.setError("Enter lost date");
                etDate.requestFocus();
            } else {

                SharedPreferences userData =
                        getSharedPreferences("UserData", MODE_PRIVATE);

                String email = userData.getString("email", "")
                        .trim().toLowerCase();

                if (email.isEmpty()) {
                    Toast.makeText(this,
                            "Please login first!",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                SharedPreferences preferences =
                        getSharedPreferences("ReportsData", MODE_PRIVATE);

                String reportKey = "lostReports_" + email;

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
                    report.put("type", "LOST");

                    reports.put(report);

                    preferences.edit()
                            .putString(reportKey, reports.toString())
                            .apply();

                    Toast.makeText(this,
                            "Lost Item Report Saved Successfully!",
                            Toast.LENGTH_LONG).show();

                    finish();

                } catch (Exception e) {

                    Toast.makeText(this,
                            "Unable to save report!",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
