package com.example.campusexpensemanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "campus.db";
    public static final int DB_VERSION = 4;

    // USER
    public static final String TABLE_USER = "users";
    public static final String COL_ID = "id";
    public static final String COL_FULLNAME = "fullname";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";
    public static final String COL_QUESTION = "question";
    public static final String COL_ANSWER = "answer";

    // EXPENSE
    public static final String TABLE_EXPENSE = "expenses";
    public static final String EX_ID = "id";
    public static final String EX_EMAIL = "email";
    public static final String EX_NAME = "name";
    public static final String EX_CATEGORY = "category";
    public static final String EX_AMOUNT = "amount";
    public static final String EX_NOTE = "note";
    public static final String EX_DATE = "date";
    public static final String EX_TYPE = "type"; // "chi" hoặc "thu"

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE " + TABLE_USER + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_FULLNAME + " TEXT, " +
                        COL_EMAIL + " TEXT UNIQUE, " +
                        COL_PASSWORD + " TEXT, " +
                        COL_QUESTION + " TEXT, " +
                        COL_ANSWER + " TEXT)"
        );

        db.execSQL(
                "CREATE TABLE " + TABLE_EXPENSE + " (" +
                        EX_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        EX_EMAIL + " TEXT, " +
                        EX_NAME + " TEXT, " +
                        EX_CATEGORY + " TEXT, " +
                        EX_AMOUNT + " INTEGER, " +
                        EX_NOTE + " TEXT, " +
                        EX_DATE + " TEXT, " +
                        EX_TYPE + " TEXT)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSE);
        onCreate(db);
    }

    // ========================= SECURITY =========================
    private String hash(String input) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            return "";
        }
    }

    // ========================= USER CRUD =========================

    public boolean registerUser(String fullname, String email, String password, String question, String answer) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT email FROM users WHERE email=?", new String[]{email});
        if (cursor.moveToFirst()) {
            cursor.close();
            return false;
        }
        cursor.close();

        ContentValues cv = new ContentValues();
        cv.put(COL_FULLNAME, fullname);
        cv.put(COL_EMAIL, email);
        cv.put(COL_PASSWORD, hash(password));
        cv.put(COL_QUESTION, question);
        cv.put(COL_ANSWER, hash(answer));

        return db.insert(TABLE_USER, null, cv) != -1;
    }

    public boolean loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashed = hash(password);

        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE email=? AND password=?",
                new String[]{email, hashed}
        );

        boolean ok = cursor.moveToFirst();
        cursor.close();
        return ok;
    }

    public String getFullname(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT fullname FROM users WHERE email=?",
                new String[]{email}
        );

        if (cursor.moveToFirst()) {
            String name = cursor.getString(0);
            cursor.close();
            return name;
        }

        cursor.close();
        return "";
    }

    public String getSecurityQuestionSafe(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT question FROM users WHERE email=?",
                new String[]{email}
        );

        if (cursor.moveToFirst()) {
            String q = cursor.getString(0);
            cursor.close();
            return q;
        }

        cursor.close();
        return null;
    }

    public boolean verifySecurityAnswerSafe(String email, String answer) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashed = hash(answer);

        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE email=? AND answer=?",
                new String[]{email, hashed}
        );

        boolean ok = cursor.moveToFirst();
        cursor.close();
        return ok;
    }

    public boolean updatePasswordHashed(String email, String newPass) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COL_PASSWORD, hash(newPass));

        return db.update(TABLE_USER, cv, "email=?", new String[]{email}) > 0;
    }

    public boolean updateFullname(String email, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COL_FULLNAME, newName);

        return db.update(TABLE_USER, cv, "email=?", new String[]{email}) > 0;
    }

    // ========================= EXPENSE CRUD =========================

    public boolean addExpense(String email, String name, String category,
                              int amount, String note, String date, String type) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(EX_EMAIL, email);
        cv.put(EX_NAME, name);
        cv.put(EX_CATEGORY, category);
        cv.put(EX_AMOUNT, amount);
        cv.put(EX_NOTE, note);
        cv.put(EX_DATE, date);
        cv.put(EX_TYPE, type); // "chi" hoặc "thu"

        return db.insert(TABLE_EXPENSE, null, cv) != -1;
    }

    // ========================= TÍNH TỔNG CHI =========================
    public int getTotalExpense(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT IFNULL(SUM(amount), 0) FROM expenses WHERE email=? AND type='chi'",
                new String[]{email}
        );

        int total = 0;
        if (cursor.moveToFirst()) total = cursor.getInt(0);

        cursor.close();
        return total;
    }

    // ========================= TÍNH TỔNG THU =========================
    public int getTotalIncome(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT IFNULL(SUM(amount), 0) FROM expenses WHERE email=? AND type='thu'",
                new String[]{email}
        );

        int total = 0;
        if (cursor.moveToFirst()) total = cursor.getInt(0);

        cursor.close();
        return total;
    }

    // ========================= TÍNH SỐ DƯ =========================
    public int getBalance(String email) {
        return getTotalIncome(email) - getTotalExpense(email);
    }

    // ========================= LẤY DANH SÁCH CHI TIÊU =========================
    public ArrayList<Expense> getAllExpenses(String email) {
        ArrayList<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM expenses WHERE email=? ORDER BY id DESC",
                new String[]{email}
        );

        while (cursor.moveToNext()) {
            list.add(new Expense(
                    cursor.getInt(cursor.getColumnIndexOrThrow(EX_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(EX_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(EX_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(EX_CATEGORY)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(EX_AMOUNT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(EX_NOTE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(EX_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(EX_TYPE))
            ));
        }

        cursor.close();
        return list;
    }

    public boolean updateExpense(int id, String name, String category, int amount,
                                 String note, String date) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(EX_NAME, name);
        cv.put(EX_CATEGORY, category);
        cv.put(EX_AMOUNT, amount);
        cv.put(EX_NOTE, note);
        cv.put(EX_DATE, date);

        return db.update(TABLE_EXPENSE, cv, "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteExpense(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_EXPENSE, "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public void deleteAllExpenses(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EXPENSE, EX_EMAIL + "=?", new String[]{email});
    }

    // ========================= LẤY CHI TIÊU THÁNG =========================
    public ArrayList<Expense> getExpensesOfMonth(String email, int month, int year) {

        ArrayList<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM expenses WHERE email=? AND type='chi'",
                new String[]{email}
        );

        while (cursor.moveToNext()) {

            String date = cursor.getString(cursor.getColumnIndexOrThrow(EX_DATE)); // dd/MM/yyyy
            if (date == null || !date.contains("/")) continue;

            String[] parts = date.split("/");
            if (parts.length < 3) continue;

            int dMonth = Integer.parseInt(parts[1]);
            int dYear  = Integer.parseInt(parts[2]);

            if (dMonth == month && dYear == year) {

                list.add(new Expense(
                        cursor.getInt(cursor.getColumnIndexOrThrow(EX_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(EX_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(EX_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(EX_CATEGORY)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(EX_AMOUNT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(EX_NOTE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(EX_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(EX_TYPE))
                ));
            }
        }

        cursor.close();
        return list;
    }

    // ========================= CHECK HÔM NAY =========================
    public boolean hasExpenseToday(String email) {
        String today = new java.text.SimpleDateFormat("dd/MM/yyyy")
                .format(new java.util.Date());

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM expenses WHERE email=? AND date=?",
                new String[]{email, today}
        );

        boolean yes = cursor.moveToFirst();
        cursor.close();
        return yes;
    }

    // ========================= SỐ NGÀY KHÔNG CHI TIÊU =========================
    public int daysWithoutExpense(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT date FROM expenses WHERE email=? ORDER BY id DESC LIMIT 1",
                new String[]{email}
        );

        if (!cursor.moveToFirst()) {
            cursor.close();
            return 999;
        }

        String lastDate = cursor.getString(0);
        cursor.close();

        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
            long last = sdf.parse(lastDate).getTime();
            long today = new java.util.Date().getTime();

            long diff = today - last;
            return (int) (diff / (1000 * 60 * 60 * 24));

        } catch (Exception e) {
            return 0;
        }
    }

}
