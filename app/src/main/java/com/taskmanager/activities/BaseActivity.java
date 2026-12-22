package com.taskmanager.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.taskmanager.models.AppSettings;
import com.taskmanager.services.SettingsService;
import com.taskmanager.utils.Constants;

public class BaseActivity extends AppCompatActivity {

    protected SettingsService settingsService;
    protected AppSettings currentSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize settings service
        settingsService = SettingsService.getInstance(this);
        currentSettings = settingsService.getSettings();

    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        // Android 15+ draws edge-to-edge: keep content clear of the status and navigation bars
        android.view.View content = findViewById(android.R.id.content);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(content, (v, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(
                    androidx.core.view.WindowInsetsCompat.Type.systemBars()
                            | androidx.core.view.WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        androidx.core.view.ViewCompat.requestApplyInsets(content);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload settings in case they changed
        currentSettings = settingsService.getSettings();
        getWindow().setStatusBarColor(getBackgroundColor());
    }

    protected void applyTheme() {
        // This method can be overridden in child activities for custom theme application
        // The main theme colors are applied through the toolbar and background
    }

    protected int getPrimaryColor() {
        switch (currentSettings.getThemeIndex()) {
            case AppSettings.THEME_TEAL:
                return Constants.TEAL_PRIMARY;
            case AppSettings.THEME_SUNSET:
                return Constants.SUNSET_PRIMARY;
            default:
                return Constants.CLASSIC_PRIMARY;
        }
    }

    protected int getSecondaryColor() {
        switch (currentSettings.getThemeIndex()) {
            case AppSettings.THEME_TEAL:
                return Constants.TEAL_SECONDARY;
            case AppSettings.THEME_SUNSET:
                return Constants.SUNSET_SECONDARY;
            default:
                return Constants.CLASSIC_SECONDARY;
        }
    }

    protected int getBackgroundColor() {
        switch (currentSettings.getThemeIndex()) {
            case AppSettings.THEME_TEAL:
                return Constants.TEAL_BACKGROUND;
            case AppSettings.THEME_SUNSET:
                return Constants.SUNSET_BACKGROUND;
            default:
                return Constants.CLASSIC_BACKGROUND;
        }
    }
}