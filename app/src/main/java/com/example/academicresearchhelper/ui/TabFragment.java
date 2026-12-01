package com.example.academicresearchhelper.ui;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.academicresearchhelper.data.Storage;

/**
 * Base class for the five tabs. The tabs are kept alive and only hidden/shown,
 * so typed text is not lost. refresh() runs every time a tab becomes visible,
 * so lists always show the latest bookmarks and references.
 */
public abstract class TabFragment extends Fragment {

    protected Storage storage;

    public TabFragment(int layoutId) {
        super(layoutId);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        storage = new Storage(context);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isHidden()) {
            refresh();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && getView() != null) {
            refresh();
        }
    }

    /** Re-reads saved data and updates what is on screen. */
    protected abstract void refresh();

    protected MainActivity main() {
        return (MainActivity) requireActivity();
    }
}
