package com.taskmanager.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.taskmanager.models.Note;
import com.taskmanager.services.NoteService;
import com.taskmanager.services.SoundService;
import com.taskmanager.utils.Constants;

public class AddEditNoteActivity extends BaseActivity {

    private Toolbar toolbar;
    private LinearLayout rootLayout;
    private EditText etNoteText, etTag;
    private Button btnSave;

    private NoteService noteService;
    private SoundService soundService;

    private boolean isEditMode = false;
    private Note currentNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getResId("activity_add_edit_note", "layout"));

        initServices();
        initViews();
        setupToolbar();
        applyTheme();
        loadNoteData();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyTheme();
    }

    private void initServices() {
        noteService = NoteService.getInstance(this);
        soundService = SoundService.getInstance(this);
    }

    private void initViews() {
        toolbar = findViewById(getResId("toolbar", "id"));
        rootLayout = findViewById(getResId("root_layout", "id"));
        etNoteText = findViewById(getResId("et_note_text", "id"));
        etTag = findViewById(getResId("et_tag", "id"));
        btnSave = findViewById(getResId("btn_save", "id"));
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(isEditMode ? getString(com.taskmanager.R.string.edit_note) : getString(com.taskmanager.R.string.add_note));
        }
    }

    @Override
    protected void applyTheme() {
        int backgroundColor = getBackgroundColor();
        int primaryColor = getPrimaryColor();
        int secondaryColor = getSecondaryColor();

        // Apply background color
        if (rootLayout != null) {
            rootLayout.setBackgroundColor(backgroundColor);
        }

        // Apply toolbar color
        if (toolbar != null) {
            toolbar.setBackgroundColor(getBackgroundColor());
            toolbar.setTitleTextColor(0xFF111827);
        }

        // Apply button color
        if (btnSave != null) {
            com.taskmanager.utils.UiUtils.rounded(btnSave, primaryColor, 14);
            btnSave.setTextColor(0xFFFFFFFF); // White text
        }
    }

    private void loadNoteData() {
        if (getIntent().hasExtra(Constants.KEY_NOTE)) {
            isEditMode = true;
            currentNote = (Note) getIntent().getSerializableExtra(Constants.KEY_NOTE);

            if (currentNote != null) {
                etNoteText.setText(currentNote.getNoteText());
                etTag.setText(currentNote.getTag());

                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(getString(com.taskmanager.R.string.edit_note));
                }
            }
        } else {
            currentNote = new Note();
        }
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> {
            soundService.playButtonSound();
            saveNote();
        });
    }

    private void saveNote() {
        String noteText = etNoteText.getText().toString().trim();
        String tag = etTag.getText().toString().trim();

        if (noteText.isEmpty()) {
            Toast.makeText(this, getString(com.taskmanager.R.string.error_empty_note), Toast.LENGTH_SHORT).show();
            etNoteText.requestFocus();
            return;
        }

        currentNote.setNoteText(noteText);
        currentNote.setTag(tag);

        if (isEditMode) {
            noteService.updateNote(currentNote);
            Toast.makeText(this, getString(com.taskmanager.R.string.note_updated), Toast.LENGTH_SHORT).show();
        } else {
            noteService.addNote(currentNote);
            Toast.makeText(this, getString(com.taskmanager.R.string.note_added), Toast.LENGTH_SHORT).show();
        }

        finish();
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