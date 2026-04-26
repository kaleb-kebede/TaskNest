package com.example.tasknest.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasknest.R;
import com.example.tasknest.models.Task;

import java.util.ArrayList;
import java.util.List;

public class AllTaskAdapter extends RecyclerView.Adapter<AllTaskAdapter.TaskHolder> {

    private List<Task> tasks = new ArrayList<>();
    private OnItemClickListener listener;
    private OnCheckToggleListener checkToggleListener;

    @NonNull
    @Override
    public TaskHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.all_task_item, parent, false);
        return new TaskHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskHolder holder, int position) {
        Task task = tasks.get(position);

        // Title
        holder.textViewTaskTitle.setText(task.getTitle());

        // Category tag
        String category = task.getCategory() != null ? task.getCategory().toUpperCase() : "GENERAL";
        holder.textViewTag1.setText(category);

        // Due time
        String timeLabel = task.isCompleted()
                ? "✓ Completed"
                : (task.getDueTime() != null ? "Due " + task.getDueTime() : "");
        holder.textViewTime.setText(timeLabel);

        // Completion state
        applyCompletionState(holder, task.isCompleted());

        // Priority badge + accent strip + card background
        applyPriorityAndCategory(holder, task.getPriority(), category);

        // CRITICAL secondary badge
        boolean showCritical = "High".equals(task.getPriority())
                && "WORK".equals(category) && !task.isCompleted();
        holder.textViewTag2.setVisibility(showCritical ? View.VISIBLE : View.GONE);

        // Checkbox toggle
        holder.frameCheckbox.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && checkToggleListener != null) {
                checkToggleListener.onCheckToggle(tasks.get(pos));
            }
        });

        // Card tap → edit
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onItemClick(tasks.get(pos));
            }
        });
    }

    private void applyCompletionState(TaskHolder holder, boolean completed) {
        if (completed) {
            holder.imgCheckCircle.setImageResource(R.drawable.bg_check_circle_done);
            holder.imgCheckMark.setVisibility(View.VISIBLE);
            holder.textViewTaskTitle.setPaintFlags(
                    holder.textViewTaskTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textViewTaskTitle.setAlpha(0.45f);
            holder.itemView.setAlpha(0.7f);
            holder.textViewPriorityBadge.setVisibility(View.GONE);
        } else {
            holder.imgCheckCircle.setImageResource(R.drawable.bg_check_circle_empty);
            holder.imgCheckMark.setVisibility(View.GONE);
            holder.textViewTaskTitle.setPaintFlags(
                    holder.textViewTaskTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textViewTaskTitle.setAlpha(1f);
            holder.itemView.setAlpha(1f);
            holder.textViewPriorityBadge.setVisibility(View.VISIBLE);
        }
    }

    private void applyPriorityAndCategory(TaskHolder holder, String priority, String category) {
        // ── Accent strip color ───────────────────────────────
        if ("High".equals(priority)) {
            holder.viewAccentStrip.setBackgroundResource(R.drawable.bg_accent_strip_amber);
        } else {
            holder.viewAccentStrip.setBackgroundResource(R.drawable.bg_accent_strip_teal);
        }

        // ── Priority badge ───────────────────────────────────
        if (priority == null) priority = "Low";
        switch (priority.trim()) {
            case "High":
                holder.textViewPriorityBadge.setBackgroundResource(R.drawable.bg_priority_high);
                holder.textViewPriorityBadge.setTextColor(0xFFDA983E);
                holder.textViewPriorityBadge.setText("HIGH");
                break;
            case "Medium":
                holder.textViewPriorityBadge.setBackgroundResource(R.drawable.bg_priority_medium);
                holder.textViewPriorityBadge.setTextColor(0xFF1A5B69);
                holder.textViewPriorityBadge.setText("MEDIUM");
                break;
            default:
                holder.textViewPriorityBadge.setBackgroundResource(R.drawable.bg_priority_low);
                holder.textViewPriorityBadge.setTextColor(0xFF888888);
                holder.textViewPriorityBadge.setText("LOW");
                break;
        }

        // ── Card background + category chip color ────────────
        switch (category) {
            case "WORK":
                holder.layoutTaskItem.setBackgroundResource(R.drawable.bg_task_card_work);
                holder.textViewTag1.setBackgroundResource(R.drawable.bg_cat_chip_teal);
                holder.textViewTag1.setTextColor(0xFF1A5B69);
                break;
            case "FINANCE":
                holder.layoutTaskItem.setBackgroundResource(R.drawable.bg_task_card_finance);
                holder.textViewTag1.setBackgroundResource(R.drawable.bg_cat_chip_amber);
                holder.textViewTag1.setTextColor(0xFFB07030);
                break;
            case "SHOPPING":
            case "PERSONAL":
                holder.layoutTaskItem.setBackgroundResource(R.drawable.bg_task_card_personal);
                holder.textViewTag1.setBackgroundResource(R.drawable.bg_cat_chip_teal);
                holder.textViewTag1.setTextColor(0xFF1A5B69);
                break;
            default:
                holder.layoutTaskItem.setBackgroundResource(R.drawable.bg_task_card);
                holder.textViewTag1.setBackgroundResource(R.drawable.chip_background);
                holder.textViewTag1.setTextColor(0xFF666666);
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
        View layoutTaskItem;
        View viewAccentStrip;
        TextView textViewTaskTitle;
        TextView textViewTag1;
        TextView textViewTag2;
        TextView textViewTime;
        TextView textViewPriorityBadge;
        FrameLayout frameCheckbox;
        ImageView imgCheckCircle;
        ImageView imgCheckMark;

        public TaskHolder(@NonNull View itemView) {
            super(itemView);
            layoutTaskItem       = itemView.findViewById(R.id.layoutTaskItem);
            viewAccentStrip      = itemView.findViewById(R.id.viewAccentStrip);
            textViewTaskTitle    = itemView.findViewById(R.id.textViewTaskTitle);
            textViewTag1         = itemView.findViewById(R.id.textViewTag1);
            textViewTag2         = itemView.findViewById(R.id.textViewTag2);
            textViewTime         = itemView.findViewById(R.id.textViewTime);
            textViewPriorityBadge= itemView.findViewById(R.id.textViewPriorityBadge);
            frameCheckbox        = itemView.findViewById(R.id.frameCheckbox);
            imgCheckCircle       = itemView.findViewById(R.id.imgCheckCircle);
            imgCheckMark         = itemView.findViewById(R.id.imgCheckMark);
        }
    }
}
