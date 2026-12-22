package com.taskmanager.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.taskmanager.models.AppSettings;
import com.taskmanager.services.SettingsService;
import com.taskmanager.services.SoundService;
import com.taskmanager.utils.Constants;

public class SettingsActivity extends BaseActivity {

    private Toolbar toolbar;
    private LinearLayout rootLayout;
    private CardView cardClassic, cardTeal, cardSunset;
    private ImageView ivClassicCheck, ivTealCheck, ivSunsetCheck;
    private Switch switchSound;

    private SettingsService settingsService;
    private SoundService soundService;
    private AppSettings currentSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getResId("activity_settings", "layout"));

        initServices();
        initViews();
        setupToolbar();
        loadSettings();
        setupListeners();
    }

    private void initServices() {
        settingsService = SettingsService.getInstance(this);
        soundService = SoundService.getInstance(this);
    }

    private void initViews() {
        toolbar = findViewById(getResId("toolbar", "id"));
        rootLayout = findViewById(getResId("root_layout", "id"));

        cardClassic = findViewById(getResId("card_classic", "id"));
        cardTeal = findViewById(getResId("card_teal", "id"));
        cardSunset = findViewById(getResId("card_sunset", "id"));

        ivClassicCheck = findViewById(getResId("iv_classic_check", "id"));
        ivTealCheck = findViewById(getResId("iv_teal_check", "id"));
        ivSunsetCheck = findViewById(getResId("iv_sunset_check", "id"));

        switchSound = findViewById(getResId("switch_sound", "id"));
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(com.taskmanager.R.string.settings));
        }
    }

    private void loadSettings() {
        currentSettings = settingsService.getSettings();

        // Update theme selection
        updateThemeSelection(currentSettings.getThemeIndex());

        // Update sound switch
        switchSound.setChecked(currentSettings.isSoundEnabled());

        // Apply current theme
        applyTheme(currentSettings.getThemeIndex());
    }

    private void setupListeners() {
        cardClassic.setOnClickListener(v -> {
            soundService.playButtonSound();
            selectTheme(AppSettings.THEME_CLASSIC);
        });

        cardTeal.setOnClickListener(v -> {
            soundService.playButtonSound();
            selectTheme(AppSettings.THEME_TEAL);
        });

        cardSunset.setOnClickListener(v -> {
            soundService.playButtonSound();
            selectTheme(AppSettings.THEME_SUNSET);
        });

        switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                soundService.playButtonSound();
            }
            currentSettings.setSoundEnabled(isChecked);
            settingsService.updateSettings(currentSettings);
            Toast.makeText(this, getString(com.taskmanager.R.string.settings_saved), Toast.LENGTH_SHORT).show();
        });
    }

    private void selectTheme(int themeIndex) {
        currentSettings.setThemeIndex(themeIndex);
        settingsService.updateSettings(currentSettings);
        updateThemeSelection(themeIndex);
        applyTheme(themeIndex);
        Toast.makeText(this, getString(com.taskmanager.R.string.settings_saved), Toast.LENGTH_SHORT).show();
    }

    private void updateThemeSelection(int themeIndex) {
        ivClassicCheck.setVisibility(themeIndex == AppSettings.THEME_CLASSIC ?
                android.view.View.VISIBLE : android.view.View.INVISIBLE);
        ivTealCheck.setVisibility(themeIndex == AppSettings.THEME_TEAL ?
                android.view.View.VISIBLE : android.view.View.INVISIBLE);
        ivSunsetCheck.setVisibility(themeIndex == AppSettings.THEME_SUNSET ?
                android.view.View.VISIBLE : android.view.View.INVISIBLE);
    }

    private void applyTheme(int themeIndex) {
        int backgroundColor = getBackgroundColor();
        int primaryColor = getPrimaryColor();

        toolbar.setBackgroundColor(getBackgroundColor());
            toolbar.setTitleTextColor(0xFF111827);
        rootLayout.setBackgroundColor(backgroundColor);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private int getResId(String name, String type) {
        return getResources().getIdentifier(name, type, getPackageName());
    }
}