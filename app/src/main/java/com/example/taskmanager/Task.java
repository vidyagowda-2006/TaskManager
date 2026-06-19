package com.example.taskmanager; // Make sure this matches your package name line!

public class Task {
    private String taskID;
    private String subjectID;
    private String title;
    private String deadline;
    private boolean completed;

    // Required empty constructor for Firebase Firestore
    public Task() {}

    public Task(String taskID, String subjectID, String title, String deadline, boolean completed) {
        this.taskID = taskID;
        this.subjectID = subjectID;
        this.title = title;
        this.deadline = deadline;
        this.completed = completed;
    }

    // These are the exact getter and setter methods your TaskAdapter needs:
    public String getTaskID() { return taskID; }
    public void setTaskID(String taskID) { this.taskID = taskID; }

    public String getSubjectID() { return subjectID; }
    public void setSubjectID(String subjectID) { this.subjectID = subjectID; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
