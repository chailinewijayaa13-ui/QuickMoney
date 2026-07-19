package com.quickmoney.app;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class UpdateKursActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_kurs);

        DatabaseHelper dbHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());

        // Setup Dropdown for Currencies with Flags
        AutoCompleteTextView actvCurrency = findViewById(R.id.actvCurrency);
        TextInputEditText etBuyRate = findViewById(R.id.etBuyRate);
        
        String[] currencies = {
            "🇺🇸 USD", "🇪🇺 EUR", "🇬🇧 GBP", "🇦🇺 AUD", "🇯🇵 JPY",
            "🇸🇬 SGD", "🇨🇳 CNY", "🇲🇾 MYR", "🇨🇦 CAD", "🇨🇭 CHF",
            "🇭🇰 HKD", "🇰🇷 KRW", "🇹🇭 THB", "🇸🇦 SAR"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, currencies);
        actvCurrency.setAdapter(adapter);

        MaterialButton btnUpdate = findViewById(R.id.btnUpdate);
        btnUpdate.setOnClickListener(v -> {
            String selectedCurrency = actvCurrency.getText().toString();
            String rate = etBuyRate.getText().toString();
            
            if (selectedCurrency.isEmpty() || rate.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                // UPDATE IN SQLITE DATABASE
                dbHelper.updateOrInsertKurs(selectedCurrency, rate);
                Toast.makeText(this, "Success: " + selectedCurrency + " updated in SQL!", Toast.LENGTH_SHORT).show();
                finish();
            }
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