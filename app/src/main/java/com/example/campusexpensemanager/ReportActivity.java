package com.example.campusexpensemanager;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class ReportActivity extends AppCompatActivity {

    private PieChart pieChart;
    private BarChart barChart;
    private TextView tvTotalMonth, tvSummary;
    private Spinner spMonth, spYear;
    private DatabaseHelper db;

    private String userEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        db = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("email");

        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);
        tvTotalMonth = findViewById(R.id.tvTotalMonth);
        tvSummary = findViewById(R.id.tvSummary);
        spMonth = findViewById(R.id.spMonth);
        spYear = findViewById(R.id.spYear);

        setupMonthYearPicker();
        loadReport();
    }

    private void setupMonthYearPicker() {

        // Lấy danh sách tháng từ strings.xml — hỗ trợ EN/VI
        String[] months = getResources().getStringArray(R.array.months_list);

        // Tạo danh sách năm động từ 2023 đến 2030
        String[] years = new String[8];
        for (int i = 0; i < 8; i++) {
            years[i] = String.valueOf(2023 + i);
        }

        spMonth.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months));

        spYear.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, years));

        Calendar c = Calendar.getInstance();

        // Set month index đúng với EN/VI: array index 0 = tháng 1
        spMonth.setSelection(c.get(Calendar.MONTH));
        spYear.setSelection(0);

        spMonth.setOnItemSelectedListener(new SimpleListener(this::loadReport));
        spYear.setOnItemSelectedListener(new SimpleListener(this::loadReport));
    }

    private void loadReport() {

        int monthIndex = spMonth.getSelectedItemPosition() + 1; // chuyển lại thành 1–12
        int year = Integer.parseInt(spYear.getSelectedItem().toString());

        ArrayList<Expense> list = db.getExpensesOfMonth(userEmail, monthIndex, year);

        if (list.isEmpty()) {
            tvTotalMonth.setText(getString(R.string.no_data_month));
            pieChart.clear();
            barChart.clear();
            tvSummary.setText("");
            return;
        }

        int total = 0;
        HashMap<String, Integer> categoryMap = new HashMap<>();
        HashMap<Integer, Integer> dayMap = new HashMap<>();

        for (Expense e : list) {

            total += e.amount;
            categoryMap.put(e.category,
                    categoryMap.getOrDefault(e.category, 0) + e.amount);

            int day = Integer.parseInt(e.date.split("/")[0]);
            dayMap.put(day,
                    dayMap.getOrDefault(day, 0) + e.amount);
        }

        tvTotalMonth.setText(
                getString(R.string.total_month,
                        monthIndex, year, String.format("%,d", total))
        );

        setupPieChart(categoryMap);
        setupBarChart(dayMap);

        // Tìm danh mục chi nhiều nhất
        String maxCategory = "";
        int maxAmount = 0;
        for (String key : categoryMap.keySet()) {
            if (categoryMap.get(key) > maxAmount) {
                maxAmount = categoryMap.get(key);
                maxCategory = key;
            }
        }

        tvSummary.setText(
                getString(R.string.summary_text,
                        maxCategory,
                        list.size(),
                        String.format("%,d", total / 30))
        );
    }

    private void setupPieChart(HashMap<String, Integer> categoryData) {

        ArrayList<PieEntry> entries = new ArrayList<>();

        for (String key : categoryData.keySet()) {
            entries.add(new PieEntry(categoryData.get(key), key));
        }

        PieDataSet dataSet =
                new PieDataSet(entries, getString(R.string.category_chart_label));

        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setSliceSpace(2f);

        pieChart.setData(new PieData(dataSet));
        pieChart.animateY(900);
        pieChart.invalidate();
    }

    private void setupBarChart(HashMap<Integer, Integer> dayData) {

        ArrayList<BarEntry> entries = new ArrayList<>();

        for (int day : dayData.keySet()) {
            entries.add(new BarEntry(day, dayData.get(day)));
        }

        BarDataSet dataSet =
                new BarDataSet(entries, getString(R.string.daily_spending_label));

        dataSet.setColors(ColorTemplate.COLORFUL_COLORS);

        barChart.setData(new BarData(dataSet));
        barChart.animateY(900);
        barChart.invalidate();
    }
}
