package com.example.quantumnotes;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements NotesAdapter.OnNoteDeleteListener {

    private RecyclerView recyclerView;
    private NotesAdapter adapter;
    private List<Note> noteList;
    private static final String PREFS_NAME = "QuantumNotesPrefs";
    private static final String KEY_NOTES = "notes_list";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        FloatingActionButton fab = findViewById(R.id.fab);

        noteList = new ArrayList<>();
        adapter = new NotesAdapter();
        adapter.setNotes(noteList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadNotes();

        fab.setOnClickListener(v -> showAddNoteDialog());

        adapter.setOnNoteDeleteListener(this);
    }

    private void showAddNoteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("New Quantum Note");

        View view = getLayoutInflater().inflate(R.layout.dialog_add_note, null);
        EditText inputTitle = view.findViewById(R.id.etTitle);
        EditText inputDesc = view.findViewById(R.id.etDesc);

        builder.setView(view);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String title = inputTitle.getText().toString();
            String desc = inputDesc.getText().toString();
            if (!title.isEmpty() && !desc.isEmpty()) {
                Note newNote = new Note(title, desc);
                noteList.add(newNote);
                adapter.notifyItemInserted(noteList.size() - 1);
                saveNotes();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    @Override
    public void onDeleteNote(int position) {
        noteList.remove(position);
        adapter.notifyItemRemoved(position);
        saveNotes();
    }

    private void saveNotes() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        JSONArray jsonArray = new JSONArray();

        for (int i = 0; i < noteList.size(); i++) {
            JSONObject noteObject = new JSONObject();
            try {
                noteObject.put("title", noteList.get(i).getTitle());
                noteObject.put("description", noteList.get(i).getDescription());
                jsonArray.put(noteObject);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        editor.putString(KEY_NOTES, jsonArray.toString());
        editor.apply();
    }

    private void loadNotes() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String jsonStr = sharedPreferences.getString(KEY_NOTES, null);

        if (jsonStr != null) {
            try {
                JSONArray jsonArray = new JSONArray(jsonStr);
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject noteObject = jsonArray.getJSONObject(i);
                    String title = noteObject.getString("title");
                    String description = noteObject.getString("description");
                    noteList.add(new Note(title, description));
                }
                adapter.notifyDataSetChanged();
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }
}