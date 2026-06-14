package com.quickmoney.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.textfield.TextInputEditText;

public class TransactionActivity extends AppCompatActivity {

    private TextInputEditText etNominal, etKurs;
    private TextView tvTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        
        // Robust back button handling
        toolbar.setNavigationOnClickListener(v -> finish());

        etNominal = findViewById(R.id.etNominal);
        etKurs = findViewById(R.id.etKurs);
        tvTotal = findViewById(R.id.tvTotal);

        AutoCompleteTextView actvTransaction = findViewById(R.id.actvTransactionName);
        String[] items = {"Purchase USD", "Sale USD", "Purchase EUR", "Sale EUR", "Purchase SGD", "Sale SGD"};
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
            new AlertDialog.Builder(this)
                .setTitle("Confirm Transaction")
                .setMessage("Are you sure you want to save this transaction?")
                .setPositiveButton("Yes, Save", (dialog, which) -> {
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
                tvTotal.setText("Rp " + String.format("%,.0f", total));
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