package com.example.campusexpensemanager;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;

public class RegisterActivity extends AppCompatActivity {

    EditText edtFullname, edtEmail, edtPassword, edtConfirm, edtAnswer;
    Spinner spQuestion;
    Button btnRegister;

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);

        edtFullname = findViewById(R.id.edtFullname);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirm = findViewById(R.id.edtConfirm);
        edtAnswer = findViewById(R.id.edtAnswer);
        spQuestion = findViewById(R.id.spQuestion);
        btnRegister = findViewById(R.id.btnRegister);

        // Load câu hỏi bảo mật từ strings.xml
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.security_questions,
                android.R.layout.simple_spinner_dropdown_item
        );
        spQuestion.setAdapter(adapter);

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String fullname = edtFullname.getText().toString().trim();
        String email    = edtEmail.getText().toString().trim();
        String pass     = edtPassword.getText().toString().trim();
        String confirm  = edtConfirm.getText().toString().trim();
        String question = spQuestion.getSelectedItem().toString();
        String answer   = edtAnswer.getText().toString().trim();

        if (fullname.isEmpty() || email.isEmpty() || pass.isEmpty() ||
                confirm.isEmpty() || answer.isEmpty()) {

            Toast.makeText(this,
                    getString(R.string.error_fill_all),
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!pass.equals(confirm)) {
            Toast.makeText(this,
                    getString(R.string.error_password_mismatch),
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = db.registerUser(fullname, email, pass, question, answer);

        if (success) {
            Toast.makeText(this,
                    getString(R.string.register_success),
                    Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this,
                    getString(R.string.error_email_exists),
                    Toast.LENGTH_LONG).show();
        }
    }
}
