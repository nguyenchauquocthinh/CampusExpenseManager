package com.example.campusexpensemanager;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        // ====== 0. GET EMAIL NGƯỜI DÙNG ======
        String email = SharedPreferencesHelper.getSavedEmailStatic(context);
        if (email == null || email.trim().isEmpty()) return;

        DatabaseHelper db = new DatabaseHelper(context);

        // ====== 1. CHECK HÔM NAY CÓ GHI CHI TIÊU CHƯA ======
        if (!db.hasExpenseToday(email)) {
            NotificationUtils.send(
                    context,
                    context.getString(R.string.noti_title_remind),
                    context.getString(R.string.noti_text_no_expense)
            );
        }

        // ====== 2. CHECK SỐ NGÀY KHÔNG GHI CHI TIÊU ======
        int days = db.daysWithoutExpense(email);

        if (days >= 3) {
            NotificationUtils.send(
                    context,
                    context.getString(R.string.noti_days_msg, days),
                    context.getString(R.string.noti_text_record_now)
            );
        }

        // ====== 3. CHECK NGÂN SÁCH ======
        SharedPreferencesHelper prefs = new SharedPreferencesHelper(context);

        int budget = prefs.getBudget();
        int total = db.getTotalExpense(email);

        if (budget > 0) {

            float percent = (float) total / budget * 100f;

            if (percent >= 90) {
                NotificationUtils.send(
                        context,
                        context.getString(R.string.noti_budget_90_title),
                        context.getString(R.string.noti_budget_90_text)
                );
            }
            else if (percent >= 70) {
                NotificationUtils.send(
                        context,
                        context.getString(R.string.noti_budget_70_title),
                        context.getString(R.string.noti_budget_70_text)
                );
            }
        }
    }
}
