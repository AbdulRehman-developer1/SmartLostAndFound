package com.example.smartlostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    LinearLayout tvLostItem, tvFoundItem, tvSearchItems;
    LinearLayout tvMyReports, tvProfile, tvBrowseItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvLostItem = findViewById(R.id.tvLostItem);
        tvFoundItem = findViewById(R.id.tvFoundItem);
        tvSearchItems = findViewById(R.id.tvSearchItems);
        tvMyReports = findViewById(R.id.tvMyReports);
        tvProfile = findViewById(R.id.tvProfile);
        tvBrowseItems = findViewById(R.id.tvBrowseItems);

        tvLostItem.setOnClickListener(v ->
                startActivity(new Intent(this, ReportLostActivity.class)));

        tvFoundItem.setOnClickListener(v ->
                startActivity(new Intent(this, ReportFoundActivity.class)));

        tvSearchItems.setOnClickListener(v ->
                startActivity(new Intent(this, SearchItemsActivity.class)));

        tvMyReports.setOnClickListener(v ->
                startActivity(new Intent(this, MyReportsActivity.class)));

        tvProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("userEmail",
                    getIntent().getStringExtra("userEmail"));
            startActivity(intent);
        });

        tvBrowseItems.setOnClickListener(v ->
                startActivity(new Intent(this, ItemsActivity.class)));
    }
}
