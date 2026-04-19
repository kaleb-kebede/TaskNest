package com.example.tasknest.adapters;

import android.content.res.ColorStateList;
import android.graphics.Color;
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
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Task task);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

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

        String time = task.getDueTime();
        if (time != null && time.contains(" ")) {
            String[] parts = time.split(" ");
            holder.textViewTimeLarge.setText(parts[0]);
            holder.textViewAMPM.setText(parts[1]);
        }

        int stars = 1;
        if ("High".equalsIgnoreCase(task.getPriority())) stars = 3;
        else if ("Medium".equalsIgnoreCase(task.getPriority()) || "Med".equalsIgnoreCase(task.getPriority())) stars = 2;

        holder.star2.setVisibility(stars >= 2 ? View.VISIBLE : View.GONE);
        holder.star3.setVisibility(stars >= 3 ? View.VISIBLE : View.GONE);

        // Mindful Architect Styling: Highlight the first item as "Active/Now"
        if (position == 0) {
            holder.layoutTimeIndicator.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DA983E")));
            holder.textViewAMPM.setTextColor(Color.WHITE);
            holder.textViewTimeLarge.setTextColor(Color.WHITE);
        } else {
            holder.layoutTimeIndicator.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            holder.textViewAMPM.setTextColor(Color.parseColor("#B0C4C7"));
            holder.textViewTimeLarge.setTextColor(Color.parseColor("#1D535D"));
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
