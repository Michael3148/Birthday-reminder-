package com.example.birthdayreminder;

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

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private BirthdayAdapter adapter;
    private List<Birthday> birthdayList;
    private long backPressedTime;
    private Toast backToast;
    private TextView emptyStateText;
    private BirthdayDao birthdayDao;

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
        
        adapter = new BirthdayAdapter(birthdayList, new BirthdayAdapter.OnBirthdayActionListener() {
            @Override
            public void onEdit(Birthday birthday, int position) {
                AddBirthdayBottomSheet bottomSheet = AddBirthdayBottomSheet.newInstance(birthday.getName(), birthday.getDate());
                bottomSheet.setOnBirthdaySavedListener((name, date) -> {
                    birthday.setName(name);
                    birthday.setDate(date);
                    birthdayDao.update(birthday);
                    adapter.notifyItemChanged(position);
                });
                bottomSheet.show(getSupportFragmentManager(), "EditBirthdayBottomSheet");
            }

            @Override
            public void onDelete(int position) {
                Birthday birthday = birthdayList.get(position);
                birthdayDao.delete(birthday);
                birthdayList.remove(position);
                adapter.notifyItemRemoved(position);
                adapter.notifyItemRangeChanged(position, birthdayList.size());
                updateEmptyState();
            }
        });
        recyclerView.setAdapter(adapter);

        emptyStateText = findViewById(R.id.emptyStateText);
        updateEmptyState();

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
                    
                    // Reload to get the generated ID
                    birthdayList.clear();
                    birthdayList.addAll(birthdayDao.getAllBirthdays());
                    adapter.notifyDataSetChanged();
                    updateEmptyState();
                    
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

    private void updateEmptyState() {
        if (birthdayList.isEmpty()) {
            emptyStateText.setVisibility(View.VISIBLE);
        } else {
            emptyStateText.setVisibility(View.GONE);
        }
    }
}