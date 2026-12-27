package com.example.moodtracker.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.moodtracker.data.model.BodySensation;
import com.example.moodtracker.data.model.EmotionSetting;
import com.example.moodtracker.data.model.HintSetting;
import com.example.moodtracker.data.model.MoodEntry;

import java.util.List;

@Dao
public interface MoodDao {
    // --- Записи настроения ---
    @Insert
    void insert(MoodEntry entry);

    @Query("SELECT * FROM mood_table ORDER BY date DESC")
    List<MoodEntry> getAllEntries();

    // --- Настройки эмоций ---
    @Insert
    void insertEmotion(EmotionSetting setting);

    @Query("SELECT * FROM emotion_settings")
    List<EmotionSetting> getAllEmotions();

    @Query("SELECT COUNT(*) FROM emotion_settings")
    int getEmotionCount();

    @Update
    void updateEmotion(EmotionSetting setting);

    @Delete
    void deleteEmotion(EmotionSetting setting);

    @Insert
    void insertHint(HintSetting hint);

    @Query("SELECT * FROM hint_settings")
    List<HintSetting> getAllHints();

    @Update
    void updateHint(HintSetting hint);

    @Delete
    void deleteHint(HintSetting hint);

    @Query("SELECT COUNT(*) FROM hint_settings")
    int getHintCount();

    // --- Ощущения в теле ---
    @Insert
    void insertBodySensation(BodySensation sensation);

    @Query("SELECT * FROM body_sensations")
    List<BodySensation> getAllBodySensations();

    @Query("SELECT COUNT(*) FROM body_sensations")
    int getBodySensationCount();

    @Update
    void updateBodySensation(BodySensation sensation);

    @Delete
    void deleteBodySensation(BodySensation sensation);
}