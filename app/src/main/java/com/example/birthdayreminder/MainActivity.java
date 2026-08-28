package com.example.birthdayreminder;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private BirthdayAdapter adapter;
    private List<Birthday> birthdayList;
    private List<Birthday> filteredList;
    private long backPressedTime;
    private Toast backToast;
    private TextView emptyStateText;
    private BirthdayDao birthdayDao;
    private EditText searchEditText;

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

        birthdayDao = AppDatabase.getInstance(this).birthdayDao();
        birthdayList = birthdayDao.getAllBirthdays();
        sortBirthdays();
        filteredList = new ArrayList<>(birthdayList);
        
        adapter = new BirthdayAdapter(filteredList, new BirthdayAdapter.OnBirthdayActionListener() {
            @Override
            public void onEdit(Birthday birthday, int position) {
                AddBirthdayBottomSheet bottomSheet = AddBirthdayBottomSheet.newInstance(birthday.getName(), birthday.getDate());
                bottomSheet.setOnBirthdaySavedListener((name, date) -> {
                    birthday.setName(name);
                    birthday.setDate(date);
                    birthdayDao.update(birthday);
                    refreshData();
                });
                bottomSheet.show(getSupportFragmentManager(), "EditBirthdayBottomSheet");
            }

            @Override
            public void onDelete(int position) {
                Birthday birthday = filteredList.get(position);
                birthdayDao.delete(birthday);
                refreshData();
            }
        });
        recyclerView.setAdapter(adapter);

        emptyStateText = findViewById(R.id.emptyStateText);
        searchEditText = findViewById(R.id.searchEditText);
        updateEmptyState();
        setupSearch();

        requestNotificationPermission();
        BirthdayReminderReceiver.scheduleDailyReminder(this);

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
                    Birthday newBirthday = new Birthday(name, date);
                    birthdayDao.insert(newBirthday);
                    refreshData();
                    
                    // Immediate notification if it's today!
                    if (DateUtils.getDaysUntilBirthday(date) == 0) {
                        Toast.makeText(MainActivity.this, "It's " + name + "'s birthday today! 🎉", Toast.LENGTH_LONG).show();
                    }
                    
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

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filter(String text) {
        filteredList.clear();
        for (Birthday b : birthdayList) {
            if (b.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(b);
            }
        }
        adapter.updateList(filteredList);
        updateEmptyState();
    }

    private void refreshData() {
        birthdayList.clear();
        birthdayList.addAll(birthdayDao.getAllBirthdays());
        sortBirthdays();
        filter(searchEditText.getText().toString());
    }

    private void sortBirthdays() {
        Collections.sort(birthdayList, new Comparator<Birthday>() {
            @Override
            public int compare(Birthday b1, Birthday b2) {
                return Long.compare(DateUtils.getDaysUntilBirthday(b1.getDate()), 
                                   DateUtils.getDaysUntilBirthday(b2.getDate()));
            }
        });
    }

    private void updateEmptyState() {
        if (filteredList.isEmpty()) {
            emptyStateText.setVisibility(View.VISIBLE);
            if (!searchEditText.getText().toString().isEmpty()) {
                emptyStateText.setText("No matching birthdays found");
            } else {
                emptyStateText.setText("No Birthdates saved");
            }
        } else {
            emptyStateText.setVisibility(View.GONE);
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }
}