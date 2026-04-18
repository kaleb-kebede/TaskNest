package com.example.tasknest.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tasknest.R;

public class AddEditTaskActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);
        setTitle("Add/Edit Task");
    }
}
