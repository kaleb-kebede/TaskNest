package com.example.tasknest.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String title;
    private String description;
    private long dueDate;
    private String dueTime; // E.g., "11:00 AM"
    private String priority;
    private String category; // E.g., "INTERNAL", "INVOICES"
    private boolean isCompleted;

    public Task(String title, String description, long dueDate, String dueTime, String priority, String category, boolean isCompleted) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.dueTime = dueTime;
        this.priority = priority;
        this.category = category;
        this.isCompleted = isCompleted;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public long getDueDate() { return dueDate; }
    public String getDueTime() { return dueTime; }
    public String getPriority() { return priority; }
    public String getCategory() { return category; }
    public boolean isCompleted() { return isCompleted; }
    
    public void setCompleted(boolean completed) { isCompleted = completed; }
}
