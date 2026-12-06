package com.ebookfrenzy.reminderviewer;

import android.content.ContentUris;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ebookfrenzy.reminderviewer.databinding.ActivityMainBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // The only things this app knows about Student's Reminder:
    // its content URI and its column names (slide 23)
    private static final Uri TASKS_URI =
            Uri.parse("content://com.ebookfrenzy.studentsreminder.provider/tasks");

    private ActivityMainBinding binding;
    private int firstTaskId = -1;   // id of the first task from the last reload

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("MMM d", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.reloadButton.setOnClickListener(view -> reload());
        binding.addSampleButton.setOnClickListener(view -> addSample());
        binding.deleteFirstButton.setOnClickListener(view -> deleteFirst());

        reload();
    }

    private void reload() {
        Cursor cursor = getContentResolver().query(TASKS_URI, null, null, null, null);
        firstTaskId = -1;

        if (cursor == null) {
            binding.taskList.setText(R.string.not_found);
            return;
        }

        StringBuilder sb = new StringBuilder();
        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            String course = cursor.getString(cursor.getColumnIndexOrThrow("course"));
            long dueDate = cursor.getLong(cursor.getColumnIndexOrThrow("dueDate"));
            String priority = cursor.getString(cursor.getColumnIndexOrThrow("priority"));

            if (firstTaskId == -1) {
                firstTaskId = id;
            }

            sb.append(getString(R.string.task_entry, name, course,
                    dateFormat.format(new Date(dueDate)), priority));
        }
        cursor.close();

        if (sb.length() == 0) {
            binding.taskList.setText(R.string.no_tasks);   // 4a: empty result
        } else {
            binding.taskList.setText(sb);
        }
    }

    private void addSample() {
        long threeDays = 3L * 24 * 60 * 60 * 1000;

        ContentValues values = new ContentValues();
        values.put("name", "Sample from Viewer");
        values.put("course", "VIEW 1000");
        values.put("dueDate", System.currentTimeMillis() + threeDays);
        values.put("priority", "High");
        getContentResolver().insert(TASKS_URI, values);

        reload();
    }

    private void deleteFirst() {
        if (firstTaskId == -1) {
            Toast.makeText(this, R.string.nothing_to_delete, Toast.LENGTH_SHORT).show();
            return;
        }

        Uri taskUri = ContentUris.withAppendedId(TASKS_URI, firstTaskId);
        getContentResolver().delete(taskUri, null, null);

        reload();
    }
}