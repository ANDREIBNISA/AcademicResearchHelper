package com.example.academicresearchhelper.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.academicresearchhelper.R;
import com.example.academicresearchhelper.data.Reference;
import com.example.academicresearchhelper.data.Resource;
import com.example.academicresearchhelper.data.SampleData;
import com.example.academicresearchhelper.logic.CitationFormatter;
import com.example.academicresearchhelper.logic.ReferenceValidator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputLayout;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cite tab (Task 4). The form can be filled by hand, filled from a resource (Cite button),
 * or loaded from a saved reference to edit it. The preview updates on every key press.
 */
public class CiteFragment extends TabFragment {

    private MaterialButtonToggleGroup styleGroup;
    private MaterialButtonToggleGroup typeGroup;
    private TextInputLayout tilAuthors, tilTitle, tilYear, tilEdition, tilPublisher,
            tilVolume, tilIssue, tilPages, tilUrl, tilAccess;
    /** Field name (same names the validator uses) -> its input box. */
    private final Map<String, TextInputLayout> fields = new LinkedHashMap<>();
    private View articleFields;
    private View editBanner;
    private TextView previewLabel;
    private TextView preview;
    private MaterialButton saveButton;
    private MaterialButton clearButton;
    private ScrollView scroll;

    /** 0 = making a new reference; otherwise the id of the saved reference being edited. */
    private long editingId = 0;
    /** True while code (not the user) is filling the form. */
    private boolean filling = false;

    // Requests that arrive before the screen exists.
    private int pendingResourceId = -1;
    private long pendingReferenceId = -1;

