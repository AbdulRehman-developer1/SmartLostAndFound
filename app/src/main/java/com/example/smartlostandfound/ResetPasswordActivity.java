
package com.example.smartlostandfound;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class ResetPasswordActivity extends AppCompatActivity {

    EditText etNewPassword, etConfirmNewPassword;
    Button btnSavePassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword =
                findViewById(R.id.etConfirmNewPassword);

        // Correct ID according to your XML
        btnSavePassword = findViewById(R.id.btnSavePassword);

        btnSavePassword.setOnClickListener(v -> {

            String newPassword =
                    etNewPassword.getText().toString();

            String confirmPassword =
                    etConfirmNewPassword.getText().toString();

            String email = getIntent().getStringExtra("userEmail");

            if (newPassword.isEmpty()) {

                etNewPassword.setError("Enter new password");
                etNewPassword.requestFocus();

            } else if (newPassword.length() < 6) {

                etNewPassword.setError(
                        "Password must be at least 6 characters");

            } else if (confirmPassword.isEmpty()) {

                etConfirmNewPassword.setError(
                        "Confirm your password");

            } else if (!newPassword.equals(confirmPassword)) {

                etConfirmNewPassword.setError(
                        "Passwords do not match");

            } else if (email == null || email.trim().isEmpty()) {

                Toast.makeText(this,
                        "Invalid account!",
                        Toast.LENGTH_SHORT).show();

            } else {

                SharedPreferences preferences =
                        getSharedPreferences("AllUsers", MODE_PRIVATE);

                String usersData =
                        preferences.getString("users", "[]");

                try {

                    JSONArray users = new JSONArray(usersData);

                    boolean accountFound = false;

                    for (int i = 0; i < users.length(); i++) {

                        JSONObject user = users.getJSONObject(i);

                        if (email.equalsIgnoreCase(
                                user.getString("email"))) {

                            user.put("password", newPassword);
                            accountFound = true;
                            break;
                        }
                    }

                    if (accountFound) {

                        preferences.edit()
                                .putString("users", users.toString())
                                .apply();

                        Toast.makeText(this,
                                "Password updated successfully!",
                                Toast.LENGTH_LONG).show();

                        finish();

                    } else {

                        Toast.makeText(this,
                                "Account not found!",
                                Toast.LENGTH_SHORT).show();
                    }

                } catch (Exception e) {

                    Toast.makeText(this,
                            "Unable to update password!",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
