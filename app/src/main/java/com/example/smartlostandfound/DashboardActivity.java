package com.example.smartlostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    TextView tvLostItem, tvFoundItem, tvSearchItems;
    TextView tvMyReports, tvProfile, tvBrowseItems;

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
        tvBrowseItems = findViewById(R.id.tvBrowseItems);

        // 1. Report Lost Item
        tvLostItem.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    ReportLostActivity.class
            ));
        });

        // 2. Report Found Item
        tvFoundItem.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    ReportFoundActivity.class
            ));
        });

        // 3. Search Items
        tvSearchItems.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    SearchItemsActivity.class
            ));
        });

        // 4. My Reports
        tvMyReports.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    MyReportsActivity.class
            ));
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

        // 6. Browse All Items
        tvBrowseItems.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    ItemsActivity.class
            ));
        });
    }
}
