package com.taskmanager.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.taskmanager.adapters.NoteAdapter;
import com.taskmanager.models.Note;
import com.taskmanager.services.NoteService;
import com.taskmanager.services.SoundService;
import com.taskmanager.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class NotesActivity extends BaseActivity implements NoteAdapter.OnNoteListener {

    private Toolbar toolbar;
    private LinearLayout rootLayout;
    private RecyclerView recyclerView;
    private NoteAdapter noteAdapter;
    private FloatingActionButton fabAdd;
    private EditText etSearch;
    private TextView tvEmpty;
    private ImageView ivEmpty;

    private NoteService noteService;
    private SoundService soundService;

    private List<Note> allNotes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getResId("activity_notes", "layout"));

        initServices();
        initViews();
        setupToolbar();
        applyTheme();
        setupRecyclerView();
        setupSearch();
        loadNotes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyTheme();
        loadNotes();
    }

    private void initServices() {
        noteService = NoteService.getInstance(this);
        soundService = SoundService.getInstance(this);
    }

    private void initViews() {
        toolbar = findViewById(getResId("toolbar", "id"));
        rootLayout = findViewById(getResId("root_layout", "id"));
        recyclerView = findViewById(getResId("recycler_view", "id"));
        fabAdd = findViewById(getResId("fab_add", "id"));
        etSearch = findViewById(getResId("et_search", "id"));
        tvEmpty = findViewById(getResId("tv_empty", "id"));
        ivEmpty = findViewById(getResId("iv_empty", "id"));

        fabAdd.setOnClickListener(v -> {
            soundService.playButtonSound();
            Intent intent = new Intent(NotesActivity.this, AddEditNoteActivity.class);
            startActivity(intent);
        });
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(com.taskmanager.R.string.notes));
        }
    }

    @Override
    protected void applyTheme() {
        int backgroundColor = getBackgroundColor();
        int primaryColor = getPrimaryColor();
        int secondaryColor = getSecondaryColor();

        // Apply background color to root layout
        if (rootLayout != null) {
            rootLayout.setBackgroundColor(backgroundColor);
        }

        // Apply toolbar color
        if (toolbar != null) {
            toolbar.setBackgroundColor(getBackgroundColor());
            toolbar.setTitleTextColor(0xFF111827);
        }

        // Apply FAB color
        if (fabAdd != null) {
            fabAdd.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
            fabAdd.setRippleColor(ColorStateList.valueOf(secondaryColor));
        }

        // Apply search bar styling
        if (etSearch != null) {
            etSearch.setHintTextColor(adjustColorAlpha(Constants.TEXT_SECONDARY, 0.7f));
        }

        // Update adapter with new theme colors
        if (noteAdapter != null) {
            noteAdapter.updateThemeColors(primaryColor, secondaryColor, backgroundColor);
        }
    }

    private int adjustColorAlpha(int color, float factor) {
        int alpha = Math.round(android.graphics.Color.alpha(color) * factor);
        int red = android.graphics.Color.red(color);
        int green = android.graphics.Color.green(color);
        int blue = android.graphics.Color.blue(color);
        return android.graphics.Color.argb(alpha, red, green, blue);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.StaggeredGridLayoutManager(2, androidx.recyclerview.widget.StaggeredGridLayoutManager.VERTICAL));
        allNotes = new ArrayList<>();
        noteAdapter = new NoteAdapter(this, allNotes, this, getPrimaryColor(), getSecondaryColor(), getBackgroundColor());
        recyclerView.setAdapter(noteAdapter);
        com.taskmanager.utils.UiUtils.pressable(fabAdd);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchNotes(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadNotes() {
        allNotes = noteService.getAllNotes();
        updateUI();
    }

    private void searchNotes(String query) {
        if (query.isEmpty()) {
            loadNotes();
        } else {
            allNotes = noteService.searchNotes(query);
            updateUI();
        }
    }

    private void updateUI() {
        noteAdapter.updateNotes(allNotes);

        if (allNotes.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
            ivEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText(etSearch.getText().toString().isEmpty() ?
                    getString(com.taskmanager.R.string.no_notes) : getString(com.taskmanager.R.string.no_search_results));
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
            ivEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public void onNoteClick(Note note) {
        soundService.playButtonSound();
        Intent intent = new Intent(NotesActivity.this, AddEditNoteActivity.class);
        intent.putExtra(Constants.KEY_NOTE, note);
        intent.putExtra(Constants.KEY_IS_EDIT, true);
        startActivity(intent);
    }

    @Override
    public void onNoteLongClick(Note note) {
        soundService.playButtonSound();
        showDeleteDialog(note);
    }

    private void showDeleteDialog(Note note) {
        new AlertDialog.Builder(this)
                .setTitle(getString(com.taskmanager.R.string.delete_note_title))
                .setMessage(getString(com.taskmanager.R.string.delete_note_message))
                .setPositiveButton(getString(com.taskmanager.R.string.delete), (dialog, which) -> {
                    soundService.playButtonSound();
                    noteService.deleteNote(note.getId());
                    Toast.makeText(this, getString(com.taskmanager.R.string.note_deleted), Toast.LENGTH_SHORT).show();
                    loadNotes();
                })
                .setNegativeButton(getString(com.taskmanager.R.string.cancel), null)
                .show();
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