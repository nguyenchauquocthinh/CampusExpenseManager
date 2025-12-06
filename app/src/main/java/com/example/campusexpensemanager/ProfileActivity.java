package com.example.campusexpensemanager;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ProfileActivity extends AppCompatActivity {

    ImageView imgAvatar;
    TextView tvFullname, tvEmail, tvTotalMonth, tvTotalAll;
    Button btnEditName;

    DatabaseHelper db;
    SharedPreferencesHelper prefs;

    String email = "";
    public static final int PICK_IMAGE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        imgAvatar     = findViewById(R.id.imgAvatar);
        tvFullname    = findViewById(R.id.tvFullname);
        tvEmail       = findViewById(R.id.tvEmail);
        tvTotalMonth  = findViewById(R.id.tvTotalMonth);
        tvTotalAll    = findViewById(R.id.tvTotalAll);

        btnEditName   = findViewById(R.id.btnEditName);

        db = new DatabaseHelper(this);
        prefs = new SharedPreferencesHelper(this);

        email = getIntent().getStringExtra("email");

        loadUserInfo();
        loadAvatar();
        loadStats();

        // Avatar click — chọn ảnh
        imgAvatar.setOnClickListener(v -> pickImage());

        // Đổi tên
        btnEditName.setOnClickListener(v -> editNameDialog());
    }

    // ===========================================================
    // LOAD PROFILE
    // ===========================================================
    private void loadUserInfo() {
        tvEmail.setText(email);

        String fullname = db.getFullname(email);
        if (fullname == null || fullname.trim().isEmpty()) fullname = "Người dùng";

        tvFullname.setText(fullname);
    }

    private void loadStats() {
        int totalMonth = db.getTotalExpense(email);
        int totalAll   = db.getTotalExpense(email);

        tvTotalMonth.setText(String.format("%,d đ", totalMonth));
        tvTotalAll.setText(String.format("%,d đ", totalAll));
    }

    // ===========================================================
    // PICK IMAGE
    // ===========================================================
    private void pickImage() {
        Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(i, PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            try {
                Uri uri = data.getData();
                InputStream is = getContentResolver().openInputStream(uri);
                Bitmap bitmap = BitmapFactory.decodeStream(is);

                imgAvatar.setImageBitmap(bitmap);
                saveAvatar(bitmap);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ===========================================================
    // SAVE + LOAD AVATAR
    // ===========================================================
    private void saveAvatar(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);

        prefs.saveAvatar(email, baos.toByteArray());
    }

    private void loadAvatar() {
        byte[] data = prefs.getAvatar(email);
        if (data != null && data.length > 0) {
            Bitmap bmp = BitmapFactory.decodeByteArray(data, 0, data.length);
            imgAvatar.setImageBitmap(bmp);
        }
    }

    // ===========================================================
    // EDIT NAME
    // ===========================================================
    private void editNameDialog() {
        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle(R.string.edit_name);

        final EditText input = new EditText(this);
        input.setHint(R.string.fullname);
        b.setView(input);

        b.setPositiveButton(R.string.save, (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                db.updateFullname(email, newName);
                tvFullname.setText(newName);
            }
        });

        b.setNegativeButton(R.string.cancel, null);
        b.show();
    }
}
