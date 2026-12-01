package com.example.academicresearchhelper.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.academicresearchhelper.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * The main window. It holds the bottom bar and swaps between the five tabs.
 * Other screens call openSearch / openCiteForResource / openCiteForReference to jump to a tab.
 */
public class MainActivity extends AppCompatActivity {

    /** Sent by the resource page's Cite button. */
    public static final String EXTRA_CITE_RESOURCE = "cite_resource_id";

    private static final int[] TABS = {
            R.id.nav_home, R.id.nav_library, R.id.nav_search, R.id.nav_cite, R.id.nav_profile
    };

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_nav);
        setUpInsets(findViewById(R.id.main_root));

        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });

        if (savedInstanceState == null) {
            showTab(R.id.nav_home);
        }
        // (If the screen was rebuilt, e.g. after switching dark mode, Android restores the tabs itself.)

        // Back button: from any tab go to Home first, then leave the app.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (bottomNav.getSelectedItemId() != R.id.nav_home) {
                    bottomNav.setSelectedItemId(R.id.nav_home);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                    setEnabled(true);
                }
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent); // handled in onResume, when it is safe to switch tabs
    }

    @Override
    protected void onResume() {
        super.onResume();
        handleIntent(getIntent());
    }

    private void handleIntent(Intent intent) {
        int resourceId = intent.getIntExtra(EXTRA_CITE_RESOURCE, -1);
        if (resourceId > 0) {
            intent.removeExtra(EXTRA_CITE_RESOURCE); // only handle it once
            openCiteForResource(resourceId);
        }
    }

    // ===================== Switching tabs =====================

    /** Shows one tab and hides the others. Each tab is created the first time it is needed. */
    private void showTab(int tabId) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction t = fm.beginTransaction();
        for (int id : TABS) {
            Fragment f = fm.findFragmentByTag(tag(id));
            if (id == tabId) {
                if (f == null) {
                    t.add(R.id.fragment_container, createTab(id), tag(id));
                } else {
                    t.show(f);
                }
            } else if (f != null) {
                t.hide(f);
            }
        }
        t.commitNow();
    }

    private Fragment createTab(int tabId) {
        if (tabId == R.id.nav_library) return new LibraryFragment();
        if (tabId == R.id.nav_search) return new SearchFragment();
        if (tabId == R.id.nav_cite) return new CiteFragment();
        if (tabId == R.id.nav_profile) return new ProfileFragment();
        return new HomeFragment();
    }

    private String tag(int tabId) {
        return "tab_" + tabId;
    }

    /** Selects a tab in the bottom bar and returns its fragment. */
    private Fragment selectTab(int tabId) {
        bottomNav.setSelectedItemId(tabId); // highlights the icon (and usually calls showTab)
        showTab(tabId);                     // make sure, even if the tab was already selected
        return getSupportFragmentManager().findFragmentByTag(tag(tabId));
    }

    // ===================== Jumps from other screens =====================

    public void openSearch(String query) {
        ((SearchFragment) selectTab(R.id.nav_search)).setQuery(query);
    }

    public void openCiteForResource(int resourceId) {
        ((CiteFragment) selectTab(R.id.nav_cite)).loadResource(resourceId);
    }

    public void openCiteForReference(long referenceId) {
        ((CiteFragment) selectTab(R.id.nav_cite)).loadReference(referenceId);
    }

    public void openProfile() {
        selectTab(R.id.nav_profile);
    }

    public View getBottomNav() {
        return bottomNav;
    }

    /**
     * Keeps content out from under the status bar. The bottom bar gets the navigation-bar
     * space, and it hides while the keyboard is open so the keyboard has room.
     */
    private void setUpInsets(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            boolean keyboardOpen = insets.isVisible(WindowInsetsCompat.Type.ime());
            int imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            v.setPadding(bars.left, bars.top, bars.right, keyboardOpen ? imeBottom : 0);
            bottomNav.setVisibility(keyboardOpen ? View.GONE : View.VISIBLE);
            bottomNav.setPadding(0, 0, 0, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
