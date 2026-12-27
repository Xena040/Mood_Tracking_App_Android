package com.example.moodtracker.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "mood_table")
public class MoodEntry {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public long date;       // Время записи (timestamp)
    public String emotion;  // Название эмоции (например, "Радость")
    public String colorHex;       // Цвет для этой эмоции
    public String details;  // Подробный ответ (эмоции и ощущения в теле)

    public MoodEntry(long date, String emotion, String colorHex, String details) {
        this.date = date;
        this.emotion = emotion;
        this.colorHex = colorHex;
        this.details = details;
    }
}