package com.quickmoney.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString();
            String pass = etPassword.getText().toString();

            SessionManager session = new SessionManager(LoginActivity.this);
            if (user.equals("admin") && pass.equals("admin123")) {
                session.logout(); // Clear any old branch
                session.setRole("ADMIN");
                Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                intent.putExtra("ROLE", "ADMIN");
                startActivity(intent);
                finish();
            } else if (user.equals("owner") && pass.equals("owner123")) {
                session.logout(); // Clear any old branch
                session.setRole("OWNER");
                Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                intent.putExtra("ROLE", "OWNER");
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Invalid credentials!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}