package com.quickmoney.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.textfield.TextInputEditText;

public class TransactionActivity extends AppCompatActivity {

    private TextInputEditText etNominal, etKurs;
    private TextView tvTotal;
    private AutoCompleteTextView actvTransaction;
    private DatabaseHelper dbHelper;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction);

        dbHelper = new DatabaseHelper(this);
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etNominal = findViewById(R.id.etNominal);
        etKurs = findViewById(R.id.etKurs);
        tvTotal = findViewById(R.id.tvTotal);
        actvTransaction = findViewById(R.id.actvTransactionName);

        String[] items = {
            "Purchase 🇺🇸 USD", "Sale 🇺🇸 USD",
            "Purchase 🇪🇺 EUR", "Sale 🇪🇺 EUR",
            "Purchase 🇸🇬 SGD", "Sale 🇸🇬 SGD",
            "Purchase 🇯🇵 JPY", "Sale 🇯🇵 JPY",
            "Purchase 🇲🇾 MYR", "Sale 🇲🇾 MYR",
            "Purchase 🇦🇺 AUD", "Sale 🇦🇺 AUD"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        actvTransaction.setAdapter(adapter);

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculate();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        };

        etNominal.addTextChangedListener(watcher);
        etKurs.addTextChangedListener(watcher);

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            String type = actvTransaction.getText().toString();
            String nominal = etNominal.getText().toString();
            String total = tvTotal.getText().toString();
            String currentBranch = session.getBranch();

            if (type.isEmpty() || nominal.isEmpty()) {
                Toast.makeText(this, "Please complete the form!", Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(this)
                .setTitle("Confirm Transaction")
                .setMessage("Save " + type + " for " + total + " in branch " + currentBranch + "?")
                .setPositiveButton("Yes, Save", (dialog, which) -> {
                    // SAVE WITH BRANCH DATA
                    dbHelper.addTransaction(type, nominal, total, currentBranch);
                    
                    startActivity(new Intent(this, SuccessActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
        });
    }

    private void calculate() {
        if (etNominal.getText() == null || etKurs.getText() == null) return;
        String sNominal = etNominal.getText().toString();
        String sKurs = etKurs.getText().toString();

        if (!sNominal.isEmpty() && !sKurs.isEmpty()) {
            try {
                double nominal = Double.parseDouble(sNominal);
                double kurs = Double.parseDouble(sKurs);
                double total = nominal * kurs;
                tvTotal.setText("Rp " + String.format("%,.0f", total).replace(",", "."));
            } catch (Exception e) {
                tvTotal.setText("Rp 0");
            }
        } else {
            tvTotal.setText("Rp 0");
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