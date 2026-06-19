package com.example.taskmanager;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    // 1. All layout variables must be declared right here at the top!
    EditText etTask;
    Button btnAddTask;
    RecyclerView rvTasks;

    FirebaseFirestore db;
    TaskAdapter adapter;
    List<Task> taskList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
        setContentView(R.layout.activity_main);

        // 2. Link your Java objects to your activity_main.xml IDs perfectly
        etTask = findViewById(R.id.etNewTaskTitle);
        btnAddTask = findViewById(R.id.btnAddTask);
        rvTasks = findViewById(R.id.rvTasks);

        db = FirebaseFirestore.getInstance();

        // 3. Initialize your array lists and data adapter structure safely
        taskList = new ArrayList<>();
        adapter = new TaskAdapter(taskList);

        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        rvTasks.setAdapter(adapter);

        // 4. Start the background real-time data sync loop from your database
        db.collection("tasks")
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    if (value != null) {
                        taskList.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Task taskObj = doc.toObject(Task.class);
                            taskList.add(taskObj);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });

        // 5. The action button listener panel configured to save data safely
        btnAddTask.setOnClickListener(v -> {

            String task = etTask.getText().toString().trim();

            if (TextUtils.isEmpty(task)) {
                Toast.makeText(MainActivity.this,
                        "Enter a task",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> taskMap = new HashMap<>();
            String uniqueTaskId = db.collection("tasks").document().getId();

            taskMap.put("taskID", uniqueTaskId);
            taskMap.put("subjectID", "subject1");
            taskMap.put("title", task);
            taskMap.put("deadline", "Tomorrow");
            taskMap.put("completed", false);

            db.collection("tasks")
                    .document(uniqueTaskId)
                    .set(taskMap)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(MainActivity.this,
                                "Task Added Successfully",
                                Toast.LENGTH_SHORT).show();

                        etTask.setText("");
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(MainActivity.this,
                                "Failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    });
        });
    }
}
