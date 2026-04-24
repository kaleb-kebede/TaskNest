package com.example.tasknest.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasknest.R;
import com.example.tasknest.models.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskHolder> {
    private List<Task> tasks = new ArrayList<>();
    private OnItemClickListener listener;
    private OnCheckToggleListener checkToggleListener;

    @NonNull
    @Override
    public TaskHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.task_item, parent, false);
        return new TaskHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskHolder holder, int position) {
        Task currentTask = tasks.get(position);

        // Title
        holder.textViewTitle.setText(currentTask.getTitle());

        // Completion state
        applyCompletionState(holder, currentTask.isCompleted());

        // Priority badge
        applyPriorityBadge(holder, currentTask.getPriority());

        // Category
        holder.textViewCategory.setText(currentTask.getCategory() != null
                ? currentTask.getCategory().toUpperCase() : "GENERAL");

        // Due time
        String timeText = currentTask.getDueTime() != null
                ? "⏰  " + currentTask.getDueTime() : "";
        holder.textViewTime.setText(timeText);

        // Checkbox toggle
        holder.frameCheckbox.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && checkToggleListener != null) {
                checkToggleListener.onCheckToggle(tasks.get(pos));
            }
        });

        // Card click → edit
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (listener != null && pos != RecyclerView.NO_POSITION) {
                listener.onItemClick(tasks.get(pos));
            }
        });
    }

    private void applyCompletionState(TaskHolder holder, boolean completed) {
        if (completed) {
            holder.imgCheckCircle.setImageResource(R.drawable.bg_check_circle_done);
            holder.imgCheckMark.setVisibility(View.VISIBLE);
            holder.textViewTitle.setPaintFlags(
                    holder.textViewTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textViewTitle.setAlpha(0.5f);
            holder.itemView.setAlpha(0.65f);
        } else {
            holder.imgCheckCircle.setImageResource(R.drawable.bg_check_circle_empty);
            holder.imgCheckMark.setVisibility(View.GONE);
            holder.textViewTitle.setPaintFlags(
                    holder.textViewTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textViewTitle.setAlpha(1f);
            holder.itemView.setAlpha(1f);
        }
    }

    private void applyPriorityBadge(TaskHolder holder, String priority) {
        if (priority == null) priority = "Low";
        switch (priority.trim()) {
            case "High":
                holder.textViewPriority.setBackgroundResource(R.drawable.bg_priority_high);
                holder.textViewPriority.setTextColor(0xFFDA983E); // amber
                holder.textViewPriority.setText("● HIGH");
                break;
            case "Medium":
                holder.textViewPriority.setBackgroundResource(R.drawable.bg_priority_medium);
                holder.textViewPriority.setTextColor(0xFF1A5B69); // teal
                holder.textViewPriority.setText("● MEDIUM");
                break;
            default:
                holder.textViewPriority.setBackgroundResource(R.drawable.bg_priority_low);
                holder.textViewPriority.setTextColor(0xFF888888); // grey
                holder.textViewPriority.setText("● LOW");
                break;
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        notifyDataSetChanged();
    }

    public List<Task> getTasks() {
        return tasks;
    }

    // ── Listeners ──────────────────────────────────────────────
    public interface OnItemClickListener {
        void onItemClick(Task task);
    }

    public interface OnCheckToggleListener {
        void onCheckToggle(Task task);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setOnCheckToggleListener(OnCheckToggleListener listener) {
        this.checkToggleListener = listener;
    }

    // ── ViewHolder ─────────────────────────────────────────────
    static class TaskHolder extends RecyclerView.ViewHolder {
        TextView textViewTitle;
        TextView textViewCategory;
        TextView textViewPriority;
        TextView textViewTime;
        FrameLayout frameCheckbox;
        ImageView imgCheckCircle;
        ImageView imgCheckMark;

        public TaskHolder(@NonNull View itemView) {
            super(itemView);
            textViewTitle    = itemView.findViewById(R.id.textViewTitle);
            textViewCategory = itemView.findViewById(R.id.textViewCategory);
            textViewPriority = itemView.findViewById(R.id.textViewPriority);
            textViewTime     = itemView.findViewById(R.id.textViewTime);
            frameCheckbox    = itemView.findViewById(R.id.frameCheckbox);
            imgCheckCircle   = itemView.findViewById(R.id.imgCheckCircle);
            imgCheckMark     = itemView.findViewById(R.id.imgCheckMark);
        }
    }
}
