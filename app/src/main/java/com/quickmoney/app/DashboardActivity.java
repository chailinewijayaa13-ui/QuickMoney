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
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private String userRole;
    private LinearLayout dataContainer, lastPaymentContainer;
    private TextView tvSelectPrompt, tvBalance, tvIncome, tvExpense, tvWelcome;
    private SessionManager session;
    private DatabaseHelper dbHelper;
    private String currentBranchName = "";
    private MaterialButton btnNewTransaction, btnOwnerFullHistory, btnKurs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        session = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);
        
        userRole = getIntent().getStringExtra("ROLE");
        if (userRole == null) userRole = session.getRole();
        session.setRole(userRole);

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
        tvWelcome = findViewById(R.id.tvWelcome);
        dataContainer = findViewById(R.id.dataContainer);
        lastPaymentContainer = findViewById(R.id.lastPaymentContainer);
        tvSelectPrompt = findViewById(R.id.tvSelectPrompt);
        tvBalance = findViewById(R.id.tvBalance);
        tvIncome = findViewById(R.id.tvIncome);
        tvExpense = findViewById(R.id.tvExpense);
        btnNewTransaction = findViewById(R.id.btnNewTransaction);
        btnOwnerFullHistory = findViewById(R.id.btnOwnerFullHistory);
        btnKurs = findViewById(R.id.btnKurs);

        setupUserIdentity();

        // Branch Spinner Setup
        Spinner spinnerBranch = findViewById(R.id.spinnerBranch);
        String[] branches = {"-- Select Branch --", "Kisaran", "Medan", "Lubuk Pakam", "Pekan Baru"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, branches);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBranch.setAdapter(adapter);

        String savedBranch = session.getBranch();
        if (!savedBranch.isEmpty()) {
            for (int i = 0; i < branches.length; i++) {
                if (branches[i].equals(savedBranch)) {
                    spinnerBranch.setSelection(i);
                    currentBranchName = savedBranch;
                    break;
                }
            }
        }

        spinnerBranch.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    dataContainer.setVisibility(View.GONE);
                    tvSelectPrompt.setVisibility(View.VISIBLE);
                    session.setBranch("");
                    currentBranchName = "";
                } else {
                    dataContainer.setVisibility(View.VISIBLE);
                    tvSelectPrompt.setVisibility(View.GONE);
                    currentBranchName = branches[position];
                    session.setBranch(currentBranchName);
                    refreshDashboardData();
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Click Listeners
        findViewById(R.id.btnStats).setOnClickListener(v -> startActivity(new Intent(this, StatisticActivity.class)));
        findViewById(R.id.btnHistory).setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        btnOwnerFullHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        btnKurs.setOnClickListener(v -> {
            Intent intent = new Intent(this, KursActivity.class);
            intent.putExtra("ROLE", userRole);
            startActivity(intent);
        });
        findViewById(R.id.btnClosing).setOnClickListener(v -> startActivity(new Intent(this, ClosingActivity.class)));
        btnNewTransaction.setOnClickListener(v -> startActivity(new Intent(this, TransactionActivity.class)));
    }

    private void setupUserIdentity() {
        NavigationView navigationView = findViewById(R.id.nav_view);
        View headerView = navigationView.getHeaderView(0);
        TextView tvNavName = headerView.findViewById(R.id.tvNavName);
        TextView tvNavRole = headerView.findViewById(R.id.tvNavRole);

        String currentUserName = session.getName();
        tvNavName.setText(currentUserName);
        tvWelcome.setText("Hi, " + currentUserName.split(" ")[0] + " 👋");

        if (userRole.equals("ADMIN")) {
            tvNavRole.setText("Administrator");
            btnNewTransaction.setVisibility(View.VISIBLE);
            btnOwnerFullHistory.setVisibility(View.GONE);
            btnKurs.setText("View Kurs");
        } else {
            tvNavRole.setText("Business Owner");
            btnNewTransaction.setVisibility(View.GONE);
            btnOwnerFullHistory.setVisibility(View.VISIBLE);
            btnKurs.setText("Manage Rates");
            findViewById(R.id.btnClosing).setEnabled(false);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!currentBranchName.isEmpty()) refreshDashboardData();
    }

    private void refreshDashboardData() {
        long income = dbHelper.getSumByType(currentBranchName, "Sale");
        long expense = dbHelper.getSumByType(currentBranchName, "Purchase");
        long balance = income - expense;

        tvIncome.setText(String.format(Locale.getDefault(), "Rp %,d", income).replace(",", "."));
        tvExpense.setText(String.format(Locale.getDefault(), "Rp %,d", expense).replace(",", "."));
        tvBalance.setText(String.format(Locale.getDefault(), "Rp %,d", balance).replace(",", "."));

        lastPaymentContainer.removeAllViews();
        List<TransactionModel> latest = dbHelper.getLatestTransactions(currentBranchName, 3);
        
        if (latest.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("No recent transactions");
            tv.setPadding(0, 20, 0, 0);
            lastPaymentContainer.addView(tv);
        } else {
            for (TransactionModel tm : latest) {
                View itemView = getLayoutInflater().inflate(R.layout.item_last_payment, lastPaymentContainer, false);
                TextView tvTitle = itemView.findViewById(R.id.tvLastTitle);
                TextView tvValue = itemView.findViewById(R.id.tvLastValue);
                tvTitle.setText(tm.getType());
                tvValue.setText(tm.getTotal());
                lastPaymentContainer.addView(itemView);
            }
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
            session.logout();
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