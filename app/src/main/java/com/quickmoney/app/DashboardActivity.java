package com.quickmoney.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private String userRole;
    private LinearLayout dataContainer;
    private TextView tvSelectPrompt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        userRole = getIntent().getStringExtra("ROLE");
        if (userRole == null) userRole = "ADMIN";

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // UI Components
        View headerView = navigationView.getHeaderView(0);
        TextView tvNavName = headerView.findViewById(R.id.tvNavName);
        TextView tvNavRole = headerView.findViewById(R.id.tvNavRole);
        TextView tvWelcome = findViewById(R.id.tvWelcome);
        dataContainer = findViewById(R.id.dataContainer);
        tvSelectPrompt = findViewById(R.id.tvSelectPrompt);

        if (userRole.equals("ADMIN")) {
            tvNavName.setText("QuickMoney Admin");
            tvNavRole.setText("Administrator");
            tvWelcome.setText("Hi, Admin 👋");
        } else {
            tvNavName.setText("QuickMoney Owner");
            tvNavRole.setText("Business Owner");
            tvWelcome.setText("Hi, Owner 👋");
        }

        // Branch Spinner Setup
        Spinner spinnerBranch = findViewById(R.id.spinnerBranch);
        String[] branches = {"-- Select Branch --", "Kisaran", "Medan", "Lubuk Pakam", "Pekan Baru"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, branches);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBranch.setAdapter(adapter);

        spinnerBranch.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    dataContainer.setVisibility(View.GONE);
                    tvSelectPrompt.setVisibility(View.VISIBLE);
                } else {
                    dataContainer.setVisibility(View.VISIBLE);
                    tvSelectPrompt.setVisibility(View.GONE);
                    // Optionally update data based on branch
                    updateDashboardData(branches[position]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Buttons
        MaterialButton btnStats = findViewById(R.id.btnStats);
        MaterialButton btnHistory = findViewById(R.id.btnHistory);
        MaterialButton btnKurs = findViewById(R.id.btnKurs);
        MaterialButton btnClosing = findViewById(R.id.btnClosing);
        MaterialButton btnNewTransaction = findViewById(R.id.btnNewTransaction);

        btnStats.setOnClickListener(v -> startActivity(new Intent(this, StatisticActivity.class)));
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        btnKurs.setOnClickListener(v -> {
            Intent intent = new Intent(this, KursActivity.class);
            intent.putExtra("ROLE", userRole);
            startActivity(intent);
        });
        btnClosing.setOnClickListener(v -> startActivity(new Intent(this, ClosingActivity.class)));
        btnNewTransaction.setOnClickListener(v -> startActivity(new Intent(this, TransactionActivity.class)));
        
        // Role based visibility
        if (userRole.equals("ADMIN")) {
            btnNewTransaction.setVisibility(View.VISIBLE);
            btnKurs.setText("View Kurs");
        } else if (userRole.equals("OWNER")) {
            btnNewTransaction.setVisibility(View.GONE);
            btnClosing.setEnabled(false); 
            btnKurs.setText("Manage Kurs");
        }
    }

    private void updateDashboardData(String branchName) {
        TextView tvBalance = findViewById(R.id.tvBalance);
        TextView tvIncome = findViewById(R.id.tvIncome);
        TextView tvExpense = findViewById(R.id.tvExpense);

        // Simulated branch-specific data
        if (branchName.equals("Medan")) {
            tvBalance.setText("Rp 250.000.000");
            tvIncome.setText("Rp 100.000.000");
            tvExpense.setText("Rp 45.000.000");
        } else if (branchName.equals("Pekan Baru")) {
            tvBalance.setText("Rp 180.000.000");
            tvIncome.setText("Rp 75.000.000");
            tvExpense.setText("Rp 30.000.000");
        } else if (branchName.equals("Lubuk Pakam")) {
            tvBalance.setText("Rp 95.000.000");
            tvIncome.setText("Rp 35.000.000");
            tvExpense.setText("Rp 15.000.000");
        } else if (branchName.equals("Kisaran")) {
            tvBalance.setText("Rp 65.000.000");
            tvIncome.setText("Rp 20.000.000");
            tvExpense.setText("Rp 8.000.000");
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_transaction) {
            startActivity(new Intent(this, TransactionActivity.class));
        } else if (id == R.id.nav_history) {
            startActivity(new Intent(this, HistoryActivity.class));
        } else if (id == R.id.nav_kurs) {
            Intent intent = new Intent(this, KursActivity.class);
            intent.putExtra("ROLE", userRole);
            startActivity(intent);
        } else if (id == R.id.nav_closing) {
            startActivity(new Intent(this, ClosingActivity.class));
        } else if (id == R.id.nav_stats) {
            startActivity(new Intent(this, StatisticActivity.class));
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (id == R.id.nav_logout) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}