    public CiteFragment() {
        super(R.layout.fragment_cite);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        scroll = view.findViewById(R.id.cite_scroll);
        styleGroup = view.findViewById(R.id.cite_style_group);
        typeGroup = view.findViewById(R.id.cite_type_group);
        tilAuthors = view.findViewById(R.id.til_authors);
        tilTitle = view.findViewById(R.id.til_title);
        tilYear = view.findViewById(R.id.til_year);
        tilEdition = view.findViewById(R.id.til_edition);
        tilPublisher = view.findViewById(R.id.til_publisher);
        tilVolume = view.findViewById(R.id.til_volume);
        tilIssue = view.findViewById(R.id.til_issue);
        tilPages = view.findViewById(R.id.til_pages);
        tilUrl = view.findViewById(R.id.til_url);
        tilAccess = view.findViewById(R.id.til_access);
        articleFields = view.findViewById(R.id.cite_article_fields);
        editBanner = view.findViewById(R.id.cite_edit_banner);
        previewLabel = view.findViewById(R.id.cite_preview_label);
        preview = view.findViewById(R.id.cite_preview);
        saveButton = view.findViewById(R.id.cite_save);
        clearButton = view.findViewById(R.id.cite_clear);

        fields.put("authors", tilAuthors);
        fields.put("title", tilTitle);
        fields.put("year", tilYear);
        fields.put("edition", tilEdition);
        fields.put("publisher", tilPublisher);
        fields.put("volume", tilVolume);
        fields.put("issue", tilIssue);
        fields.put("pages", tilPages);
        fields.put("url", tilUrl);
        fields.put("accessDate", tilAccess);

        styleGroup.check("MLA".equals(storage.getCiteStyle()) ? R.id.cite_style_mla : R.id.cite_style_apa);

        styleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                updatePreview();
            }
        });
        typeGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                updateTypeFields(!filling);
                updatePreview();
            }
        });

        // Typing in a box clears its red error and updates the preview.
        for (final TextInputLayout til : fields.values()) {
            til.getEditText().addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) { }

                @Override
                public void afterTextChanged(Editable s) {
                    til.setError(null);
                    if (!filling) {
                        updatePreview();
                    }
                }
            });
        }

        saveButton.setOnClickListener(v -> save());
        view.findViewById(R.id.cite_copy).setOnClickListener(v -> copy());
        clearButton.setOnClickListener(v -> clearForm());

        updateTypeFields(true);
        updatePreview();

        if (pendingResourceId > 0) {
            loadResource(pendingResourceId);
            pendingResourceId = -1;
        } else if (pendingReferenceId > 0) {
            loadReference(pendingReferenceId);
            pendingReferenceId = -1;
        }
    }

    @Override
    protected void refresh() {
        // Keep whatever the student was typing. Nothing to reload.
    }

    // ===================== Reading and showing the form =====================

    private String selectedStyle() {
        return styleGroup.getCheckedButtonId() == R.id.cite_style_mla ? "MLA" : "APA";
    }

    private String selectedType() {
        int id = typeGroup.getCheckedButtonId();
        if (id == R.id.cite_type_article) return Resource.TYPE_ARTICLE;
        if (id == R.id.cite_type_website) return Resource.TYPE_WEBSITE;
        return Resource.TYPE_BOOK;
    }

    /** Shows only the boxes the chosen type needs, and renames the publisher box. */
    private void updateTypeFields(boolean autofillDate) {
        String type = selectedType();
        boolean book = Resource.TYPE_BOOK.equals(type);
        boolean article = Resource.TYPE_ARTICLE.equals(type);
        boolean website = Resource.TYPE_WEBSITE.equals(type);

        tilEdition.setVisibility(book ? View.VISIBLE : View.GONE);
        articleFields.setVisibility(article ? View.VISIBLE : View.GONE);
        tilAccess.setVisibility(website ? View.VISIBLE : View.GONE);

        if (article) {
            tilPublisher.setHint("Journal name *");
        } else if (website) {
            tilPublisher.setHint("Website name *");
        } else {
            tilPublisher.setHint("Publisher *");
        }
        tilUrl.setHint(website ? "Link (URL) *" : "Link (URL or DOI)");

        if (website && autofillDate && text(tilAccess).isEmpty()) {
            tilAccess.getEditText().setText(UiHelper.todayIso());
        }
    }

    private String text(TextInputLayout til) {
        return til.getEditText().getText().toString().trim();
    }

    private void setText(TextInputLayout til, String value) {
        til.getEditText().setText(value == null ? "" : value);
    }

    /** Builds a Reference from what is in the boxes. Boxes hidden for this type are left out. */
    private Reference readForm() {
        Reference ref = new Reference();
        ref.id = editingId;
        ref.style = selectedStyle();
        ref.type = selectedType();
        ref.authors = text(tilAuthors);
        ref.title = text(tilTitle);
        ref.year = text(tilYear);
        ref.publisher = text(tilPublisher);
        ref.url = text(tilUrl);
        if (Resource.TYPE_BOOK.equals(ref.type)) {
            ref.edition = text(tilEdition);
        }
        if (Resource.TYPE_ARTICLE.equals(ref.type)) {
            ref.volume = text(tilVolume);
            ref.issue = text(tilIssue);
            ref.pages = text(tilPages);
        }
        if (Resource.TYPE_WEBSITE.equals(ref.type)) {
            ref.accessDate = text(tilAccess);
        }
        return ref;
    }

    private void updatePreview() {
        Reference ref = readForm();
        previewLabel.setText("Preview · " + ("MLA".equals(ref.style) ? "MLA 9" : "APA 7"));
        boolean nothingTyped = ref.authors.isEmpty() && ref.title.isEmpty() && ref.year.isEmpty()
                && ref.publisher.isEmpty() && ref.url.isEmpty();
        if (nothingTyped) {
            preview.setText("Fill in the form to see your reference here.");
        } else {
            preview.setText(Html.fromHtml(CitationFormatter.format(ref, true), Html.FROM_HTML_MODE_LEGACY));
        }
    }

    /** Puts a reference into the form. */
    private void fill(Reference ref) {
        filling = true;
        styleGroup.check("MLA".equals(ref.style) ? R.id.cite_style_mla : R.id.cite_style_apa);
        if (Resource.TYPE_ARTICLE.equals(ref.type)) {
            typeGroup.check(R.id.cite_type_article);
        } else if (Resource.TYPE_WEBSITE.equals(ref.type)) {
            typeGroup.check(R.id.cite_type_website);
        } else {
            typeGroup.check(R.id.cite_type_book);
        }
        setText(tilAuthors, ref.authors);
        setText(tilTitle, ref.title);
        setText(tilYear, ref.year);
        setText(tilEdition, ref.edition);
        setText(tilPublisher, ref.publisher);
        setText(tilVolume, ref.volume);
        setText(tilIssue, ref.issue);
        setText(tilPages, ref.pages);
        setText(tilUrl, ref.url);
        setText(tilAccess, ref.accessDate);
        filling = false;
        clearErrors();
        updateTypeFields(false);
        updatePreview();
        scroll.post(() -> scroll.smoothScrollTo(0, 0));
    }

    private void setEditMode(long id) {
        editingId = id;
        boolean editing = id != 0;
        editBanner.setVisibility(editing ? View.VISIBLE : View.GONE);
        saveButton.setText(editing ? "Update reference" : "Save reference");
        clearButton.setText(editing ? "Cancel edit" : "Clear");
    }

    private void clearErrors() {
        for (TextInputLayout til : fields.values()) {
            til.setError(null);
        }
    }

    // ===================== Called from other screens =====================

    /** The Cite button on a resource page: fill the form from that resource. */
    public void loadResource(int resourceId) {
        if (preview == null) {
            pendingResourceId = resourceId;
            return;
        }
        Resource r = SampleData.findById(resourceId);
        if (r == null) {
            return;
        }
        setEditMode(0);
        fill(Reference.fromResource(r, storage.getCiteStyle(), UiHelper.todayIso()));
        Toast.makeText(requireContext(), "Filled in from “" + r.title + "”", Toast.LENGTH_SHORT).show();
    }

    /** The Edit button on a saved reference. */
    public void loadReference(long referenceId) {
        if (preview == null) {
            pendingReferenceId = referenceId;
            return;
        }
        Reference ref = storage.getReference(referenceId);
        if (ref == null) {
            return;
        }
        setEditMode(ref.id);
        fill(ref);
    }

    // ===================== Buttons =====================

    /** Shows red errors under wrong boxes. Returns true if everything is fine. */
    private boolean validate(Reference ref) {
        clearErrors();
        Map<String, String> errors = ReferenceValidator.validate(ref, UiHelper.currentYear(), UiHelper.todayIso());
        if (errors.isEmpty()) {
            return true;
        }
        EditText firstBad = null;
        for (Map.Entry<String, String> e : errors.entrySet()) {
            TextInputLayout til = fields.get(e.getKey());
            if (til != null) {
                til.setError(e.getValue());
                if (firstBad == null) {
                    firstBad = til.getEditText();
                }
            }
        }
        if (firstBad != null) {
            firstBad.requestFocus();
        }
        Toast.makeText(requireContext(), "Please fix the boxes marked in red.", Toast.LENGTH_SHORT).show();
        return false;
    }

    private void save() {
        Reference ref = readForm();
        if (!validate(ref)) {
            return;
        }
        boolean wasEditing = editingId != 0;
        storage.saveReference(ref);
        Toast.makeText(requireContext(),
                wasEditing ? "Reference updated." : "Saved! Find it on your Profile tab.",
                Toast.LENGTH_SHORT).show();
        clearForm();
        if (wasEditing) {
            main().openProfile(); // edits start from Profile, so go back there
        }
    }

    private void copy() {
        Reference ref = readForm();
        if (validate(ref)) {
            UiHelper.copyToClipboard(requireContext(), CitationFormatter.format(ref, false));
        }
    }

    private void clearForm() {
        filling = true;
        for (TextInputLayout til : fields.values()) {
            setText(til, "");
        }
        filling = false;
        setEditMode(0);
        clearErrors();
        updateTypeFields(true);
        updatePreview();
        UiHelper.hideKeyboard(preview);
    }
}
