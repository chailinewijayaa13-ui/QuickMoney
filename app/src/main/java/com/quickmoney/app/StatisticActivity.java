package com.quickmoney.app;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class StatisticActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager session;
    private View[] bars;
    private String currentBranch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistic);

        dbHelper = new DatabaseHelper(this);
        session = new SessionManager(this);
        currentBranch = session.getBranch();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Stats - " + (currentBranch.isEmpty() ? "All" : currentBranch));
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Initialize Bar Views
        bars = new View[]{
            findViewById(R.id.vBarMon),
            findViewById(R.id.vBarTue),
            findViewById(R.id.vBarWed),
            findViewById(R.id.vBarThu),
            findViewById(R.id.vBarFri),
            findViewById(R.id.vBarSat),
            findViewById(R.id.vBarSun)
        };

        refreshStats();
    }

    private void refreshStats() {
        TextView tvTotalCount = findViewById(R.id.tvTotalCount);
        TextView tvSummaryInfo = findViewById(R.id.tvSummaryInfo);

        List<TransactionModel> list = dbHelper.getAllTransactionsByBranch(currentBranch);
        tvTotalCount.setText("Total Transactions: " + list.size());
        
        long income = dbHelper.getSumByType(currentBranch, "Sale");
        long expense = dbHelper.getSumByType(currentBranch, "Purchase");
        
        tvSummaryInfo.setText(String.format(Locale.getDefault(), 
            "Total Income: Rp %,d\nTotal Expense: Rp %,d", income, expense).replace(",", "."));

        // Calculate Daily Totals for Bar Chart
        long[] dailyTotals = new long[7]; // 0=Mon, 6=Sun
        for (TransactionModel tm : list) {
            try {
                long time = Long.parseLong(tm.time_raw()); // We need raw time, I should add a getter
                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(time);
                int day = cal.get(Calendar.DAY_OF_WEEK); // Sun=1, Mon=2...
                
                int index = (day == Calendar.SUNDAY) ? 6 : day - 2;
                long val = Long.parseLong(tm.total_raw()); // We need raw total
                dailyTotals[index] += val;
            } catch (Exception ignored) {}
        }

        // Scale Bars
        long max = 0;
        for (long d : dailyTotals) if (d > max) max = d;
        
        if (max == 0) max = 1; // Avoid div by zero

        for (int i = 0; i < 7; i++) {
            int heightPx = (int) ((dailyTotals[i] * 400) / max); // 400px max height
            if (heightPx < 10) heightPx = 10; // Minimum visibility
            
            ViewGroup.LayoutParams params = bars[i].getLayoutParams();
            params.height = heightPx;
            bars[i].setLayoutParams(params);
        }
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