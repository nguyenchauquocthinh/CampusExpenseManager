package com.example.campusexpensemanager;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class SettingsActivity extends AppCompatActivity {

    LinearLayout rootSettings;
    Button btnChangePassword, btnLogout;
    Button btnThemeLight, btnThemeDark, btnThemePink;
    Button btnDeleteAll, btnSetBudget;

    DatabaseHelper db;
    SharedPreferencesHelper prefs;

    String userEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        userEmail = getIntent().getStringExtra("email");
        if (userEmail == null) userEmail = "";

        db = new DatabaseHelper(this);
        prefs = new SharedPreferencesHelper(this);

        rootSettings      = findViewById(R.id.rootSettings);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnLogout         = findViewById(R.id.btnLogout);
        btnThemeLight     = findViewById(R.id.btnThemeLight);
        btnThemeDark      = findViewById(R.id.btnThemeDark);
        btnThemePink      = findViewById(R.id.btnThemePink);
        btnDeleteAll      = findViewById(R.id.btnDeleteAll);
        btnSetBudget      = findViewById(R.id.btnSetBudget);

        btnChangePassword.setOnClickListener(v -> {
            Intent i = new Intent(SettingsActivity.this, ChangePasswordActivity.class);
            i.putExtra("email", userEmail);
            startActivity(i);
        });

        btnSetBudget.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, BudgetActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> logout());

        btnThemeLight.setOnClickListener(v -> applyTheme("light"));
        btnThemeDark.setOnClickListener(v -> applyTheme("dark"));
        btnThemePink.setOnClickListener(v -> applyTheme("pink"));

        btnDeleteAll.setOnClickListener(v -> confirmDeleteAll());
    }

    private void logout() {
        prefs.saveEmail("");

        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();

        Toast.makeText(this, getString(R.string.logged_out), Toast.LENGTH_SHORT).show();
    }

    private void applyTheme(String theme) {
        switch (theme) {
            case "light":
                rootSettings.setBackgroundColor(0xFFFFF5FA);
                Toast.makeText(this, getString(R.string.theme_light), Toast.LENGTH_SHORT).show();
                break;

            case "dark":
                rootSettings.setBackgroundColor(0xFF121212);
                Toast.makeText(this, getString(R.string.theme_dark), Toast.LENGTH_SHORT).show();
                break;

            case "pink":
                rootSettings.setBackgroundColor(0xFFFFE4EC);
                Toast.makeText(this, getString(R.string.theme_pink), Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void confirmDeleteAll() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.delete_all_title))
                .setMessage(getString(R.string.delete_all_message))
                .setPositiveButton(getString(R.string.delete), (dialog, which) -> {
                    db.deleteAllExpenses(userEmail);
                    Toast.makeText(this, getString(R.string.deleted_all_done), Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }
}
