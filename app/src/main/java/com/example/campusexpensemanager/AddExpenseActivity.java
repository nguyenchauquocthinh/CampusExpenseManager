package com.example.campusexpensemanager;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

public class AddExpenseActivity extends AppCompatActivity {

    TextInputEditText edtName, edtAmount, edtNote;
    AutoCompleteTextView spCategory;
    Button btnPickDate, btnSave;

    DatabaseHelper db;

    String selectedDate = "";
    String userEmail = "";
    String type = "chi";   // default = expense

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        // ===== USER EMAIL =====
        userEmail = getIntent().getStringExtra("email");
        if (userEmail == null || userEmail.trim().isEmpty()) {
            SharedPreferencesHelper prefs = new SharedPreferencesHelper(this);
            userEmail = prefs.getEmail();
        }

        // ===== TYPE: "chi" / "thu" =====
        type = getIntent().getStringExtra("type");
        if (type == null) type = "chi";

        // ===== VIEW MAPPING =====
        edtName = findViewById(R.id.edtName);
        edtAmount = findViewById(R.id.edtAmount);
        edtNote = findViewById(R.id.edtNote);
        spCategory = findViewById(R.id.spCategory);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnSave = findViewById(R.id.btnSave);

        db = new DatabaseHelper(this);

        // ===== CATEGORY LIST =====
        String[] categoriesChi = {
                getString(R.string.cat_food),
                getString(R.string.cat_move),
                getString(R.string.cat_entertain),
                getString(R.string.cat_shop),
                getString(R.string.cat_bill),
                getString(R.string.cat_health),
                getString(R.string.cat_study),
                getString(R.string.cat_other)
        };

        String[] categoriesThu = {
                getString(R.string.cat_salary),
                getString(R.string.cat_bonus),
                getString(R.string.cat_sale),
                getString(R.string.cat_allowance),
                getString(R.string.cat_in),
                getString(R.string.cat_interest),
                getString(R.string.cat_other)
        };

        String[] listToShow = type.equals("thu") ? categoriesThu : categoriesChi;

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                listToShow
        );

        spCategory.setAdapter(adapter);
        spCategory.setOnClickListener(v -> spCategory.showDropDown());

        // ===== CUSTOM UI BY TYPE =====
        if (type.equals("thu")) {
            btnSave.setText(getString(R.string.save_income));
            edtAmount.setHint(getString(R.string.hint_income_amount));
            btnSave.setBackgroundColor(0xFF2E7D32);
        } else {
            btnSave.setText(getString(R.string.save_expense));
            edtAmount.setHint(getString(R.string.hint_expense_amount));
            btnSave.setBackgroundColor(0xFFC62828);
        }

        // ===== DATE PICKER =====
        btnPickDate.setOnClickListener(v -> pickDate());

        // ===== SAVE =====
        btnSave.setOnClickListener(v -> saveExpense());
    }

    private void pickDate() {
        final Calendar c = Calendar.getInstance();
        int y = c.get(Calendar.YEAR);
        int m = c.get(Calendar.MONTH);
        int d = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    selectedDate = day + "/" + (month + 1) + "/" + year;
                    btnPickDate.setText(getString(R.string.date_prefix) + selectedDate);
                },
                y, m, d
        );

        dialog.show();
    }

    private void saveExpense() {
        String name = edtName.getText().toString().trim();
        String amountStr = edtAmount.getText().toString().trim();
        String note = edtNote.getText().toString().trim();
        String category = spCategory.getText().toString().trim();

        if (name.isEmpty() || amountStr.isEmpty() || category.isEmpty() || selectedDate.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty), Toast.LENGTH_LONG).show();
            return;
        }

        int amount;
        try {
            amount = Integer.parseInt(amountStr);
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.error_invalid_amount), Toast.LENGTH_LONG).show();
            return;
        }

        boolean success = db.addExpense(
                userEmail,
                name,
                category,
                amount,
                note,
                selectedDate,
                type
        );

        if (success) {
            Toast.makeText(this, getString(R.string.save_success), Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, getString(R.string.save_fail), Toast.LENGTH_LONG).show();
        }
    }
}
