package com.example.campusexpensemanager;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class ChangePasswordActivity extends AppCompatActivity {

    EditText edtOldPass, edtNewPass, edtConfirmPass;
    Button btnSavePass;
    DatabaseHelper db;
    String email = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        edtOldPass     = findViewById(R.id.edtOldPass);
        edtNewPass     = findViewById(R.id.edtNewPass);
        edtConfirmPass = findViewById(R.id.edtConfirmPass);
        btnSavePass    = findViewById(R.id.btnSavePass);

        db = new DatabaseHelper(this);

        email = getIntent().getStringExtra("email");

        btnSavePass.setOnClickListener(v -> changePassword());
    }

    private void changePassword() {

        String oldPass = edtOldPass.getText().toString().trim();
        String newPass = edtNewPass.getText().toString().trim();
        String confirm = edtConfirmPass.getText().toString().trim();

        // Empty check
        if (oldPass.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        // Check old password using HASH
        if (!db.loginUser(email, oldPass)) {
            Toast.makeText(this, getString(R.string.error_wrong_old_password), Toast.LENGTH_SHORT).show();
            return;
        }

        // Confirm mismatch
        if (!newPass.equals(confirm)) {
            Toast.makeText(this, getString(R.string.error_confirm_not_match), Toast.LENGTH_SHORT).show();
            return;
        }

        // Update password using HASH
        boolean ok = db.updatePasswordHashed(email, newPass);

        if (ok) {
            Toast.makeText(this, getString(R.string.password_change_success), Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, getString(R.string.password_change_fail), Toast.LENGTH_LONG).show();
        }
    }
}
