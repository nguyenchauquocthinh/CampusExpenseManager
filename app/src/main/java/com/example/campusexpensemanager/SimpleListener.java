package com.example.campusexpensemanager;

import android.view.View;
import android.widget.AdapterView;

public class SimpleListener implements AdapterView.OnItemSelectedListener {

    private final Runnable callback;

    public SimpleListener(Runnable callback) {
        this.callback = callback;
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        if (callback != null) {
            callback.run();
        }
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
        // Không cần xử lý
    }
}
