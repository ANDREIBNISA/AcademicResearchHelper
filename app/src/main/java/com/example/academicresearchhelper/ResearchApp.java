package com.example.academicresearchhelper;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.academicresearchhelper.data.Storage;

/** Runs once when the app starts: applies the dark mode setting before any screen opens. */
public class ResearchApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        boolean dark = new Storage(this).isDarkMode();
        AppCompatDelegate.setDefaultNightMode(
                dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
