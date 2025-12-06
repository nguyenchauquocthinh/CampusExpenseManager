package com.example.campusexpensemanager;

import androidx.appcompat.app.AppCompatActivity;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;

public class MainActivity extends AppCompatActivity {

    TextView tvWelcome, tvCurrentMonth, tvBalanceHeader, tvBudgetStatus;

    // Chỉ còn 2 chỉ số: THU + CHI
    TextView tvTotalIncome, tvTotalOutcome;

    ListView lvExpenses;

    LinearLayout layoutAddExpense, layoutReport, layoutSettings;
    Spinner spnFilterCategory;

    DatabaseHelper db;
    String loggedEmail = "";

    ExpenseAdapter adapter;
    ArrayList<Expense> list;

    boolean hasShownAlert90 = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvWelcome       = findViewById(R.id.tvWelcome);
        tvCurrentMonth  = findViewById(R.id.tvCurrentMonth);
        tvBalanceHeader = findViewById(R.id.tvBalanceHeader);
        tvBudgetStatus  = findViewById(R.id.tvBudgetStatus);

        tvTotalIncome   = findViewById(R.id.tvTotalIncome);
        tvTotalOutcome  = findViewById(R.id.tvTotalOutcome);

        layoutAddExpense = findViewById(R.id.layoutAddExpense);
        layoutReport     = findViewById(R.id.layoutReport);
        layoutSettings   = findViewById(R.id.layoutSettings);

        lvExpenses        = findViewById(R.id.lvExpenses);
        spnFilterCategory = findViewById(R.id.spnFilterCategory);

        db = new DatabaseHelper(this);
        NotificationUtils.createChannel(this);
        ReminderScheduler.scheduleDaily(this);

        loggedEmail = getIntent().getStringExtra("email");
        if (loggedEmail == null) loggedEmail = "";

        setCurrentMonth();

