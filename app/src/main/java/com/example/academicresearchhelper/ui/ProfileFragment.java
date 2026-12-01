package com.example.academicresearchhelper.ui;

import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.academicresearchhelper.R;
import com.example.academicresearchhelper.data.Reference;
import com.example.academicresearchhelper.data.Resource;
import com.example.academicresearchhelper.data.SampleData;
import com.example.academicresearchhelper.logic.CitationFormatter;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/** Profile tab: name, stats, saved bookmarks grouped by subject (Task 3), saved references, settings. */
public class ProfileFragment extends TabFragment {

    private TextView greeting;
    private EditText nameInput;
    private TextView statBookmarks, statReferences, statNotes;
    private LinearLayout bookmarksList, referencesList;
    private TextView bookmarksEmpty, referencesEmpty;

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        greeting = view.findViewById(R.id.profile_greeting);
        nameInput = view.findViewById(R.id.profile_name);
        statBookmarks = view.findViewById(R.id.stat_bookmarks);
        statReferences = view.findViewById(R.id.stat_references);
        statNotes = view.findViewById(R.id.stat_notes);
        bookmarksList = view.findViewById(R.id.profile_bookmarks);
        referencesList = view.findViewById(R.id.profile_references);
        bookmarksEmpty = view.findViewById(R.id.profile_bookmarks_empty);
        referencesEmpty = view.findViewById(R.id.profile_references_empty);

        // ---- Name ----
        nameInput.setText(storage.getName());
        view.findViewById(R.id.profile_name_save).setOnClickListener(v -> saveName());
        nameInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                saveName();
                return true;
            }
            return false;
        });

        // ---- Default citation style ----
        MaterialButtonToggleGroup styleGroup = view.findViewById(R.id.settings_style_group);
        styleGroup.check("MLA".equals(storage.getCiteStyle()) ? R.id.settings_style_mla : R.id.settings_style_apa);
        styleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                storage.setCiteStyle(checkedId == R.id.settings_style_mla ? "MLA" : "APA");
            }
        });

        // ---- Dark mode ----
        MaterialSwitch dark = view.findViewById(R.id.settings_dark);
        dark.setChecked(storage.isDarkMode());
        dark.setOnCheckedChangeListener((button, isChecked) -> {
            storage.setDarkMode(isChecked);
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        // ---- Clear saved data ----
        view.findViewById(R.id.settings_clear).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Clear saved data?")
                        .setMessage("This deletes your bookmarks, notes, saved references and history from this phone. It can't be undone.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Clear", (d, which) -> {
                            storage.clearSavedData();
                            refresh();
                            Toast.makeText(requireContext(), "Saved data cleared.", Toast.LENGTH_SHORT).show();
                        })
                        .show());
    }

    private void saveName() {
        storage.setName(nameInput.getText().toString().trim());
        UiHelper.hideKeyboard(nameInput);
        Toast.makeText(requireContext(), "Name saved.", Toast.LENGTH_SHORT).show();
        refresh();
    }

    @Override
    protected void refresh() {
        String name = storage.getName();
        greeting.setText(name.isEmpty() ? "Your profile" : name + "'s profile");

        List<Resource> bookmarks = storage.getBookmarkedResources();
        List<Reference> references = storage.getReferences();
        int notes = 0;
        for (Resource r : bookmarks) {
            if (!storage.getNote(r.id).isEmpty()) {
                notes++;
            }
        }
        statBookmarks.setText(String.valueOf(bookmarks.size()));
        statReferences.setText(String.valueOf(references.size()));
        statNotes.setText(String.valueOf(notes));

        showBookmarks(bookmarks);
        showReferences(references);
    }

    // ===================== Bookmarks, grouped by subject =====================

    private void showBookmarks(List<Resource> bookmarks) {
        LayoutInflater inflater = getLayoutInflater();
        bookmarksList.removeAllViews();
        bookmarksEmpty.setVisibility(bookmarks.isEmpty() ? View.VISIBLE : View.GONE);

        for (String subject : SampleData.SUBJECTS) {
            // Collect this subject's bookmarks.
            List<Resource> inSubject = new ArrayList<>();
            for (Resource r : bookmarks) {
                if (r.subject.equals(subject)) {
                    inSubject.add(r);
                }
            }
            if (inSubject.isEmpty()) {
                continue;
            }
            TextView header = (TextView) inflater.inflate(R.layout.item_section_header, bookmarksList, false);
            header.setText(subject + " · " + inSubject.size());
            bookmarksList.addView(header);

            for (final Resource r : inSubject) {
                View row = inflater.inflate(R.layout.item_bookmark, bookmarksList, false);
                ((TextView) row.findViewById(R.id.bookmark_title)).setText(r.title);
                ((TextView) row.findViewById(R.id.bookmark_meta)).setText(r.type + " · " + r.metaLine());
                String note = storage.getNote(r.id);
                TextView noteView = row.findViewById(R.id.bookmark_note);
                noteView.setVisibility(note.isEmpty() ? View.GONE : View.VISIBLE);
                noteView.setText("Note: " + note);
                row.setOnClickListener(v -> UiHelper.openResource(requireContext(), r.id));
                row.findViewById(R.id.bookmark_remove).setOnClickListener(v -> removeBookmark(r));
                bookmarksList.addView(row);
            }
        }
    }

    private void removeBookmark(final Resource r) {
        final String note = storage.getNote(r.id);
        storage.removeBookmark(r.id);
        refresh();
        Snackbar.make(requireView(), "Bookmark removed", Snackbar.LENGTH_LONG)
                .setAnchorView(main().getBottomNav())
                .setAction("Undo", v -> {
                    storage.addBookmark(r.id);
                    storage.setNote(r.id, note);
                    refresh();
                })
                .show();
    }

    // ===================== Saved references =====================

    private void showReferences(List<Reference> references) {
        LayoutInflater inflater = getLayoutInflater();
        referencesList.removeAllViews();
        referencesEmpty.setVisibility(references.isEmpty() ? View.VISIBLE : View.GONE);

        for (final Reference ref : references) {
            View row = inflater.inflate(R.layout.item_reference, referencesList, false);
            ((TextView) row.findViewById(R.id.reference_label)).setText(ref.style + " · " + ref.type);
            ((TextView) row.findViewById(R.id.reference_text)).setText(
                    Html.fromHtml(CitationFormatter.format(ref, true), Html.FROM_HTML_MODE_LEGACY));
            final String plain = CitationFormatter.format(ref, false);
            row.findViewById(R.id.reference_copy).setOnClickListener(v -> UiHelper.copyToClipboard(requireContext(), plain));
            row.findViewById(R.id.reference_share).setOnClickListener(v -> UiHelper.share(requireContext(), plain));
            row.findViewById(R.id.reference_edit).setOnClickListener(v -> main().openCiteForReference(ref.id));
            row.findViewById(R.id.reference_delete).setOnClickListener(v ->
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Delete this reference?")
                            .setMessage(plain)
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Delete", (d, which) -> {
                                storage.deleteReference(ref.id);
                                refresh();
                            })
                            .show());
            referencesList.addView(row);
        }
    }
}
