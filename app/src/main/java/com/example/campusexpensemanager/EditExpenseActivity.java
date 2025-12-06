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

public class EditExpenseActivity extends AppCompatActivity {

    TextInputEditText edtName, edtAmount, edtNote;
    AutoCompleteTextView spCategory;
    Button btnPickDate, btnUpdate, btnDelete;

    DatabaseHelper db;

    int expenseId;
    String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_expense);

        // Ánh xạ view
        edtName     = findViewById(R.id.edtName);
        edtAmount   = findViewById(R.id.edtAmount);
        edtNote     = findViewById(R.id.edtNote);
        spCategory  = findViewById(R.id.spCategory);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnUpdate   = findViewById(R.id.btnUpdate);
        btnDelete   = findViewById(R.id.btnDelete);

        db = new DatabaseHelper(this);

        // ===== DANH MỤC (dùng đúng key trong strings.xml) =====
        String[] categories = {
                getString(R.string.cat_food),
                getString(R.string.cat_move),
                getString(R.string.cat_entertain),
                getString(R.string.cat_shop),
                getString(R.string.cat_bill),
                getString(R.string.cat_health),
                getString(R.string.cat_study),
                getString(R.string.cat_other)
        };

        ArrayAdapter<String> categoryAdapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_dropdown_item_1line,
                        categories);
        spCategory.setAdapter(categoryAdapter);
        spCategory.setOnClickListener(v -> spCategory.showDropDown());

        // ===== NHẬN DỮ LIỆU TỪ INTENT =====
        expenseId = getIntent().getIntExtra("id", -1);

        String name     = getIntent().getStringExtra("name");
        String category = getIntent().getStringExtra("category");
        String note     = getIntent().getStringExtra("note");
        String date     = getIntent().getStringExtra("date");

        edtName.setText(name == null ? "" : name);
        spCategory.setText(category == null ? "" : category, false);
        edtNote.setText(note == null ? "" : note);

        selectedDate = (date == null || date.isEmpty()) ? "" : date;
        if (selectedDate.isEmpty()) {
            btnPickDate.setText(getString(R.string.pick_date));
        } else {
            btnPickDate.setText(getString(R.string.date_prefix) + selectedDate);
        }

        // Sự kiện
        btnPickDate.setOnClickListener(v -> pickDate());
        btnUpdate.setOnClickListener(v -> updateExpense());
        btnDelete.setOnClickListener(v -> deleteExpense());
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        int y = c.get(Calendar.YEAR);
        int m = c.get(Calendar.MONTH);
        int d = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate = dayOfMonth + "/" + (month + 1) + "/" + year;
                    btnPickDate.setText(getString(R.string.date_prefix) + selectedDate);
                },
                y, m, d
        );

        dialog.show();
    }

    private void updateExpense() {
        String name = edtName.getText().toString().trim();
        String amountStr = edtAmount.getText().toString().trim();
        String category = spCategory.getText().toString().trim();
        String note = edtNote.getText().toString().trim();

        if (name.isEmpty() || category.isEmpty() || amountStr.isEmpty() || selectedDate.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty), Toast.LENGTH_SHORT).show();
            return;
        }

        int amount;
        try {
            amount = Integer.parseInt(amountStr);
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.error_invalid_amount), Toast.LENGTH_SHORT).show();
            return;
        }

        boolean ok = db.updateExpense(expenseId, name, category, amount, note, selectedDate);

        if (ok) {
            Toast.makeText(this, getString(R.string.update_success), Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, getString(R.string.update_failed), Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteExpense() {
        boolean ok = db.deleteExpense(expenseId);

        if (ok) {
            Toast.makeText(this, getString(R.string.delete_success), Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, getString(R.string.delete_failed), Toast.LENGTH_SHORT).show();
        }
    }
}
