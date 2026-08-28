package com.example.birthdayreminder;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Birthday.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract BirthdayDao birthdayDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "birthday_database")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries() // Note: For simplicity in this example, but usually you should use Background Threads
                    .build();
        }
        return instance;
    }
}