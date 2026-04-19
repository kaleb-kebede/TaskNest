package com.example.tasknest.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasknest.R;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CalendarDateAdapter extends RecyclerView.Adapter<CalendarDateAdapter.DateHolder> {
    private List<Calendar> dates = new ArrayList<>();
    private Calendar selectedDate;
    private Calendar currentViewMonth;
    private List<Calendar> taskDates = new ArrayList<>();
    private OnDateClickListener listener;

    public interface OnDateClickListener {
        void onDateClick(Calendar date);
    }

    public CalendarDateAdapter(OnDateClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public DateHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.calendar_day_item, parent, false);
        return new DateHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DateHolder holder, int position) {
        Calendar date = dates.get(position);
        int day = date.get(Calendar.DAY_OF_MONTH);
        holder.textViewDayNumber.setText(String.valueOf(day));

        boolean isSelected = isSameDay(date, selectedDate);
        boolean hasTask = hasTaskOnDay(date);
        boolean isCurrentMonth = currentViewMonth != null && date.get(Calendar.MONTH) == currentViewMonth.get(Calendar.MONTH);

        if (isSelected) {
            holder.layoutDaySelection.setBackgroundResource(R.drawable.bg_priority_selector);
            holder.layoutDaySelection.setSelected(true);
            holder.textViewDayNumber.setTextColor(Color.WHITE);
        } else {
            holder.layoutDaySelection.setBackground(null);
            holder.layoutDaySelection.setSelected(false);
            if (!isCurrentMonth) {
                holder.textViewDayNumber.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.cal_day_inactive));
                holder.textViewDayNumber.setAlpha(0.3f);
            } else {
                holder.textViewDayNumber.setTextColor(Color.parseColor("#1D535D"));
                holder.textViewDayNumber.setAlpha(1.0f);
            }
        }

        holder.viewTaskIndicator.setVisibility(hasTask ? View.VISIBLE : View.INVISIBLE);
        if (isSelected) {
            holder.viewTaskIndicator.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        } else {
            holder.viewTaskIndicator.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#DA983E")));
        }

        holder.itemView.setOnClickListener(v -> {
            selectedDate = date;
            notifyDataSetChanged();
            listener.onDateClick(date);
        });
    }

    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        if (cal1 == null || cal2 == null) return false;
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private boolean hasTaskOnDay(Calendar date) {
        for (Calendar taskDate : taskDates) {
            if (isSameDay(date, taskDate)) return true;
        }
        return false;
    }

    @Override
    public int getItemCount() {
        return dates.size();
    }

    public void setDates(List<Calendar> dates, Calendar selectedDate, Calendar currentViewMonth, List<Calendar> taskDates) {
        this.dates = dates;
        this.selectedDate = selectedDate;
        this.currentViewMonth = currentViewMonth;
        this.taskDates = taskDates;
        notifyDataSetChanged();
    }

    class DateHolder extends RecyclerView.ViewHolder {
        TextView textViewDayNumber;
        View layoutDaySelection;
        View viewTaskIndicator;

        public DateHolder(@NonNull View itemView) {
            super(itemView);
            textViewDayNumber = itemView.findViewById(R.id.textViewDayNumber);
            layoutDaySelection = itemView.findViewById(R.id.layoutDaySelection);
            viewTaskIndicator = itemView.findViewById(R.id.viewTaskIndicator);
        }
    }
}
