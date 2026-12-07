package com.example.smartlostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    TextView tvLostItem, tvFoundItem, tvSearchItems;
    TextView tvMyReports, tvProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize Dashboard Views
        tvLostItem = findViewById(R.id.tvLostItem);
        tvFoundItem = findViewById(R.id.tvFoundItem);
        tvSearchItems = findViewById(R.id.tvSearchItems);
        tvMyReports = findViewById(R.id.tvMyReports);
        tvProfile = findViewById(R.id.tvProfile);

        // 1. Report Lost Item
        tvLostItem.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    ReportLostActivity.class
            );

            startActivity(intent);
        });

        // 2. Report Found Item
        tvFoundItem.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    ReportFoundActivity.class
            );

            startActivity(intent);
        });

        // 3. Search Items
        tvSearchItems.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    SearchItemsActivity.class
            );

            startActivity(intent);
        });

        // 4. My Reports
        tvMyReports.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    MyReportsActivity.class
            );

            startActivity(intent);
        });

        // 5. Profile
        tvProfile.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    ProfileActivity.class
            );

            intent.putExtra(
                    "userEmail",
                    getIntent().getStringExtra("userEmail")
            );

            startActivity(intent);
        });
    }
}
