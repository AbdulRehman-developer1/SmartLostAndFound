
package com.example.smartlostandfound;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

public class MyReportsActivity extends AppCompatActivity {

    TextView tvLostReports, tvFoundReports;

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

            StringBuilder lostBuilder = new StringBuilder();
            StringBuilder foundBuilder = new StringBuilder();

            lostBuilder.append("Total Lost Reports: ")
                    .append(lostArray.length()).append("\n\n");

            for (int i = 0; i < lostArray.length(); i++) {

                lostBuilder.append("Report ")
                        .append(i + 1).append("\n")
                        .append(lostArray.getString(i))
                        .append("\n\n----------------------\n\n");
            }

            if (lostArray.length() == 0) {
                lostBuilder.append("No lost item reports yet.");
            }

            foundBuilder.append("Total Found Reports: ")
                    .append(foundArray.length()).append("\n\n");

            for (int i = 0; i < foundArray.length(); i++) {

                foundBuilder.append("Report ")
                        .append(i + 1).append("\n")
                        .append(foundArray.getString(i))
                        .append("\n\n----------------------\n\n");
            }

            if (foundArray.length() == 0) {
                foundBuilder.append("No found item reports yet.");
            }

            tvLostReports.setText(lostBuilder.toString());
            tvFoundReports.setText(foundBuilder.toString());

        } catch (Exception e) {

            tvLostReports.setText("Unable to load lost reports.");
            tvFoundReports.setText("Unable to load found reports.");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReports();
    }
}
