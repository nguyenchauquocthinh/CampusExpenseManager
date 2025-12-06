package com.example.campusexpensemanager;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;
import android.view.View;

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText edtEmail, edtAnswer, edtNewPass, edtConfirmPass;
    TextView tvQuestion;
    Button btnCheckEmail, btnCheckAnswer, btnUpdate;

    LinearLayout layoutAnswer, layoutNewPass, layoutConfirmPass;

    DatabaseHelper db;
    String userEmail = "";
    boolean isVerified = false;
    int failCount = 0;
    long lockUntil = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        db = new DatabaseHelper(this);

        // Inputs
        edtEmail = findViewById(R.id.edtEmail);
        edtAnswer = findViewById(R.id.edtAnswer);
        edtNewPass = findViewById(R.id.edtNewPass);
        edtConfirmPass = findViewById(R.id.edtConfirmPass);

        // Text
        tvQuestion = findViewById(R.id.tvQuestion);

        // Buttons
        btnCheckEmail = findViewById(R.id.btnCheckEmail);
        btnCheckAnswer = findViewById(R.id.btnCheckAnswer);
        btnUpdate = findViewById(R.id.btnUpdate);

        // Layouts
        layoutAnswer = findViewById(R.id.layoutAnswer);
        layoutNewPass = findViewById(R.id.layoutNewPass);
        layoutConfirmPass = findViewById(R.id.layoutConfirmPass);

        hideAllSteps();

        btnCheckEmail.setOnClickListener(v -> checkEmail());
        btnCheckAnswer.setOnClickListener(v -> checkAnswer());
        btnUpdate.setOnClickListener(v -> updatePassword());
    }

    // Ẩn toàn bộ các bước sau email
    private void hideAllSteps() {
        tvQuestion.setVisibility(View.GONE);
        layoutAnswer.setVisibility(View.GONE);
        btnCheckAnswer.setVisibility(View.GONE);

        layoutNewPass.setVisibility(View.GONE);
        layoutConfirmPass.setVisibility(View.GONE);
        btnUpdate.setVisibility(View.GONE);
    }

    // Bước 1 — kiểm tra email (không để lộ email có tồn tại hay không)
    private void checkEmail() {
        String email = edtEmail.getText().toString().trim();

        // Lấy QUESTION KEY thay vì TEXT
        String questionKey = db.getSecurityQuestionSafe(email);

        if (questionKey == null) {
            Toast.makeText(this,
                    getString(R.string.check_email_safe_message),
                    Toast.LENGTH_LONG).show();
            return;
        }

        userEmail = email;

        // Lấy string từ resource theo KEY (q_pet → R.string.q_pet)
        int id = getResources().getIdentifier(questionKey, "string", getPackageName());
        if (id == 0) {
            tvQuestion.setText(getString(R.string.security_question));
        } else {
            tvQuestion.setText(getString(id));
        }

        tvQuestion.setVisibility(View.VISIBLE);
        layoutAnswer.setVisibility(View.VISIBLE);
        btnCheckAnswer.setVisibility(View.VISIBLE);

        isVerified = false;
        failCount = 0;
    }

    // Bước 2 — kiểm tra câu trả lời
    private void checkAnswer() {

        if (System.currentTimeMillis() < lockUntil) {
            long sec = (lockUntil - System.currentTimeMillis()) / 1000;
            Toast.makeText(this,
                    getString(R.string.locked_message, sec),
                    Toast.LENGTH_LONG).show();
            return;
        }

        String answer = edtAnswer.getText().toString().trim();

        if (db.verifySecurityAnswerSafe(userEmail, answer)) {

            Toast.makeText(this,
                    getString(R.string.msg_answer_correct),
                    Toast.LENGTH_LONG).show();

            isVerified = true;

            layoutNewPass.setVisibility(View.VISIBLE);
            layoutConfirmPass.setVisibility(View.VISIBLE);
            btnUpdate.setVisibility(View.VISIBLE);

        } else {

            failCount++;

            if (failCount >= 3) {
                lockUntil = System.currentTimeMillis() + 30000;
                failCount = 0;
                Toast.makeText(this,
                        getString(R.string.too_many_attempts),
                        Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this,
                        getString(R.string.msg_answer_wrong),
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    // Bước 3 — đổi mật khẩu
    private void updatePassword() {

        if (!isVerified) {
            Toast.makeText(this,
                    getString(R.string.error_need_verify_answer),
                    Toast.LENGTH_LONG).show();
            return;
        }

        String newPass = edtNewPass.getText().toString().trim();
        String confirm = edtConfirmPass.getText().toString().trim();

        if (newPass.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this,
                    getString(R.string.error_empty_newpass),
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPass.equals(confirm)) {
            Toast.makeText(this,
                    getString(R.string.error_password_mismatch),
                    Toast.LENGTH_LONG).show();
            return;
        }

        boolean success = db.updatePasswordHashed(userEmail, newPass);

        if (success) {
            Toast.makeText(this,
                    getString(R.string.msg_change_pass_success),
                    Toast.LENGTH_LONG).show();
            finish();
        }
    }
}
