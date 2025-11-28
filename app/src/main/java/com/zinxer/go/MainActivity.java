package com.zinxer.go;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private EditText editTextNote;
    private AppCompatButton btnSave, btnClearAll;
    private CardView resultCardNoteLite;
    private TextView textSavedNotes;
    private SharedPreferences sharedPreferences;
    private static final String PREFS = "notelite_prefs";
    private static final String KEY_NOTES = "notes_set";
    private Set<String> notesSet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextNote = findViewById(R.id.editTextNote);
        btnSave = findViewById(R.id.btnSave);
        btnClearAll = findViewById(R.id.btnClearAll);
        resultCardNoteLite = findViewById(R.id.resultCardNoteLite);
        textSavedNotes = findViewById(R.id.textSavedNotes);

        sharedPreferences = getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        loadNotes();
        updateNotesView();

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveNote();
            }
        });

        btnClearAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmClearAll();
            }
        });
    }

    private void loadNotes() {
        notesSet = sharedPreferences.getStringSet(KEY_NOTES, null);
        if (notesSet == null) {
            notesSet = new HashSet<>();
        } else {
            notesSet = new HashSet<>(notesSet);
        }
    }

    private void saveNote() {
        String note = editTextNote.getText().toString().trim();
        if (note.isEmpty()) {
            Toast.makeText(this, "Cannot save an empty note.", Toast.LENGTH_SHORT).show();
            return;
        }
        notesSet.add(note);
        sharedPreferences.edit().putStringSet(KEY_NOTES, notesSet).apply();
        editTextNote.setText("");
        Toast.makeText(this, "Note saved!", Toast.LENGTH_SHORT).show();
        updateNotesView();
    }

    private void updateNotesView() {
        if (notesSet.isEmpty()) {
            textSavedNotes.setText("Note will appear here.");
        } else {
            StringBuilder sb = new StringBuilder();
            int i = 1;
            for (String note : notesSet) {
                sb.append(i++).append(". ").append(note).append("\n");
            }
            textSavedNotes.setText(sb.toString().trim());
        }
    }

    // Show a confirmation prompt before clearing all notes
    private void confirmClearAll() {
        new AlertDialog.Builder(this)
                .setTitle("Clear All Notes")
                .setMessage("Are you sure you want to permanently clear all saved notes?")
                .setPositiveButton("OK", (dialog, which) -> {
                    notesSet.clear();
                    sharedPreferences.edit().remove(KEY_NOTES).apply();
                    Toast.makeText(this, "All notes cleared!", Toast.LENGTH_SHORT).show();
                    updateNotesView();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}