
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

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText etForgotEmail;
    Button btnResetPassword;
    TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etForgotEmail = findViewById(R.id.etForgotEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnResetPassword.setOnClickListener(v -> {

            String email = etForgotEmail.getText().toString()
                    .trim().toLowerCase();

            if (email.isEmpty()) {
                etForgotEmail.setError("Enter your email");
                etForgotEmail.requestFocus();
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS
                    .matcher(email).matches()) {

                etForgotEmail.setError("Enter a valid email");
                return;
            }

            SharedPreferences preferences =
                    getSharedPreferences("AllUsers", MODE_PRIVATE);

            String usersData =
                    preferences.getString("users", "[]");

            try {

                JSONArray users = new JSONArray(usersData);

                boolean emailExists = false;

                for (int i = 0; i < users.length(); i++) {

                    JSONObject user = users.getJSONObject(i);

                    if (email.equalsIgnoreCase(
                            user.getString("email"))) {

                        emailExists = true;
                        break;
                    }
                }

                if (emailExists) {

                    Intent intent = new Intent(
                            ForgotPasswordActivity.this,
                            ResetPasswordActivity.class
                    );

                    intent.putExtra("userEmail", email);

                    startActivity(intent);

                } else {

                    Toast.makeText(this,
                            "Email is not registered!",
                            Toast.LENGTH_SHORT).show();
                }

            } catch (Exception e) {

                Toast.makeText(this,
                        "Unable to verify email!",
                        Toast.LENGTH_SHORT).show();
            }
        });

        tvBackToLogin.setOnClickListener(v -> finish());
    }
}
