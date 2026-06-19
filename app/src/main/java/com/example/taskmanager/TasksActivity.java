package com.example.taskmanager; // Ensure this matches your package name

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.example.taskmanager.TaskAdapter;
import com.example.taskmanager.Task;

public class TasksActivity extends AppCompatActivity {

    private TextView tvSubjectTitle;
    private RecyclerView rvTasks;
    private EditText etNewTaskTitle;
    private Button btnAddTask;

    private FirebaseFirestore db;

    private TaskAdapter adapter;
    private List<Task> taskList;
    private ListenerRegistration tasksListener;

    private String subjectID;
    private String subjectName;
    private String selectedDeadline = "No Deadline";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        // Get incoming intent extras from Dashboard (MainActivity)
        subjectID = getIntent().getStringExtra("subjectID");
        subjectName = getIntent().getStringExtra("subjectName");

        // Initialize UI components
        tvSubjectTitle = findViewById(R.id.tvActiveSubjectTitle);
        rvTasks = findViewById(R.id.rvTasks);
        etNewTaskTitle = findViewById(R.id.etNewTaskTitle);
        btnAddTask = findViewById(R.id.btnAddTask);

        if (subjectName != null) {
            tvSubjectTitle.setText(subjectName + " Tasks");
        }

        db = FirebaseFirestore.getInstance();
        taskList = new ArrayList<>();

        // Setup RecyclerView


        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(taskList);
        rvTasks.setAdapter(adapter);

        // Click to choose date, then add the task
        btnAddTask.setOnClickListener(v -> showDatePickerDialog());

        // Handle edit click events from the adapter

        adapter.setOnEditClickListener(task -> {
            showEditDialog(task);
        });

        // Start listening for tasks from Firestore
        listenForTasks();
    }

    // Task 5: Add Due Date for tasks using Android's native DatePicker
    private void showDatePickerDialog() {
        String title = etNewTaskTitle.getText().toString().trim();
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Please enter a task title first", Toast.LENGTH_SHORT).show();
            return;
        }

        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            selectedDeadline = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
            addNewTask(title, selectedDeadline);
        }, year, month, day);

        datePickerDialog.setTitle("Select Task Deadline");
        datePickerDialog.show();
    }

    // Core Feature: Add tasks under each subject collection
    private void addNewTask(String title, String deadline) {
        String taskID = db.collection("tasks").document().getId();

        Task newTask = new Task(taskID, subjectID, title, deadline, false);

        db.collection("Tasks").document(taskID).set(newTask)
                .addOnSuccessListener(aVoid -> {
                    etNewTaskTitle.setText("");
                    Toast.makeText(TasksActivity.this, "Task added successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(TasksActivity.this, "Error adding task", Toast.LENGTH_SHORT).show());
    }

    // Task 1: Show all tasks filtered by active Subject ID in real-time
    private void listenForTasks() {
        tasksListener = db.collection("tasks")

                .whereEqualTo("subjectID",subjectID)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    if (value != null) {

                        taskList.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Task task = doc.toObject(Task.class);
                            taskList.add(task);
                        }
                        adapter=new TaskAdapter(taskList);
                        rvTasks.setAdapter(adapter);
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    // Task 3: Edit task title popup dialog
    private void showEditDialog(Task task) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Task Title");

        final EditText input = new EditText(this);
        input.setText(task.getTitle());
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String updatedTitle = input.getText().toString().trim();
            if (!TextUtils.isEmpty(updatedTitle)) {
                db.collection("tasks").document(task.getTaskID())
                        .update("title", updatedTitle);
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tasksListener != null) {
            tasksListener.remove(); // Stop listening to save data/memory when activity closes
        }
    }
}
