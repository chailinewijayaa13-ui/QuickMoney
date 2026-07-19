package com.quickmoney.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class KursActivity extends AppCompatActivity {

    private String userRole;
    private RecyclerView rvKurs;
    private KursAdapter adapter;
    private List<KursModel> kursList;
    private DatabaseHelper dbHelper;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kurs);

        dbHelper = new DatabaseHelper(this);
        session = new SessionManager(this);
        
        // Get Role from Session for higher reliability
        userRole = session.getRole();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvKurs = findViewById(R.id.rvKurs);
        loadData();

        // Search Logic
        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        MaterialButton btnViewFullList = findViewById(R.id.btnViewFullList);
        btnViewFullList.setOnClickListener(v -> {
            Toast.makeText(this, "Full list feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        MaterialButton btnUpdateRates = findViewById(R.id.btnUpdateRates);
        
        // ROLE-BASED ACCESS CONTROL
        if (userRole.equals("OWNER")) {
            btnUpdateRates.setVisibility(View.VISIBLE);
            btnUpdateRates.setText("Update Rates (Owner Only)");
            btnUpdateRates.setOnClickListener(v -> {
                startActivity(new Intent(this, UpdateKursActivity.class));
            });
        } else {
            // Admin cannot see or click this button
            btnUpdateRates.setVisibility(View.GONE);
        }
    }

    private void filter(String text) {
        List<KursModel> filteredList = new ArrayList<>();
        for (KursModel item : kursList) {
            if (item.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        adapter.filterList(filteredList);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); 
    }

    private void loadData() {
        kursList = dbHelper.getAllKurs();
        adapter = new KursAdapter(kursList);
        rvKurs.setAdapter(adapter);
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