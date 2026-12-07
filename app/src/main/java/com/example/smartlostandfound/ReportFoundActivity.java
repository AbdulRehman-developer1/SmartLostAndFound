
package com.example.smartlostandfound;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class ReportFoundActivity extends AppCompatActivity {

    EditText etFoundItemName, etFoundCategory;
    EditText etFoundDescription, etFoundLocation, etFoundDate;

    Button btnSubmitFound;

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

        btnSubmitFound.setOnClickListener(v -> {

            String itemName = etFoundItemName.getText().toString().trim();
            String category = etFoundCategory.getText().toString().trim();
            String description = etFoundDescription.getText().toString().trim();
            String location = etFoundLocation.getText().toString().trim();
            String date = etFoundDate.getText().toString().trim();

            if (itemName.isEmpty()) {
                etFoundItemName.setError("Enter item name");
                etFoundItemName.requestFocus();
            } else if (category.isEmpty()) {
                etFoundCategory.setError("Enter category");
                etFoundCategory.requestFocus();
            } else if (description.isEmpty()) {
                etFoundDescription.setError("Enter description");
                etFoundDescription.requestFocus();
            } else if (location.isEmpty()) {
                etFoundLocation.setError("Enter found location");
                etFoundLocation.requestFocus();
            } else if (date.isEmpty()) {
                etFoundDate.setError("Enter found date");
                etFoundDate.requestFocus();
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

                    reports.put(report);

                    preferences.edit()
                            .putString(reportKey, reports.toString())
                            .apply();

                    Toast.makeText(this,
                            "Found Item Report Saved Successfully!",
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
