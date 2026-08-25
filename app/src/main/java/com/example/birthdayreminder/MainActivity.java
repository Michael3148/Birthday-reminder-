package com.example.birthdayreminder;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private BirthdayAdapter adapter;
    private List<Birthday> birthdayList;
    private long backPressedTime;
    private Toast backToast;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);

        FloatingActionButton addBirthdayButton;
        addBirthdayButton = findViewById(R.id.addBirthdayButton);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        birthdayList = new ArrayList<>();
        adapter = new BirthdayAdapter(birthdayList);
        recyclerView.setAdapter(adapter);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        addBirthdayButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (birthdayList.size() >= 100) {
                    addBirthdayButton.setVisibility(View.GONE);
                    TextView warningText = findViewById(R.id.limitWarningText);
                    warningText.setVisibility(View.VISIBLE);
                    return;
                }
                AddBirthdayBottomSheet bottomSheet = new AddBirthdayBottomSheet();
                bottomSheet.setOnBirthdaySavedListener((name, date) -> {
                    birthdayList.add(new Birthday(name, date));
                    adapter.notifyItemInserted(birthdayList.size() - 1);
                    
                    // Also hide button immediately if we just hit the 100 limit
                    if (birthdayList.size() >= 100) {
                        addBirthdayButton.setVisibility(View.GONE);
                        findViewById(R.id.limitWarningText).setVisibility(View.VISIBLE);
                    }
                });
                bottomSheet.show(getSupportFragmentManager(), "AddBirthdayBottomSheet");
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (backPressedTime + 2000 > System.currentTimeMillis()) {
                    if (backToast != null) {
                        backToast.cancel();
                    }
                    finish();
                } else {
                    backToast = Toast.makeText(MainActivity.this, "Press back again to exit", Toast.LENGTH_SHORT);
                    backToast.show();
                    backPressedTime = System.currentTimeMillis();
                }
            }
        });
    }
}