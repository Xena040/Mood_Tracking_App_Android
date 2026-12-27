package com.example.moodtracker.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "body_sensations")
public class BodySensation {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String text;

    public BodySensation(String text) {
        this.text = text;
    }

    @Override
    public String toString() {
        return text;
    }
}