package com.example.academicresearchhelper.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.academicresearchhelper.R;
import com.example.academicresearchhelper.data.Resource;
import com.example.academicresearchhelper.data.SampleData;
import com.example.academicresearchhelper.logic.SearchEngine;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

/** Search tab (Task 1). Results update while you type or change a filter. */
public class SearchFragment extends TabFragment {

    private static final String[] SORTS = {
            SearchEngine.SORT_BEST, SearchEngine.SORT_NEWEST, SearchEngine.SORT_OLDEST
    };

    private EditText input;
    private ChipGroup typeGroup;
    private Spinner subjectSpinner;
    private Spinner sortSpinner;
    private TextView count;
    private View empty;
    private TextView emptyText;
    private LinearLayout results;

    /** Words sent from Home before this screen existed. */
    private String pendingQuery;

    public SearchFragment() {
        super(R.layout.fragment_search);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        input = view.findViewById(R.id.search_input);
        typeGroup = view.findViewById(R.id.search_type_group);
        subjectSpinner = view.findViewById(R.id.search_subject);
        sortSpinner = view.findViewById(R.id.search_sort);
        count = view.findViewById(R.id.search_count);
        empty = view.findViewById(R.id.search_empty);
        emptyText = view.findViewById(R.id.search_empty_text);
        results = view.findViewById(R.id.search_results);

        // Subject dropdown: "All subjects" + the six subjects.
        String[] subjects = new String[SampleData.SUBJECTS.length + 1];
        subjects[0] = "All subjects";
        System.arraycopy(SampleData.SUBJECTS, 0, subjects, 1, SampleData.SUBJECTS.length);
        subjectSpinner.setAdapter(makeAdapter(subjects));
        sortSpinner.setAdapter(makeAdapter(SORTS));

        AdapterView.OnItemSelectedListener onPick = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                runSearch();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        };
        subjectSpinner.setOnItemSelectedListener(onPick);
        sortSpinner.setOnItemSelectedListener(onPick);
        typeGroup.setOnCheckedStateChangeListener((group, checkedIds) -> runSearch());

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                runSearch();
            }
        });
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                UiHelper.hideKeyboard(input);
                return true;
            }
            return false;
        });

        if (pendingQuery != null) {
            input.setText(pendingQuery);
            pendingQuery = null;
        }
    }

    private ArrayAdapter<String> makeAdapter(String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    /** Called by Home's search bar. */
    public void setQuery(String query) {
        if (input == null) {
            pendingQuery = query;
            return;
        }
        input.setText(query);
        input.setSelection(input.getText().length());
    }

    @Override
    protected void refresh() {
        runSearch(); // also updates the bookmark icons
    }

    private void runSearch() {
        if (results == null) {
            return;
        }
        String query = input.getText().toString();
        String type = selectedType();
        int subjectPos = subjectSpinner.getSelectedItemPosition();
        String subject = subjectPos <= 0 ? SearchEngine.ALL : SampleData.SUBJECTS[subjectPos - 1];
        String sort = SORTS[Math.max(0, sortSpinner.getSelectedItemPosition())];

        List<Resource> found = SearchEngine.search(SampleData.all(), query, type, subject, sort);

        results.removeAllViews();
        for (Resource r : found) {
            UiHelper.addResourceRow(getLayoutInflater(), results, r, storage);
        }

        boolean noFilters = query.trim().isEmpty() && SearchEngine.ALL.equals(type) && SearchEngine.ALL.equals(subject);
        if (noFilters) {
            count.setText("All " + found.size() + " resources");
        } else {
            count.setText(found.size() == 1 ? "1 result" : found.size() + " results");
        }
        empty.setVisibility(found.isEmpty() ? View.VISIBLE : View.GONE);
        if (found.isEmpty()) {
            emptyText.setText(query.trim().isEmpty()
                    ? "Nothing matches these filters."
                    : "No results for “" + query.trim() + "”.");
        }
    }

    private String selectedType() {
        int id = typeGroup.getCheckedChipId();
        if (id == R.id.chip_article) return Resource.TYPE_ARTICLE;
        if (id == R.id.chip_book) return Resource.TYPE_BOOK;
        if (id == R.id.chip_website) return Resource.TYPE_WEBSITE;
        return SearchEngine.ALL;
    }
}
