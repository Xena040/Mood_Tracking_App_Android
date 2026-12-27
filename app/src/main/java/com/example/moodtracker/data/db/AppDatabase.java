package com.example.moodtracker.data.db;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

import com.example.moodtracker.data.dao.MoodDao;
import com.example.moodtracker.data.model.BodySensation;
import com.example.moodtracker.data.model.EmotionSetting;
import com.example.moodtracker.data.model.HintSetting;
import com.example.moodtracker.data.model.MoodEntry;

@Database(entities = {MoodEntry.class, EmotionSetting.class, HintSetting.class, BodySensation.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract MoodDao moodDao();

    private static AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "mood_database")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}