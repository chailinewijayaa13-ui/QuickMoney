package com.quickmoney.app;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClosingActivity extends AppCompatActivity {

    private TextInputEditText etDate, etBranch, etSystemTotal, etPhysical;
    private DatabaseHelper dbHelper;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_closing);

        dbHelper = new DatabaseHelper(this);
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etDate = findViewById(R.id.etClosingDate);
        etBranch = findViewById(R.id.etBranch);
        etSystemTotal = findViewById(R.id.etSystemTotal);
        etPhysical = findViewById(R.id.etPhysicalCash);

        String currentBranch = session.getBranch();
        String today = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(new Date());
        
        etDate.setText(today);
        etBranch.setText(currentBranch);

        // Fetch Real Data from SQL
        long income = dbHelper.getSumByType(currentBranch, "Sale");
        long expense = dbHelper.getSumByType(currentBranch, "Purchase");
        long balance = income - expense;
        
        etSystemTotal.setText(String.format(Locale.getDefault(), "%,d", balance).replace(",", "."));

        MaterialButton btnSubmit = findViewById(R.id.btnSubmitClosing);
        btnSubmit.setOnClickListener(v -> {
            String physicalStr = etPhysical.getText().toString();
            if (physicalStr.isEmpty()) {
                Toast.makeText(this, "Please enter physical cash", Toast.LENGTH_SHORT).show();
                return;
            }

            long physical = Long.parseLong(physicalStr);
            long difference = physical - balance;

            String status = difference == 0 ? "Balanced" : "Unbalanced";
            String message = "System: " + etSystemTotal.getText() + 
                             "\nPhysical: " + String.format(Locale.getDefault(), "%,d", physical).replace(",", ".") +
                             "\nDifference: " + String.format(Locale.getDefault(), "%,d", difference).replace(",", ".") +
                             "\nStatus: " + status;

            new AlertDialog.Builder(this)
                .setTitle("Closing Report")
                .setMessage(message)
                .setPositiveButton("Finish", (dialog, which) -> finish())
                .show();
        });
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