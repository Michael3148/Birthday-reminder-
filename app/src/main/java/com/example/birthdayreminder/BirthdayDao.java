package com.example.birthdayreminder;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BirthdayDao {
    @Query("SELECT * FROM birthdays")
    List<Birthday> getAllBirthdays();

    @Insert
    void insert(Birthday birthday);

    @Update
    void update(Birthday birthday);

    @Delete
    void delete(Birthday birthday);
}