        // Profile
        tvWelcome.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, ProfileActivity.class);
            i.putExtra("email", loggedEmail);
            startActivity(i);
        });

        layoutAddExpense.setOnClickListener(v -> showAddTypeDialog());

        layoutReport.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ReportActivity.class);
            intent.putExtra("email", loggedEmail);
            startActivity(intent);
        });

        layoutSettings.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            intent.putExtra("email", loggedEmail);
            startActivity(intent);
        });
    }

    private void showAddTypeDialog() {
        String[] options = {
                getString(R.string.type_expense),
                getString(R.string.type_income)
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.title_choose_transaction));
        builder.setItems(options, (dialog, which) -> {

            String type = (which == 0) ? "chi" : "thu";

            Intent intent = new Intent(MainActivity.this, AddExpenseActivity.class);
            intent.putExtra("email", loggedEmail);
            intent.putExtra("type", type);
            startActivity(intent);
        });

        builder.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserInfo();
        loadBudgetInfo();
        loadMoneySummary();
        loadExpenseList();
    }

    private void loadUserInfo() {
        String fullname = db.getFullname(loggedEmail);

        if (fullname == null || fullname.isEmpty()) {
            tvWelcome.setText(getString(R.string.hello_student));
        } else {
            tvWelcome.setText(getString(R.string.hello_name, fullname));
        }
    }

    // ==========================================================
    //   TÍNH TỔNG THU - CHI - SỐ DƯ
    // ==========================================================
    private void loadMoneySummary() {

        int totalChi = db.getTotalExpense(loggedEmail);
        int totalThu = db.getTotalIncome(loggedEmail);
        int soDu = db.getBalance(loggedEmail);

        // HIỂN THỊ SỐ DƯ TRÊN HEADER
        tvBalanceHeader.setText(String.format("%,d đ", soDu));

        // HIỂN THỊ CHỈ SỐ THU + CHI
        tvTotalIncome.setText(getString(R.string.total_income, totalThu));
        tvTotalOutcome.setText(getString(R.string.total_expense, totalChi));
    }


    // ============================================
    // BUDGET MODE
    // ============================================
    private void loadBudgetInfo() {

        int totalChi = db.getTotalExpense(loggedEmail);

        SharedPreferencesHelper prefs = new SharedPreferencesHelper(this);
        int budget = prefs.getBudget();

        int currentColor = 0x00000000;
        Drawable bg = tvBudgetStatus.getBackground();
        if (bg instanceof ColorDrawable) {
            currentColor = ((ColorDrawable) bg).getColor();
        }

        if (budget <= 0) {
            tvBudgetStatus.setText(getString(R.string.no_budget));
            animateColorChange(tvBudgetStatus, currentColor, 0x33FFFFFF);
            return;
        }

        int remain = budget - totalChi;
        float percent = ((float) totalChi / budget) * 100f;

        tvBudgetStatus.setText(
                getString(R.string.budget_info,
                        budget, remain, (int) percent)
        );

        if (totalChi > budget) {

            animateColorChange(tvBudgetStatus, currentColor, 0x55FF0000);
            tvBudgetStatus.setText(getString(R.string.alert_budget_over));

            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.alert_budget_over))
                    .setMessage(getString(R.string.alert_over_detail,
                            totalChi, budget))
                    .setPositiveButton(getString(R.string.view_report), (d, w) -> {
                        Intent i = new Intent(this, ReportActivity.class);
                        i.putExtra("email", loggedEmail);
                        startActivity(i);
                    })
                    .setNegativeButton(getString(R.string.close), null)
                    .show();

            return;
        }

        if (percent < 70) {
            animateColorChange(tvBudgetStatus, currentColor, 0x3300FF00);
        }
        else if (percent < 90) {
            animateColorChange(tvBudgetStatus, currentColor, 0x33FFFF00);
        }
        else {
            animateColorChange(tvBudgetStatus, currentColor, 0x33FF8800);
            if (!hasShownAlert90) {
                showBudgetAlert(percent);
                hasShownAlert90 = true;
            }
        }
    }

    private void showBudgetAlert(float percent) {
        AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setTitle(getString(R.string.alert_budget));
        alert.setMessage(getString(R.string.alert_warning_90, (int) percent));
        alert.setPositiveButton(getString(R.string.view_report), (dialog, w) -> {
            Intent i = new Intent(this, ReportActivity.class);
            i.putExtra("email", loggedEmail);
            startActivity(i);
        });
        alert.setNegativeButton(getString(R.string.later), null);
        alert.show();
    }

    private void setCurrentMonth() {
        Calendar c = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("MM/yyyy");

        tvCurrentMonth.setText(
                getString(R.string.main_month_summary, sdf.format(c.getTime()))
        );
    }


    // =====================================================
    //   HÀM DỊCH DANH MỤC
    // =====================================================
    private String translateCategory(String cat) {
        SharedPreferencesHelper prefs = new SharedPreferencesHelper(this);
        String lang = prefs.getLanguage();

        if (lang.equals("en")) {
            switch (cat) {
                case "Ăn uống": return "Food";
                case "Di chuyển": return "Transport";
                case "Giải trí": return "Entertainment";
                case "Mua sắm": return "Shopping";
                case "Hóa đơn": return "Bills";
                case "Y tế": return "Health";
                case "Giáo dục": return "Education";
                case "Khác": return "Others";
                case "Lương": return "Salary";
                case "Thưởng": return "Bonus";
                case "Bán hàng": return "Sales";
                case "Phụ cấp": return "Allowance";
                case "Tiền chuyển vào": return "Incoming";
                case "Tiền lãi": return "Interest";
            }
        }
        return cat;
    }

    private String reverseCategory(String cat) {
        SharedPreferencesHelper prefs = new SharedPreferencesHelper(this);
        String lang = prefs.getLanguage();

        if (lang.equals("en")) {
            switch (cat) {
                case "Food": return "Ăn uống";
                case "Transport": return "Di chuyển";
                case "Entertainment": return "Giải trí";
                case "Shopping": return "Mua sắm";
                case "Bills": return "Hóa đơn";
                case "Health": return "Y tế";
                case "Education": return "Giáo dục";
                case "Others": return "Khác";
                case "Salary": return "Lương";
                case "Bonus": return "Thưởng";
                case "Sales": return "Bán hàng";
                case "Allowance": return "Phụ cấp";
                case "Incoming": return "Tiền chuyển vào";
                case "Interest": return "Tiền lãi";
            }
        }

        return cat;
    }

    // =====================================================
    //   LOAD LIST + FILTER
    // =====================================================
    private void loadExpenseList() {

        list = db.getAllExpenses(loggedEmail);

        if (list.isEmpty()) {
            list.add(new Expense(
                    0,
                    loggedEmail,
                    getString(R.string.no_transaction),
                    "-",
                    0,
                    "",
                    "",
                    "none"
            ));
        }

        adapter = new ExpenseAdapter(this, list);
        lvExpenses.setAdapter(adapter);

        HashSet<String> categories = new HashSet<>();
        categories.add(getString(R.string.filter_all));

        for (Expense e : list) {
            if (e.category != null && !e.category.equals("-"))
                categories.add(translateCategory(e.category));
        }

        ArrayList<String> categoryList = new ArrayList<>(categories);

        ArrayAdapter<String> spnAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categoryList);

        spnFilterCategory.setAdapter(spnAdapter);

        spnFilterCategory.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {

                String selected = categoryList.get(position);

                if (selected.equals(getString(R.string.filter_all))) {
                    adapter.getFilter().filter("all");
                } else {
                    adapter.getFilter().filter(reverseCategory(selected));
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });

        lvExpenses.setOnItemClickListener((parent, view, position, id) -> {

            Expense ex = list.get(position);
            if (ex.id == 0) return;

            Intent intent = new Intent(MainActivity.this, EditExpenseActivity.class);
            intent.putExtra("id", ex.id);
            intent.putExtra("name", ex.name != null ? ex.name : "");
            intent.putExtra("category", ex.category != null ? ex.category : "");
            intent.putExtra("amount", ex.amount);
            intent.putExtra("note", ex.note != null ? ex.note : "");
            intent.putExtra("date", ex.date != null ? ex.date : "");
            intent.putExtra("type", ex.type != null ? ex.type : "chi");

            startActivity(intent);
        });
    }

    // =====================================================
    //   ANIMATION HELPER
    // =====================================================
    private void animateColorChange(TextView tv, int startColor, int endColor) {
        ValueAnimator anim = ValueAnimator.ofObject(new ArgbEvaluator(), startColor, endColor);
        anim.setDuration(500);
        anim.addUpdateListener(a -> tv.setBackgroundColor((int) a.getAnimatedValue()));
        anim.start();
    }
}
