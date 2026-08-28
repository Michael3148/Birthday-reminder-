package com.example.birthdayreminder;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class BirthdayDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_birthday_detail);

        String name = getIntent().getStringExtra("name");
        String date = getIntent().getStringExtra("date");

        TextView nameView = findViewById(R.id.detailName);
        TextView dateView = findViewById(R.id.detailDate);
        TextView countdownView = findViewById(R.id.detailCountdown);
        ImageButton backButton = findViewById(R.id.backButton);

        nameView.setText(name);
        dateView.setText(DateUtils.getFormattedDate(date));
        
        long daysLeft = DateUtils.getDaysUntilBirthday(date);
        if (daysLeft == 0) {
            countdownView.setText("Today! 🎉");
        } else {
            countdownView.setText(daysLeft + " Days");
        }

        backButton.setOnClickListener(v -> finish());
    }
}