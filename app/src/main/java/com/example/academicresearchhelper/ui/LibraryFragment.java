package com.example.academicresearchhelper.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.academicresearchhelper.R;
import com.example.academicresearchhelper.data.SampleData;

/** Library tab (Task 2): one card per subject. Tapping a card opens that subject's resources. */
public class LibraryFragment extends TabFragment {

    public LibraryFragment() {
        super(R.layout.fragment_library);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        GridLayout grid = view.findViewById(R.id.library_grid);
        LayoutInflater inflater = getLayoutInflater();

        ((TextView) view.findViewById(R.id.library_subtitle)).setText(
                "Browse " + SampleData.all().size() + " free resources by subject.");

        for (int i = 0; i < SampleData.SUBJECTS.length; i++) {
            final String subject = SampleData.SUBJECTS[i];
            View card = inflater.inflate(R.layout.item_subject, grid, false);
            UiHelper.styleSubjectTile(card.findViewById(R.id.subject_tile),
                    card.findViewById(R.id.subject_icon), subject);
            ((TextView) card.findViewById(R.id.subject_name)).setText(subject);
            int count = SampleData.bySubject(subject).size();
            ((TextView) card.findViewById(R.id.subject_count)).setText(count + " resources");
            card.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), SubjectActivity.class);
                intent.putExtra(UiHelper.EXTRA_SUBJECT, subject);
                startActivity(intent);
            });
            grid.addView(card);
        }
    }

    @Override
    protected void refresh() {
        // The subject list never changes, so there is nothing to update.
    }
}
