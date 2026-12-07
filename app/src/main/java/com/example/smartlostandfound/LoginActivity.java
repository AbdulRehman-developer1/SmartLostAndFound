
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

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnSignIn;
    TextView tvForgotPassword, tvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnSignIn = findViewById(R.id.btnSignIn);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister = findViewById(R.id.tvRegister);

        btnSignIn.setOnClickListener(v -> {

            String email = etEmail.getText().toString()
                    .trim().toLowerCase();

            String password = etPassword.getText().toString();

            if (email.isEmpty()) {
                etEmail.setError("Enter your email");
                etEmail.requestFocus();

            } else if (!android.util.Patterns.EMAIL_ADDRESS
                    .matcher(email).matches()) {

                etEmail.setError("Enter a valid email");

            } else if (password.isEmpty()) {

                etPassword.setError("Enter your password");
                etPassword.requestFocus();

            } else {

                SharedPreferences preferences =
                        getSharedPreferences("AllUsers", MODE_PRIVATE);

                String usersData =
                        preferences.getString("users", "[]");

                try {

                    JSONArray users = new JSONArray(usersData);

                    boolean loginSuccess = false;
                    String userName = "";

                    for (int i = 0; i < users.length(); i++) {

                        JSONObject user = users.getJSONObject(i);

                        String savedEmail =
                                user.getString("email");

                        String savedPassword =
                                user.getString("password");

                        if (email.equalsIgnoreCase(savedEmail)
                                && password.equals(savedPassword)) {

                            loginSuccess = true;
                            userName = user.getString("name");
                            break;
                        }
                    }

                    if (loginSuccess) {

                        // Save current logged-in user's information
                        SharedPreferences currentUser =
                                getSharedPreferences(
                                        "UserData",
                                        MODE_PRIVATE
                                );

                        currentUser.edit()
                                .putString("name", userName)
                                .putString("email", email)
                                .apply();

                        Toast.makeText(this,
                                "Login Successful!",
                                Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(
                                LoginActivity.this,
                                DashboardActivity.class
                        );

                        intent.putExtra("userEmail", email);

                        startActivity(intent);
                        finish();

                    } else {

                        Toast.makeText(this,
                                "Invalid email or password!",
                                Toast.LENGTH_SHORT).show();
                    }

                } catch (Exception e) {

                    Toast.makeText(this,
                            "Unable to login. Please try again.",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        tvForgotPassword.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    ForgotPasswordActivity.class
            );

            startActivity(intent);
        });

        tvRegister.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );

            startActivity(intent);
        });
    }
}
