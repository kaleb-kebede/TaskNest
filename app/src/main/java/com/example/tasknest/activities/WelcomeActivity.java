package com.example.tasknest.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.example.tasknest.R;
import com.example.tasknest.adapters.OnboardingAdapter;
import com.example.tasknest.models.OnboardingItem;
import java.util.ArrayList;
import java.util.List;

public class WelcomeActivity extends AppCompatActivity {

    private ViewPager2 onboardingViewPager;
    private LinearLayout layoutDots;
    private OnboardingAdapter onboardingAdapter;
    private LinearLayout buttonGetStarted;
    private TextView[] dots;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("TaskNestPrefs", MODE_PRIVATE);
        boolean isFirstTime = prefs.getBoolean("is_first_time", true);

        if (!isFirstTime) {
            // Not the first time, skip to MainActivity
            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_welcome);

        layoutDots = findViewById(R.id.layoutDots);
        buttonGetStarted = findViewById(R.id.buttonGetStarted);
        
        setupOnboardingItems();
        
        buttonGetStarted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Mark as no longer first time
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("is_first_time", false);
                editor.apply();

                // Navigate to MainActivity
                Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
                startActivity(intent);
                
                // Finish WelcomeActivity so the user can't navigate back to it
                finish();
                
                // Add a smooth transition animation
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });
    }

    private void setupOnboardingItems() {
        List<OnboardingItem> onboardingItems = new ArrayList<>();
        onboardingItems.add(new OnboardingItem(
                R.drawable.ic_focus,
                "TaskNest",
                "Mindful architecture for your daily tasks."
        ));
        onboardingItems.add(new OnboardingItem(
                R.drawable.ic_tasks_custom,
                "Organize Intelligently",
                "Split your pending and completed tasks efficiently."
        ));
        onboardingItems.add(new OnboardingItem(
                R.drawable.ic_streak,
                "Build Habits",
                "Track your daily streaks and stay consistently productive."
        ));

        onboardingAdapter = new OnboardingAdapter(onboardingItems);
        onboardingViewPager = findViewById(R.id.onboardingViewPager);
        onboardingViewPager.setAdapter(onboardingAdapter);
        
        setupIndicatorDots();
        setCurrentIndicator(0);

        onboardingViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                setCurrentIndicator(position);
                
                if (position == onboardingAdapter.getItemCount() - 1) {
                    buttonGetStarted.setVisibility(View.VISIBLE);
                    buttonGetStarted.setAlpha(0f);
                    buttonGetStarted.animate().alpha(1f).setDuration(300).start();
                } else {
                    buttonGetStarted.setVisibility(View.INVISIBLE);
                }
            }
        });
    }

    private void setupIndicatorDots() {
        dots = new TextView[onboardingAdapter.getItemCount()];
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(8, 0, 8, 0);
        
        for (int i = 0; i < dots.length; i++) {
            dots[i] = new TextView(this);
            dots[i].setText(Html.fromHtml("&#8226;"));
            dots[i].setTextSize(35);
            dots[i].setTextColor(getResources().getColor(android.R.color.darker_gray));
            layoutDots.addView(dots[i], params);
        }
    }

    private void setCurrentIndicator(int index) {
        int childCount = layoutDots.getChildCount();
        for (int i = 0; i < childCount; i++) {
            TextView textView = (TextView) layoutDots.getChildAt(i);
            if (i == index) {
                textView.setTextColor(0xFFFFFFFF); // White
            } else {
                textView.setTextColor(getResources().getColor(android.R.color.darker_gray));
            }
        }
    }
}
