package com.example.academicresearchhelper.ui;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.academicresearchhelper.R;
import com.example.academicresearchhelper.data.Resource;
import com.example.academicresearchhelper.data.SampleData;
import com.example.academicresearchhelper.data.Storage;

import java.util.Calendar;
import java.util.Locale;

/** Small helpers shared by several screens, so the same code is not written five times. */
public final class UiHelper {

    public static final String EXTRA_RESOURCE_ID = "resource_id";
    public static final String EXTRA_SUBJECT = "subject";

    private UiHelper() { }

    /**
     * Copies item_resource.xml once for this resource, fills in its text, makes it open
     * the detail page when tapped, and adds it to the parent list.
     */
    public static View addResourceRow(LayoutInflater inflater, ViewGroup parent,
                                      final Resource r, Storage storage) {
        View row = inflater.inflate(R.layout.item_resource, parent, false);
        ((TextView) row.findViewById(R.id.row_type)).setText(r.type);
        styleSubjectTile(row.findViewById(R.id.row_tile), row.findViewById(R.id.row_icon), r.subject);
        ((TextView) row.findViewById(R.id.row_subject)).setText(r.subject);
        ((TextView) row.findViewById(R.id.row_title)).setText(r.title);
        ((TextView) row.findViewById(R.id.row_meta)).setText(r.metaLine() + " · " + r.publisher);
        ((TextView) row.findViewById(R.id.row_description)).setText(r.description);
        row.findViewById(R.id.row_saved).setVisibility(storage.isBookmarked(r.id) ? View.VISIBLE : View.GONE);
        row.setOnClickListener(v -> openResource(v.getContext(), r.id));
        parent.addView(row);
        return row;
    }

    // ===================== Subject symbols =====================

    /** The vector symbol for a subject (res/drawable/ic_subject_*.xml). */
    @DrawableRes
    public static int subjectIcon(String subject) {
        if (SampleData.PROGRAMMING.equals(subject)) return R.drawable.ic_subject_programming;
        if (SampleData.MATHEMATICS.equals(subject)) return R.drawable.ic_subject_math;
        if (SampleData.SCIENCE.equals(subject)) return R.drawable.ic_subject_science;
        if (SampleData.ENGLISH.equals(subject)) return R.drawable.ic_subject_english;
        if (SampleData.RESEARCH.equals(subject)) return R.drawable.ic_subject_research;
        return R.drawable.ic_subject_social;
    }

    /** The tile colour for a subject (res/values/colors.xml). */
    @ColorRes
    public static int subjectColor(String subject) {
        if (SampleData.PROGRAMMING.equals(subject)) return R.color.subject_programming;
        if (SampleData.MATHEMATICS.equals(subject)) return R.color.subject_math;
        if (SampleData.SCIENCE.equals(subject)) return R.color.subject_science;
        if (SampleData.ENGLISH.equals(subject)) return R.color.subject_english;
        if (SampleData.RESEARCH.equals(subject)) return R.color.subject_research;
        return R.color.subject_social;
    }

    /** Puts the right symbol on a tile and paints the tile in the subject's colour. */
    public static void styleSubjectTile(View tile, ImageView icon, String subject) {
        tile.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(tile.getContext(), subjectColor(subject))));
        icon.setImageResource(subjectIcon(subject));
    }

    public static void openResource(Context context, int resourceId) {
        Intent intent = new Intent(context, ResourceDetailActivity.class);
        intent.putExtra(EXTRA_RESOURCE_ID, resourceId);
        context.startActivity(intent);
    }

    /** "Downey, Allen B.; Wilson, Greg" becomes "Allen B. Downey and Greg Wilson". */
    public static String readableAuthors(String authors) {
        String[] people = authors.split(";");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < people.length; i++) {
            String p = people[i].trim();
            String[] parts = p.split(",");
            String name = p;
            if (parts.length >= 2) {
                name = parts[1].trim() + " " + parts[0].trim();
                if (parts.length > 2) {
                    name += " " + parts[2].trim();
                }
            }
            if (i > 0) {
                sb.append(i == people.length - 1 ? " and " : ", ");
            }
            sb.append(name);
        }
        return sb.toString();
    }

    /**
     * The app draws behind the status bar and navigation bar (edge to edge).
     * This adds padding so content is not hidden under them or under the keyboard.
     */
    public static void applyInsets(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
    }

    public static int currentYear() {
        return Calendar.getInstance().get(Calendar.YEAR);
    }

    /** Today as YYYY-MM-DD, e.g. 2026-11-28. */
    public static String todayIso() {
        Calendar c = Calendar.getInstance();
        return String.format(Locale.US, "%04d-%02d-%02d",
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    public static void copyToClipboard(Context context, String text) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("Reference", text));
        Toast.makeText(context, "Copied! Paste it into your paper.", Toast.LENGTH_SHORT).show();
    }

    public static void share(Context context, String text) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, text);
        context.startActivity(Intent.createChooser(send, "Share reference"));
    }

    public static void openLink(Context context, String url) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, "No browser found to open the link.", Toast.LENGTH_SHORT).show();
        }
    }

    public static void hideKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) view.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        view.clearFocus();
    }
}
