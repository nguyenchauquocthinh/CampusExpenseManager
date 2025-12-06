package com.example.campusexpensemanager;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.*;
import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    EditText edtEmail, edtPassword;
    TextView btnLogin, btnGotoRegister, btnForgot, btnLanguage;
    CheckBox cbRemember;

    DatabaseHelper db;
    SharedPreferencesHelper prefs;
    String currentLang = "vi";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        prefs = new SharedPreferencesHelper(this);
        currentLang = prefs.getLanguage();

        setLocale(currentLang);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);
        prefs = new SharedPreferencesHelper(this);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);

        btnLogin = findViewById(R.id.btnLogin);
        btnGotoRegister = findViewById(R.id.btnRegister);
        btnForgot = findViewById(R.id.btnForgot);
        cbRemember = findViewById(R.id.cbRemember);
        btnLanguage = findViewById(R.id.btnLanguage);

        // Hiển thị lang hiện tại
        btnLanguage.setText(currentLang.equals("vi") ?
                getString(R.string.lang_en_vi) :
                getString(R.string.lang_vi_en));

        // Auto fill email
        edtEmail.setText(prefs.getEmail());

        // Login
        btnLogin.setOnClickListener(v -> loginUser());

        // Register
        btnGotoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        // Forgot
        btnForgot.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));

        // Switch language
        btnLanguage.setOnClickListener(v -> toggleLanguage());
    }

    private void toggleLanguage() {
        String newLang = currentLang.equals("vi") ? "en" : "vi";
        prefs.saveLanguage(newLang);
        setLocale(newLang);
        recreate();
    }

    private void setLocale(String lang) {
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);

        Configuration config = new Configuration();
        config.locale = locale;

        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }

    private void loginUser() {
        String email = edtEmail.getText().toString().trim();
        String pass = edtPassword.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this,
                    getString(R.string.error_empty_login),
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = db.loginUser(email, pass);

        if (success) {

            if (cbRemember.isChecked()) {
                prefs.saveEmail(email);
            }

            Toast.makeText(this,
                    getString(R.string.msg_login_success),
                    Toast.LENGTH_LONG).show();

            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("email", email);

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();

        } else {
            Toast.makeText(this,
                    getString(R.string.error_wrong_login),
                    Toast.LENGTH_LONG).show();
        }
    }
}
