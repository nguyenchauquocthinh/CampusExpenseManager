package com.example.campusexpensemanager;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import java.util.ArrayList;

public class ExpenseAdapter extends BaseAdapter implements Filterable {

    Context context;
    ArrayList<Expense> list;          // list đang hiển thị
    ArrayList<Expense> originalList;  // list gốc để lọc

    public ExpenseAdapter(Context context, ArrayList<Expense> list) {
        this.context = context;
        this.list = new ArrayList<>(list);
        this.originalList = new ArrayList<>(list);
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int position) {
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_expense, parent, false);
        }

        TextView tvName     = convertView.findViewById(R.id.tvItemName);
        TextView tvAmount   = convertView.findViewById(R.id.tvItemAmount);
        TextView tvCategory = convertView.findViewById(R.id.tvItemCategory);
        TextView tvDate     = convertView.findViewById(R.id.tvItemDate);

        Expense ex = list.get(position);

        String name = ex.name == null ? context.getString(R.string.no_name) : ex.name;
        String category = ex.category == null ? context.getString(R.string.no_category) : ex.category;
        String date = ex.date == null ? context.getString(R.string.no_date) : ex.date;
        String type = ex.type == null ? "chi" : ex.type;

        tvName.setText(name);
        tvAmount.setText(String.format("%,d %s", ex.amount, context.getString(R.string.currency)));

        tvCategory.setText(context.getString(R.string.label_category_item, category));
        tvDate.setText(context.getString(R.string.label_date_item, date));

        if (type.equals("thu")) {
            tvAmount.setTextColor(Color.parseColor("#1B5E20"));
            convertView.setBackgroundColor(Color.parseColor("#E8F5E9"));
        } else {
            tvAmount.setTextColor(Color.parseColor("#C62828"));
            convertView.setBackgroundColor(Color.parseColor("#FFEBEE"));
        }

        return convertView;
    }

    // ===========================================
    //               FILTER CATEGORY
    // ===========================================
    @Override
    public Filter getFilter() {
        return new Filter() {

            @Override
            protected FilterResults performFiltering(CharSequence constraint) {

                String filterText = constraint.toString().toLowerCase().trim();
                FilterResults results = new FilterResults();

                // Nếu chọn "Tất cả" → trả list gốc
                if (filterText.isEmpty() || filterText.equals("all")) {
                    results.values = originalList;
                    results.count = originalList.size();
                } else {

                    ArrayList<Expense> filtered = new ArrayList<>();

                    for (Expense e : originalList) {
                        if (e.category != null &&
                                e.category.toLowerCase().contains(filterText)) {
                            filtered.add(e);
                        }
                    }

                    results.values = filtered;
                    results.count = filtered.size();
                }

                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                list = new ArrayList<>((ArrayList<Expense>) results.values);
                notifyDataSetChanged();
            }
        };
    }

    // Dùng khi load lại list sau khi thêm / xoá giao dịch
    public void updateList(ArrayList<Expense> newList) {
        this.originalList = new ArrayList<>(newList);
        this.list = new ArrayList<>(newList);
        notifyDataSetChanged();
    }
}
