package com.example.guardiannewsfinalproject;

import android.os.Bundle;

/**
 * Displays information about the Guardian News application and its developer.
 */
public class AboutActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupBaseLayout(R.layout.activity_about, getString(R.string.menu_about));
    }

    @Override
    protected String getHelpMessage() {
        return getString(R.string.help_about);
    }
}