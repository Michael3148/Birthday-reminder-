package com.example.birthdayreminder;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class BirthdayDetailActivity extends AppCompatActivity {

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnable;
    private TextView countdownView;
    private long targetTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_birthday_detail);

        String name = getIntent().getStringExtra("name");
        String date = getIntent().getStringExtra("date");

        TextView nameView = findViewById(R.id.detailName);
        TextView dateView = findViewById(R.id.detailDate);
        countdownView = findViewById(R.id.detailCountdown);
        ImageButton backButton = findViewById(R.id.backButton);

        nameView.setText(name);
        dateView.setText(DateUtils.getFormattedDate(date));
        
        targetTime = DateUtils.getNextBirthdayMillis(date);
        startCountdown();

        backButton.setOnClickListener(v -> finish());
    }

    private void startCountdown() {
        runnable = new Runnable() {
            @Override
            public void run() {
                long now = System.currentTimeMillis();
                long diff = targetTime - now;

                if (diff <= 0) {
                    // Check if it's actually today
                    if (DateUtils.getDaysUntilBirthday(getIntent().getStringExtra("date")) == 0) {
                        countdownView.setText("Today! 🎉");
                        countdownView.setTextSize(40); 
                    } else {
                        // Move to next year if birthday passed today
                        targetTime = DateUtils.getNextBirthdayMillis(getIntent().getStringExtra("date"));
                        handler.postDelayed(this, 1000);
                        return;
                    }
                    handler.removeCallbacks(this);
                } else {
                    long days = diff / (24 * 60 * 60 * 1000);
                    long hours = (diff / (60 * 60 * 1000)) % 24;
                    long minutes = (diff / (60 * 1000)) % 60;
                    long seconds = (diff / 1000) % 60;

                    String time = String.format(Locale.US, "%dD / %02dH / %02dM / %02dS left", 
                        days, hours, minutes, seconds);
                    countdownView.setText(time);
                    countdownView.setTextSize(24); 
                    handler.postDelayed(this, 1000);
                }
            }
        };
        handler.post(runnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }
}