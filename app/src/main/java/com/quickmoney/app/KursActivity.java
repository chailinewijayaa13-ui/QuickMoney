package com.quickmoney.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class KursActivity extends AppCompatActivity {

    private String userRole;
    private RecyclerView rvKurs;
    private KursAdapter adapter;
    private List<KursModel> kursList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kurs);

        userRole = getIntent().getStringExtra("ROLE");
        if (userRole == null) userRole = "ADMIN";

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        rvKurs = findViewById(R.id.rvKurs);
        loadData();

        MaterialButton btnViewFullList = findViewById(R.id.btnViewFullList);
        btnViewFullList.setOnClickListener(v -> {
            Toast.makeText(this, "Full list feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        MaterialButton btnUpdateRates = findViewById(R.id.btnUpdateRates);
        
        if (userRole.equals("OWNER")) {
            btnUpdateRates.setVisibility(View.VISIBLE);
            btnUpdateRates.setOnClickListener(v -> {
                startActivity(new Intent(this, UpdateKursActivity.class));
            });
        } else {
            btnUpdateRates.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // Refresh list when coming back from UpdateKursActivity
    }

    private void loadData() {
        kursList = KursDataManager.getKursList(this);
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