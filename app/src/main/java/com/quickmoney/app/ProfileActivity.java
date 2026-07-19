package com.quickmoney.app;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail;
    private TextView tvName, tvEmail;
    private SessionManager session;
    private MaterialButton btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmailAddress);
        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        btnSave = findViewById(R.id.btnSaveProfile);

        loadProfileData();

        // Role Based Logic
        if (session.getRole().equals("ADMIN")) {
            // Admin can only view
            etName.setEnabled(false);
            etEmail.setEnabled(false);
            btnSave.setVisibility(View.GONE);
            Toast.makeText(this, "Admin View Mode: Profile is read-only", Toast.LENGTH_SHORT).show();
        } else {
            // Owner can edit
            btnSave.setOnClickListener(v -> {
                String newName = etName.getText().toString();
                String newEmail = etEmail.getText().toString();
                
                if (newName.isEmpty() || newEmail.isEmpty()) {
                    Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
                } else {
                    session.saveProfile(newName, newEmail);
                    loadProfileData(); // Refresh UI
                    Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void loadProfileData() {
        String name = session.getName();
        String email = session.getEmail();

        tvName.setText(name);
        tvEmail.setText(email);
        etName.setText(name);
        etEmail.setText(email);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}