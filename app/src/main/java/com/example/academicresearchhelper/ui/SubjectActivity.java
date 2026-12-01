package com.example.academicresearchhelper.ui;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.academicresearchhelper.R;
import com.example.academicresearchhelper.data.Resource;
import com.example.academicresearchhelper.data.SampleData;
import com.example.academicresearchhelper.data.Storage;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

/** The resources of one subject, opened from a Library card. */
public class SubjectActivity extends AppCompatActivity {

    private String subject;
    private LinearLayout list;
    private Storage storage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_subject);
        UiHelper.applyInsets(findViewById(R.id.subject_root));

        storage = new Storage(this);
        subject = getIntent().getStringExtra(UiHelper.EXTRA_SUBJECT);
        if (subject == null) {
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.subject_toolbar);
        toolbar.setTitle("Library");
        toolbar.setNavigationOnClickListener(v -> finish());

        ((TextView) findViewById(R.id.subject_heading)).setText(subject);
        UiHelper.styleSubjectTile(findViewById(R.id.subject_tile), findViewById(R.id.subject_icon), subject);
        list = findViewById(R.id.subject_list);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Rebuilt every time, so the bookmark icons are up to date after visiting a resource.
        list.removeAllViews();
        List<Resource> resources = SampleData.bySubject(subject);
        int books = 0, articles = 0, websites = 0;
        for (Resource r : resources) {
            UiHelper.addResourceRow(getLayoutInflater(), list, r, storage);
            if (Resource.TYPE_BOOK.equals(r.type)) books++;
            else if (Resource.TYPE_ARTICLE.equals(r.type)) articles++;
            else websites++;
        }
        ((TextView) findViewById(R.id.subject_info)).setText(resources.size() + " resources · "
                + books + " books, " + articles + " articles, " + websites + " websites");
    }
}
