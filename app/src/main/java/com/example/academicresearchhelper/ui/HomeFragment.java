package com.example.academicresearchhelper.ui;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.academicresearchhelper.R;
import com.example.academicresearchhelper.data.Resource;
import com.example.academicresearchhelper.data.SampleData;

import java.util.Calendar;
import java.util.List;

/** Home tab: greeting, a search shortcut, two featured resources and recently viewed ones. */
public class HomeFragment extends TabFragment {

    private TextView greeting;
    private LinearLayout featured;
    private LinearLayout recent;
    private TextView recentEmpty;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        greeting = view.findViewById(R.id.home_greeting);
        featured = view.findViewById(R.id.home_featured);
        recent = view.findViewById(R.id.home_recent);
        recentEmpty = view.findViewById(R.id.home_recent_empty);

        // Pressing "search" on the keyboard jumps to the Search tab with the same words.
        EditText search = view.findViewById(R.id.home_search);
        search.setOnEditorActionListener((v, actionId, event) -> {
            boolean enterPressed = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_SEARCH || enterPressed) {
                String query = search.getText().toString();
                UiHelper.hideKeyboard(search);
                search.setText("");
                main().openSearch(query);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void refresh() {
        String name = storage.getName();
        // A normal greeting that depends on the time of day.
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String hello;
        if (hour < 12) {
            hello = "Good morning";
        } else if (hour < 18) {
            hello = "Good afternoon";
        } else {
            hello = "Good evening";
        }
        greeting.setText(name.isEmpty() ? hello : hello + ", " + name);

        LayoutInflater inflater = getLayoutInflater();
        List<Resource> all = SampleData.all();

        // Featured: two resources that change every day (half a list apart, so they differ).
        featured.removeAllViews();
        int day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        UiHelper.addResourceRow(inflater, featured, all.get(day % all.size()), storage);
        UiHelper.addResourceRow(inflater, featured, all.get((day + all.size() / 2) % all.size()), storage);

        // Recently viewed, newest first.
        recent.removeAllViews();
        List<Integer> ids = storage.getRecentIds();
        for (int id : ids) {
            Resource r = SampleData.findById(id);
            if (r != null) {
                UiHelper.addResourceRow(inflater, recent, r, storage);
            }
        }
        recentEmpty.setVisibility(ids.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
