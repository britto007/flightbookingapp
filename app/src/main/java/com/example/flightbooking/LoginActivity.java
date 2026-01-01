package com.example.flightbooking;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_selection);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        com.google.android.material.button.MaterialButton userLoginButton = findViewById(R.id.btn_user_login);
        if (userLoginButton != null) {
            userLoginButton.setOnClickListener(v -> {

                TextInputEditText usernameField = findViewById(R.id.et_user_username);
                TextInputEditText passwordField = findViewById(R.id.et_user_password);
                
                String username = usernameField != null && usernameField.getText() != null 
                    ? usernameField.getText().toString().trim() : "";
                String password = passwordField != null && passwordField.getText() != null 
                    ? passwordField.getText().toString().trim() : "";
                
                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
                } else {

                    Intent intent = new Intent(LoginActivity.this, UserHomeActivity.class);
                    intent.putExtra("username", username);
                    startActivity(intent);
                    finish();
                }
            });
        } else {
            Toast.makeText(this, "Button not found!", Toast.LENGTH_LONG).show();
        }


        com.google.android.material.button.MaterialButton adminLoginButton = findViewById(R.id.btn_admin_login);
        if (adminLoginButton != null) {
            adminLoginButton.setOnClickListener(v -> {

                TextInputEditText usernameField = findViewById(R.id.et_admin_username);
                TextInputEditText passwordField = findViewById(R.id.et_admin_password);
                
                String username = usernameField != null && usernameField.getText() != null 
                    ? usernameField.getText().toString().trim() : "";
                String password = passwordField != null && passwordField.getText() != null 
                    ? passwordField.getText().toString().trim() : "";
                
                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
                } else {

                    Intent intent = new Intent(LoginActivity.this, AdminHomeActivity.class);
                    intent.putExtra("username", username);
                    startActivity(intent);
                    finish();
                }
            });
        }

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }
}

