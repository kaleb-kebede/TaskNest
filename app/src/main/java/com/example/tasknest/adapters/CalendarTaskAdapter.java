package com.example.tasknest.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasknest.R;
import com.example.tasknest.models.Task;

import java.util.ArrayList;
import java.util.List;

public class CalendarTaskAdapter extends RecyclerView.Adapter<CalendarTaskAdapter.TaskHolder> {
    private List<Task> tasks = new ArrayList<>();

    @NonNull
    @Override
    public TaskHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.calendar_task_item, parent, false);
        return new TaskHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskHolder holder, int position) {
        Task task = tasks.get(position);
        holder.textViewTaskTitle.setText(task.getTitle());
        holder.textViewCategory.setText(task.getCategory());

        // Extract Hour:Min and AM/PM from "10:45 AM"
        String time = task.getDueTime();
        if (time != null && time.contains(" ")) {
            String[] parts = time.split(" ");
            holder.textViewTimeLarge.setText(parts[0]);
            holder.textViewAMPM.setText(parts[1]);
        }

        // Star rating based on priority
        int stars = 1;
        if ("High".equalsIgnoreCase(task.getPriority())) stars = 3;
        else if ("Medium".equalsIgnoreCase(task.getPriority()) || "Med".equalsIgnoreCase(task.getPriority())) stars = 2;

        holder.star2.setVisibility(stars >= 2 ? View.VISIBLE : View.GONE);
        holder.star3.setVisibility(stars >= 3 ? View.VISIBLE : View.GONE);

        // Styling for "Upcoming" (demo logic)
        if (position == 2) { // Third item in mockup is "Upcoming" 
            holder.layoutTimeIndicator.setBackgroundResource(R.drawable.bg_time_indicator);
            holder.layoutTimeIndicator.setBackgroundTintList(android.content.res.ColorStateList.valueOf(holder.itemView.getContext().getColor(R.color.cal_accent)));
            holder.textViewAMPM.setTextColor(holder.itemView.getContext().getColor(R.color.cal_day_inactive));
            holder.textViewTimeLarge.setTextColor(android.graphics.Color.WHITE);
        } else {
            holder.layoutTimeIndicator.setBackgroundResource(R.drawable.bg_time_indicator);
            holder.layoutTimeIndicator.setBackgroundTintList(null);
            holder.textViewAMPM.setTextColor(holder.itemView.getContext().getColor(R.color.cal_day_inactive));
            holder.textViewTimeLarge.setTextColor(holder.itemView.getContext().getColor(R.color.cal_accent));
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

    public interface OnItemClickListener {
        void onItemClick(Task task);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    class TaskHolder extends RecyclerView.ViewHolder {
        TextView textViewTaskTitle, textViewCategory, textViewAMPM, textViewTimeLarge;
        LinearLayout layoutTimeIndicator;
        ImageView star1, star2, star3;

        public TaskHolder(@NonNull View itemView) {
            super(itemView);
            textViewTaskTitle = itemView.findViewById(R.id.textViewTaskTitle);
            textViewCategory = itemView.findViewById(R.id.textViewCategory);
            textViewAMPM = itemView.findViewById(R.id.textViewAMPM);
            textViewTimeLarge = itemView.findViewById(R.id.textViewTimeLarge);
            layoutTimeIndicator = itemView.findViewById(R.id.layoutTimeIndicator);
            star1 = itemView.findViewById(R.id.star1);
            star2 = itemView.findViewById(R.id.star2);
            star3 = itemView.findViewById(R.id.star3);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(tasks.get(position));
                }
            });
        }
    }
}
