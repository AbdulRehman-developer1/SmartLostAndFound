
package com.example.smartlostandfound;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ItemsActivity extends AppCompatActivity
        implements ReportAdapter.ReportAdapterListener {

    private static final int MENU_VIEW_DETAILS = 1;
    private static final int MENU_DELETE_REPORT = 2;

    TabLayout tabLayout;
    ListView listView;
    TextView tvEmpty;
    EditText etBrowseSearch;

    Toolbar toolbar;
    DrawerLayout drawerLayout;
    NavigationView navigationView;

    ArrayList<String> itemNames = new ArrayList<>();
    ArrayList<String> categories = new ArrayList<>();
    ArrayList<String> descriptions = new ArrayList<>();
    ArrayList<String> locations = new ArrayList<>();
    ArrayList<String> dates = new ArrayList<>();
    ArrayList<String> imagePaths = new ArrayList<>();
    ArrayList<String> reportOwners = new ArrayList<>();
    ArrayList<Integer> reportIndexes = new ArrayList<>();

    // Original data used for filtering
    ArrayList<String> allItemNames = new ArrayList<>();
    ArrayList<String> allCategories = new ArrayList<>();
    ArrayList<String> allDescriptions = new ArrayList<>();
    ArrayList<String> allLocations = new ArrayList<>();
    ArrayList<String> allDates = new ArrayList<>();
    ArrayList<String> allImagePaths = new ArrayList<>();
    ArrayList<String> allReportOwners = new ArrayList<>();
    ArrayList<Integer> allReportIndexes = new ArrayList<>();

    ReportAdapter adapter;

    String currentType = "LOST";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_items);

        toolbar = findViewById(R.id.toolbar);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        tabLayout = findViewById(R.id.tabLayout);
        listView = findViewById(R.id.listViewItems);
        tvEmpty = findViewById(R.id.tvEmpty);
        etBrowseSearch = findViewById(R.id.etBrowseSearch);

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Browse Items");
        }

        toolbar.setNavigationOnClickListener(v ->
                drawerLayout.openDrawer(navigationView));

        // Navigation Drawer
        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(this, DashboardActivity.class));

            } else if (id == R.id.nav_browse) {
                tabLayout.getTabAt(0).select();

            } else if (id == R.id.nav_report_lost) {
                startActivity(new Intent(this, ReportLostActivity.class));

            } else if (id == R.id.nav_report_found) {
                startActivity(new Intent(this, ReportFoundActivity.class));

            } else if (id == R.id.nav_my_reports) {
                startActivity(new Intent(this, MyReportsActivity.class));

            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));

            } else if (id == R.id.nav_logout) {
                logout();
            }

            drawerLayout.closeDrawers();
            return true;
        });

        adapter = new ReportAdapter(
                this,
                itemNames,
                categories,
                descriptions,
                locations,
                dates,
                imagePaths,
                reportOwners
        );

        listView.setAdapter(adapter);

        registerForContextMenu(listView);

        // Tabs
        tabLayout.addTab(tabLayout.newTab().setText("Lost Items"));
        tabLayout.addTab(tabLayout.newTab().setText("Found Items"));

        loadReports("LOST");

        // Live Search
        etBrowseSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                filterItems(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        tabLayout.addOnTabSelectedListener(
                new TabLayout.OnTabSelectedListener() {

                    @Override
                    public void onTabSelected(TabLayout.Tab tab) {

                        if (tab.getPosition() == 0) {
                            loadReports("LOST");
                        } else {
                            loadReports("FOUND");
                        }
                    }

                    @Override
                    public void onTabUnselected(TabLayout.Tab tab) {
                    }

                    @Override
                    public void onTabReselected(TabLayout.Tab tab) {
                    }
                });
    }

    private String getCurrentUserEmail() {

        SharedPreferences session =
                getSharedPreferences("UserData", MODE_PRIVATE);

        return session.getString("email", "")
                .trim().toLowerCase();
    }

    // Load reports
    private void loadReports(String type) {

        currentType = type;

        allItemNames.clear();
        allCategories.clear();
        allDescriptions.clear();
        allLocations.clear();
        allDates.clear();
        allImagePaths.clear();
        allReportOwners.clear();
        allReportIndexes.clear();

        itemNames.clear();
        categories.clear();
        descriptions.clear();
        locations.clear();
        dates.clear();
        imagePaths.clear();
        reportOwners.clear();
        reportIndexes.clear();

        SharedPreferences usersPrefs =
                getSharedPreferences("AllUsers", MODE_PRIVATE);

        SharedPreferences reportsPrefs =
                getSharedPreferences("ReportsData", MODE_PRIVATE);

        String usersJson = usersPrefs.getString("users", "[]");

        try {

            JSONArray usersArray = new JSONArray(usersJson);

            for (int i = 0; i < usersArray.length(); i++) {

                JSONObject user = usersArray.getJSONObject(i);

                String email = user.optString("email", "")
                        .trim().toLowerCase();

                if (email.isEmpty()) {
                    continue;
                }

                String key = type.equals("LOST")
                        ? "lostReports_" + email
                        : "foundReports_" + email;

                String reportsJson =
                        reportsPrefs.getString(key, "[]");

                JSONArray reportsArray = new JSONArray(reportsJson);

                for (int j = 0; j < reportsArray.length(); j++) {

                    JSONObject report =
                            reportsArray.getJSONObject(j);

                    allItemNames.add(
                            report.optString("itemName", ""));

                    allCategories.add(
                            report.optString("category", ""));

                    allDescriptions.add(
                            report.optString("description", ""));

                    allLocations.add(
                            report.optString("location", ""));

                    allDates.add(
                            report.optString("date", ""));

                    String imagePath =
                            report.optString("imagePath", "");

                    JSONArray photos =
                            report.optJSONArray("imagePaths");

                    if (photos != null && photos.length() > 0) {
                        imagePath = photos.optString(0, imagePath);
                    }

                    allImagePaths.add(imagePath);

                    allReportOwners.add(
                            report.optString("ownerEmail", email)
                                    .trim().toLowerCase());

                    allReportIndexes.add(j);
                }
            }

        } catch (JSONException e) {

            Toast.makeText(
                    this,
                    "Unable to load reports",
                    Toast.LENGTH_SHORT
            ).show();
        }

        filterItems(etBrowseSearch.getText().toString());
    }

    // Filter by item name or category
    private void filterItems(String query) {

        String search = query.trim().toLowerCase();

        itemNames.clear();
        categories.clear();
        descriptions.clear();
        locations.clear();
        dates.clear();
        imagePaths.clear();
        reportOwners.clear();
        reportIndexes.clear();

        for (int i = 0; i < allItemNames.size(); i++) {

            String name = allItemNames.get(i).toLowerCase();
            String category = allCategories.get(i).toLowerCase();

            boolean matches =
                    search.isEmpty()
                            || name.contains(search)
                            || category.contains(search);

            if (matches) {

                itemNames.add(allItemNames.get(i));
                categories.add(allCategories.get(i));
                descriptions.add(allDescriptions.get(i));
                locations.add(allLocations.get(i));
                dates.add(allDates.get(i));
                imagePaths.add(allImagePaths.get(i));
                reportOwners.add(allReportOwners.get(i));
                reportIndexes.add(allReportIndexes.get(i));
            }
        }

        adapter.notifyDataSetChanged();

        if (itemNames.isEmpty()) {

            tvEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);

            if (search.isEmpty()) {
                tvEmpty.setText(
                        "No " + currentType.toLowerCase()
                                + " items found.");
            } else {
                tvEmpty.setText("No matching items found.");
            }

        } else {

            tvEmpty.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onMoreClick(int position, View anchor) {

        if (position >= 0 && position < itemNames.size()) {

            Toast.makeText(
                    this,
                    "Selected: " + itemNames.get(position),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Context Menu
    @Override
    public void onCreateContextMenu(
            ContextMenu menu,
            View v,
            ContextMenu.ContextMenuInfo menuInfo) {

        super.onCreateContextMenu(menu, v, menuInfo);

        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) menuInfo;

        if (info == null || info.position < 0
                || info.position >= itemNames.size()) {
            return;
        }

        int position = info.position;

        menu.setHeaderTitle("Report Options");

        menu.add(Menu.NONE, MENU_VIEW_DETAILS, 0, "View Details");

        String currentEmail = getCurrentUserEmail();
        String ownerEmail = reportOwners.get(position);

        if (!currentEmail.isEmpty()
                && currentEmail.equalsIgnoreCase(ownerEmail)) {

            menu.add(Menu.NONE, MENU_DELETE_REPORT, 1, "Delete Report");
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {

        int menuId = item.getItemId();

        if (menuId == MENU_VIEW_DETAILS
                || menuId == MENU_DELETE_REPORT) {

            AdapterView.AdapterContextMenuInfo info =
                    (AdapterView.AdapterContextMenuInfo)
                            item.getMenuInfo();

            if (info == null || info.position < 0
                    || info.position >= itemNames.size()) {

                return super.onContextItemSelected(item);
            }

            int position = info.position;

            if (menuId == MENU_VIEW_DETAILS) {

                String details =
                        "Item Name: " + itemNames.get(position) +
                                "\n\nCategory: " + categories.get(position) +
                                "\n\nDescription: " + descriptions.get(position) +
                                "\n\nLocation: " + locations.get(position) +
                                "\n\nDate: " + dates.get(position) +
                                "\n\nOwner Email: " + reportOwners.get(position);

                new AlertDialog.Builder(this)
                        .setTitle("Item Details")
                        .setMessage(details)
                        .setPositiveButton("OK", null)
                        .show();

                return true;
            }

            if (menuId == MENU_DELETE_REPORT) {

                String currentEmail = getCurrentUserEmail();
                String ownerEmail = reportOwners.get(position);

                if (currentEmail.isEmpty()
                        || !currentEmail.equalsIgnoreCase(ownerEmail)) {

                    Toast.makeText(
                            this,
                            "You can only delete your own reports!",
                            Toast.LENGTH_SHORT
                    ).show();

                    return true;
                }

                confirmDelete(position);
                return true;
            }
        }

        return super.onContextItemSelected(item);
    }

    private void confirmDelete(int position) {

        if (position < 0 || position >= itemNames.size()) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Report")
                .setMessage(
                        "Are you sure you want to delete \""
                                + itemNames.get(position) + "\"?")
                .setPositiveButton("Delete", (dialog, which) ->
                        deleteReport(position))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteReport(int position) {

        if (position < 0
                || position >= reportOwners.size()
                || position >= reportIndexes.size()) {
            return;
        }

        String currentEmail = getCurrentUserEmail();
        String ownerEmail = reportOwners.get(position);

        if (currentEmail.isEmpty()
                || !currentEmail.equalsIgnoreCase(ownerEmail)) {

            Toast.makeText(
                    this,
                    "You can only delete your own reports!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int originalIndex = reportIndexes.get(position);

        String reportKey = currentType.equals("LOST")
                ? "lostReports_" + ownerEmail
                : "foundReports_" + ownerEmail;

        SharedPreferences reportsPrefs =
                getSharedPreferences("ReportsData", MODE_PRIVATE);

        String savedReports =
                reportsPrefs.getString(reportKey, "[]");

        try {

            JSONArray oldArray = new JSONArray(savedReports);

            if (originalIndex < 0
                    || originalIndex >= oldArray.length()) {

                Toast.makeText(
                        this,
                        "Report not found. Please refresh.",
                        Toast.LENGTH_SHORT
                ).show();

                loadReports(currentType);
                return;
            }

            JSONArray updatedArray = new JSONArray();

            for (int i = 0; i < oldArray.length(); i++) {

                if (i != originalIndex) {
                    updatedArray.put(oldArray.getJSONObject(i));
                }
            }

            reportsPrefs.edit()
                    .putString(reportKey, updatedArray.toString())
                    .apply();

            Toast.makeText(
                    this,
                    "Your report deleted successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            loadReports(currentType);

        } catch (JSONException e) {

            Toast.makeText(
                    this,
                    "Unable to delete report!",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Options Menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menu_browse) {

            tabLayout.getTabAt(0).select();
            return true;

        } else if (id == R.id.menu_my_reports) {

            startActivity(new Intent(this, MyReportsActivity.class));
            return true;

        } else if (id == R.id.menu_profile) {

            startActivity(new Intent(this, ProfileActivity.class));
            return true;

        } else if (id == R.id.menu_logout) {

            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logout() {

        SharedPreferences session =
                getSharedPreferences("UserData", MODE_PRIVATE);

        session.edit().clear().apply();

        Intent intent = new Intent(this, LoginActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}
