package com.example.campusexpensemanager;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class BudgetActivity extends AppCompatActivity {

    EditText edtBudget;
    Button btnSaveBudget;

    SharedPreferencesHelper prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        prefs = new SharedPreferencesHelper(this);

        edtBudget = findViewById(R.id.edtBudget);
        btnSaveBudget = findViewById(R.id.btnSaveBudget);

        // Load old budget if exists
        int oldBudget = prefs.getBudget();
        if (oldBudget > 0) {
            edtBudget.setText(String.valueOf(oldBudget));
        }

        btnSaveBudget.setOnClickListener(v -> saveBudget());
    }

    private void saveBudget() {
        String budgetStr = edtBudget.getText().toString().trim();

        if (budgetStr.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty), Toast.LENGTH_SHORT).show();
            return;
        }

        int amount;
        try {
            amount = Integer.parseInt(budgetStr);
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.error_invalid_amount), Toast.LENGTH_SHORT).show();
            return;
        }

        prefs.saveBudget(amount);

        Toast.makeText(this, getString(R.string.save_success), Toast.LENGTH_LONG).show();
        finish();
    }
}
