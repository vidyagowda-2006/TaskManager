package com.example.taskmanager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;
import com.example.taskmanager.R;

    public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

        private List<Task> taskList;
        private FirebaseFirestore db = FirebaseFirestore.getInstance();

        public TaskAdapter(List<Task> taskList) {
            this.taskList = taskList;
        }

        @NonNull
        @Override
        public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);

            return new TaskViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
            Task task = taskList.get(position);

            // 1. Show all tasks details (Task 1 & Task 5)
            holder.tvTitle.setText(task.getTitle());
            holder.tvDeadline.setText("Due: " + task.getDeadline());

            // Prevent listener conflict while setting status
            holder.cbStatus.setOnCheckedChangeListener(null);
            holder.cbStatus.setChecked(task.isCompleted());

            // 4. Mark task as completed (Task 4)
            holder.cbStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                task.setCompleted(isChecked);
                db.collection("tasks").document(task.getTaskID())
                        .update("completed", isChecked);
            });

            // 2. Delete a task on long click (Task 2)
            holder.itemView.setOnLongClickListener(v -> {
                db.collection("tasks").document(task.getTaskID()).delete();
                return true;
            });

            // 3. Edit a task on normal click (Task 3)
            holder.itemView.setOnClickListener(v -> {
                // Trigger an edit dialog or action here
                if (editListener != null) {
                    editListener.onEditClick(task);
                }
            });
        }

        @Override
        public int getItemCount() {
            return taskList.size();
        }

        public static class TaskViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvDeadline;
            CheckBox cbStatus;

            public TaskViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvTaskTitle);
                tvDeadline = itemView.findViewById(R.id.tvTaskDeadline);
                cbStatus = itemView.findViewById(R.id.cbTaskStatus);
            }
        }

        // Interface for handling edit click events back in the Activity
        private OnEditClickListener editListener;
        public interface OnEditClickListener { void onEditClick(Task task); }
        public void setOnEditClickListener(OnEditClickListener listener) { this.editListener = listener; }
    }


