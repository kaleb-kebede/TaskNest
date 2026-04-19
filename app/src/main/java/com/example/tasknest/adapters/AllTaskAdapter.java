package com.example.tasknest.adapters;

import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasknest.R;
import com.example.tasknest.models.Task;

import java.util.ArrayList;
import java.util.List;

public class AllTaskAdapter extends RecyclerView.Adapter<AllTaskAdapter.TaskHolder> {
    private List<Task> tasks = new ArrayList<>();

    @NonNull
    @Override
    public TaskHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.all_task_item, parent, false);
        return new TaskHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskHolder holder, int position) {
        Task currentTask = tasks.get(position);

        holder.textViewTaskTitle.setText(currentTask.getTitle());
        String category = currentTask.getCategory() != null ? currentTask.getCategory().toUpperCase() : "";
        holder.textViewTag1.setText(category);

        if (currentTask.isCompleted()) {
            // Completed task uses a circular check icon
            holder.imageViewCheck.setBackground(null);
            holder.imageViewCheck.setImageResource(R.drawable.ic_task_completed);
            ViewGroup.LayoutParams params = holder.imageViewCheck.getLayoutParams();
            params.width = (int) (32 * holder.itemView.getContext().getResources().getDisplayMetrics().density);
            params.height = (int) (32 * holder.itemView.getContext().getResources().getDisplayMetrics().density);
            holder.imageViewCheck.setLayoutParams(params);
            
            holder.textViewTaskTitle.setPaintFlags(holder.textViewTaskTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textViewTaskTitle.setAlpha(0.4f);
            holder.textViewTime.setText("Completed " + currentTask.getDueTime());
            holder.textViewPriorityBadge.setVisibility(View.GONE);
            holder.layoutPriority.setVisibility(View.GONE);
        } else {
            // Pending task uses the tall pill outline
            holder.imageViewCheck.setImageResource(0);
            holder.imageViewCheck.setBackgroundResource(R.drawable.bg_check_pill);
            ViewGroup.LayoutParams params = holder.imageViewCheck.getLayoutParams();
            params.width = (int) (10 * holder.itemView.getContext().getResources().getDisplayMetrics().density);
            params.height = (int) (32 * holder.itemView.getContext().getResources().getDisplayMetrics().density);
            holder.imageViewCheck.setLayoutParams(params);

            holder.textViewTaskTitle.setPaintFlags(holder.textViewTaskTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.textViewTaskTitle.setAlpha(1.0f);
            holder.textViewTime.setText("Due " + currentTask.getDueTime());
            holder.textViewPriorityBadge.setVisibility(View.VISIBLE);
            holder.layoutPriority.setVisibility(View.VISIBLE);
            holder.textViewPriorityBadge.setText("Priority: " + currentTask.getPriority());
        }

        // Apply colors and secondary tag based on some mock data matching the UI
        holder.textViewTag2.setVisibility(View.GONE);
        int ctxColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.task_bg_default);
        int tagBgColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.tag_bg_work);
        int tagTextColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.tag_text_work);

        if ("WORK".equals(category)) {
            ctxColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.task_bg_work);
            tagBgColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.tag_bg_work);
            tagTextColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.tag_text_work);
            if ("High".equals(currentTask.getPriority()) && !currentTask.isCompleted()) {
                holder.textViewTag2.setVisibility(View.VISIBLE);
                holder.textViewTag2.setText("CRITICAL");
            }
        } else if ("FINANCE".equals(category)) {
            ctxColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.task_bg_finance);
            tagBgColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.tag_bg_finance);
            tagTextColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.tag_text_finance);
        } else if ("SHOPPING".equals(category)) {
            ctxColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.task_bg_shopping);
            tagBgColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.tag_bg_shopping);
            tagTextColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.tag_text_shopping);
        }

        holder.layoutTaskItem.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ctxColor));
        holder.textViewTag1.setBackgroundTintList(android.content.res.ColorStateList.valueOf(tagBgColor));
        holder.textViewTag1.setTextColor(tagTextColor);
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        notifyDataSetChanged();
    }

    public interface OnItemClickListener {
        void onItemClick(Task task);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    class TaskHolder extends RecyclerView.ViewHolder {
        LinearLayout layoutTaskItem;
        ImageView imageViewCheck;
        TextView textViewTaskTitle;
        TextView textViewTag1;
        TextView textViewTag2;
        TextView textViewTime;
        TextView textViewPriorityBadge;
        LinearLayout layoutPriority;

        public TaskHolder(@NonNull View itemView) {
            super(itemView);
            layoutTaskItem = itemView.findViewById(R.id.layoutTaskItem);
            imageViewCheck = itemView.findViewById(R.id.imageViewCheck);
            textViewTaskTitle = itemView.findViewById(R.id.textViewTaskTitle);
            textViewTag1 = itemView.findViewById(R.id.textViewTag1);
            textViewTag2 = itemView.findViewById(R.id.textViewTag2);
            textViewTime = itemView.findViewById(R.id.textViewTime);
            textViewPriorityBadge = itemView.findViewById(R.id.textViewPriorityBadge);
            layoutPriority = itemView.findViewById(R.id.layoutPriority);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(tasks.get(position));
                }
            });
        }
    }
}
