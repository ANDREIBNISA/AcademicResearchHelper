package com.example.academicresearchhelper.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.academicresearchhelper.R;
import com.example.academicresearchhelper.data.Resource;
import com.example.academicresearchhelper.data.SampleData;
import com.example.academicresearchhelper.data.Storage;
import com.example.academicresearchhelper.logic.CitationFormatter;
import com.example.academicresearchhelper.logic.CredibilityChecker;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

/** One resource's page: details, Open / Bookmark / Cite, personal note, source check, related. */
public class  ResourceDetailActivity extends AppCompatActivity {

    private static final int MAX_RELATED = 3;

    private Storage storage;
    private Resource resource;
    private MaterialButton bookmarkButton;
    private View noteCard;
    private EditText noteInput;
    private LinearLayout related;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_resource_detail);
        UiHelper.applyInsets(findViewById(R.id.detail_root));

        storage = new Storage(this);
        resource = SampleData.findById(getIntent().getIntExtra(UiHelper.EXTRA_RESOURCE_ID, -1));
        if (resource == null) {
            finish();
            return;
        }
        storage.addRecent(resource.id);

        MaterialToolbar toolbar = findViewById(R.id.detail_toolbar);
        toolbar.setTitle(resource.type);
        toolbar.setNavigationOnClickListener(v -> finish());

        showDetails();
        showSourceCheck();

        // ---- Buttons ----
        findViewById(R.id.detail_open).setOnClickListener(v -> UiHelper.openLink(this, resource.url));

        bookmarkButton = findViewById(R.id.detail_bookmark);
        bookmarkButton.setOnClickListener(v -> toggleBookmark());

        findViewById(R.id.detail_cite).setOnClickListener(v -> {
            // Go back to the main window and fill the Cite tab with this resource.
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra(MainActivity.EXTRA_CITE_RESOURCE, resource.id);
            startActivity(intent);
        });

        // ---- Note ----
        noteCard = findViewById(R.id.detail_note_card);
        noteInput = findViewById(R.id.detail_note);
        noteInput.setText(storage.getNote(resource.id));
        findViewById(R.id.detail_note_save).setOnClickListener(v -> {
            storage.setNote(resource.id, noteInput.getText().toString().trim());
            UiHelper.hideKeyboard(noteInput);
            Toast.makeText(this, "Note saved.", Toast.LENGTH_SHORT).show();
        });

        related = findViewById(R.id.detail_related);
        ((TextView) findViewById(R.id.detail_related_title)).setText("More in " + resource.subject);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBookmarkUi();
        showRelated();
    }

    private void showDetails() {
        ((TextView) findViewById(R.id.detail_type)).setText(resource.type);
        ((TextView) findViewById(R.id.detail_subject)).setText(resource.subject);
        ((TextView) findViewById(R.id.detail_title)).setText(resource.title);
        ((TextView) findViewById(R.id.detail_authors)).setText("By " + UiHelper.readableAuthors(resource.authors));

        // "2024 · O'Reilly Media · 3rd ed." or "1953 · Nature · Vol. 171, no. 4356"
        StringBuilder meta = new StringBuilder();
        meta.append(resource.year).append(" · ").append(resource.publisher);
        if (!resource.edition.isEmpty()) {
            meta.append(" · ").append(CitationFormatter.editionText(resource.edition));
        }
        if (!resource.volume.isEmpty()) {
            meta.append(" · Vol. ").append(resource.volume);
            if (!resource.issue.isEmpty()) {
                meta.append(", no. ").append(resource.issue);
            }
        }
        ((TextView) findViewById(R.id.detail_meta)).setText(meta.toString());
        ((TextView) findViewById(R.id.detail_description)).setText(resource.description);

        StringBuilder tags = new StringBuilder();
        for (String tag : resource.tags.split(",")) {
            tags.append("#").append(tag.trim().replace(" ", "")).append("   ");
        }
        ((TextView) findViewById(R.id.detail_tags)).setText(tags.toString().trim());
    }

    private void showSourceCheck() {
        int year = UiHelper.currentYear();
        LinearLayout checks = findViewById(R.id.detail_checks);
        LayoutInflater inflater = getLayoutInflater();

        boolean author = CredibilityChecker.hasAuthor(resource);
        addCheck(inflater, checks, author, "Author listed",
                author ? "By " + UiHelper.readableAuthors(resource.authors)
                        : "No author is named. Find out who wrote it.");

        boolean publisher = CredibilityChecker.isKnownPublisher(resource);
        addCheck(inflater, checks, publisher, "Known publisher",
                publisher ? resource.publisher + " is a well-known academic source."
                        : resource.publisher + " is not on the app's known list. Look it up before you rely on it.");

        boolean recent = CredibilityChecker.isRecentEnough(resource, year);
        String recentText;
        if (!CredibilityChecker.needsRecentSource(resource.subject)) {
            recentText = "Published " + resource.year + ". Older sources are fine for " + resource.subject + ".";
        } else if (recent) {
            recentText = "Published " + resource.year + ", within " + CredibilityChecker.RECENT_YEARS
                    + " years. " + resource.subject + " changes fast, so this matters.";
        } else {
            recentText = "Published " + resource.year + ", more than " + CredibilityChecker.RECENT_YEARS
                    + " years ago. " + resource.subject + " changes fast: look for a newer source too.";
        }
        addCheck(inflater, checks, recent, "Recent enough", recentText);

        int score = CredibilityChecker.score(resource, year);
        TextView scoreView = findViewById(R.id.detail_score);
        scoreView.setText(score + " / 3");
        scoreView.setTextColor(ContextCompat.getColor(this, score == 3 ? R.color.check_pass : R.color.check_fail));
        ((TextView) findViewById(R.id.detail_verdict)).setText(CredibilityChecker.verdict(score));
    }

    private void addCheck(LayoutInflater inflater, LinearLayout parent, boolean passed, String label, String detail) {
        View row = inflater.inflate(R.layout.item_check, parent, false);
        ImageView icon = row.findViewById(R.id.check_icon);
        icon.setImageResource(passed ? R.drawable.ic_check_circle : R.drawable.ic_warning_circle);
        icon.setImageTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, passed ? R.color.check_pass : R.color.check_fail)));
        ((TextView) row.findViewById(R.id.check_label)).setText(label);
        ((TextView) row.findViewById(R.id.check_detail)).setText(detail);
        parent.addView(row);
    }

    // ===================== Bookmark =====================

    private void toggleBookmark() {
        if (storage.isBookmarked(resource.id)) {
            storage.removeBookmark(resource.id);
            noteInput.setText("");
            Toast.makeText(this, "Bookmark removed.", Toast.LENGTH_SHORT).show();
        } else {
            storage.addBookmark(resource.id);
            Toast.makeText(this, "Bookmarked! Add a note below if you like.", Toast.LENGTH_SHORT).show();
        }
        updateBookmarkUi();
    }

    private void updateBookmarkUi() {
        boolean saved = storage.isBookmarked(resource.id);
        bookmarkButton.setText(saved ? "Bookmarked" : "Bookmark");
        bookmarkButton.setIconResource(saved ? R.drawable.ic_bookmark : R.drawable.ic_bookmark_border);
        noteCard.setVisibility(saved ? View.VISIBLE : View.GONE);
    }

    // ===================== Related =====================

    private void showRelated() {
        related.removeAllViews();
        int shown = 0;
        for (Resource r : SampleData.bySubject(resource.subject)) {
            if (r.id != resource.id && shown < MAX_RELATED) {
                UiHelper.addResourceRow(getLayoutInflater(), related, r, storage);
                shown++;
            }
        }
    }
}
