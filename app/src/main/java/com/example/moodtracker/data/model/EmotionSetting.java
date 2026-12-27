package com.example.moodtracker.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "emotion_settings")
public class EmotionSetting {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String colorHex;

    public EmotionSetting(String name, String colorHex) {
        this.name = name;
        this.colorHex = colorHex;
    }

    @Override
    public String toString() {
        return name;
    }
}