
package com.example.smartlostandfound;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class RegisterActivity extends AppCompatActivity {

    EditText etName, etRegEmail, etRegPassword, etConfirmPassword;
    Button btnRegister;
    TextView tvLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> {

            String name = etName.getText().toString().trim();
            String email = etRegEmail.getText().toString()
                    .trim().toLowerCase();
            String password = etRegPassword.getText().toString();
            String confirmPassword =
                    etConfirmPassword.getText().toString();

            if (name.isEmpty()) {
                etName.setError("Enter your name");

            } else if (email.isEmpty()) {
                etRegEmail.setError("Enter your email");

            } else if (!android.util.Patterns.EMAIL_ADDRESS
                    .matcher(email).matches()) {
                etRegEmail.setError("Enter a valid email");

            } else if (password.isEmpty()) {
                etRegPassword.setError("Enter password");

            } else if (password.length() < 6) {
                etRegPassword.setError(
                        "Password must be at least 6 characters");

            } else if (confirmPassword.isEmpty()) {
                etConfirmPassword.setError("Confirm your password");

            } else if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Passwords do not match");

            } else {

                SharedPreferences preferences =
                        getSharedPreferences("AllUsers", MODE_PRIVATE);

                String usersData =
                        preferences.getString("users", "[]");

                try {

                    JSONArray users = new JSONArray(usersData);

                    boolean alreadyRegistered = false;

                    for (int i = 0; i < users.length(); i++) {

                        JSONObject user = users.getJSONObject(i);

                        if (email.equalsIgnoreCase(
                                user.getString("email"))) {

                            alreadyRegistered = true;
                            break;
                        }
                    }

                    if (alreadyRegistered) {

                        etRegEmail.setError(
                                "This email is already registered");

                    } else {

                        JSONObject newUser = new JSONObject();

                        newUser.put("name", name);
                        newUser.put("email", email);
                        newUser.put("password", password);

                        users.put(newUser);

                        preferences.edit()
                                .putString("users", users.toString())
                                .apply();

                        Toast.makeText(this,
                                "Registration successful!",
                                Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(
                                RegisterActivity.this,
                                LoginActivity.class
                        );

                        startActivity(intent);
                        finish();
                    }

                } catch (Exception e) {

                    Toast.makeText(this,
                            "Registration failed!",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        tvLogin.setOnClickListener(v -> finish());
    }
}
