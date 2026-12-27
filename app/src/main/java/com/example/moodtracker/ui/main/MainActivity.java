package com.example.moodtracker.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import com.example.moodtracker.data.db.AppDatabase;
import com.example.moodtracker.data.model.EmotionSetting;
import com.example.moodtracker.data.model.MoodEntry;
import com.example.moodtracker.ui.base.BaseDrawerActivity;
import com.example.moodtracker.ui.body.BodyActivity;
import com.example.moodtracker.ui.body.BodySelectionBuffer;
import com.example.moodtracker.ui.hints.HintsActivity;
import com.example.moodtracker.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends BaseDrawerActivity {

    private static final int REQ_VOICE = 200;
    private static final int REQ_BODY = 300;

    private AutoCompleteTextView emotionDropdown;
    private List<EmotionSetting> currentEmotions = new ArrayList<>();
    private EmotionSetting selectedEmotion = null;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_main;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        emotionDropdown = findViewById(R.id.emotionDropdown);
        Button saveButton = findViewById(R.id.saveButton);
        EditText detailsInput = findViewById(R.id.detailsInput);

        ImageButton btnVoiceInput = findViewById(R.id.btnVoiceInput);
        btnVoiceInput.setOnClickListener(v -> {
            Intent voiceIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            voiceIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            voiceIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            voiceIntent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Говорите...");
            try {
                startActivityForResult(voiceIntent, REQ_VOICE);
            } catch (Exception e) {
                Toast.makeText(this, "Голосовой ввод недоступен на этом устройстве", Toast.LENGTH_SHORT).show();
            }
        });

        emotionDropdown.setOnItemClickListener((parent, view, position, id) -> {
            selectedEmotion = currentEmotions.get(position);
        });

        Button btnDontUnderstand = findViewById(R.id.btnDontUnderstand);
        btnDontUnderstand.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HintsActivity.class)));

        Button btnBody = findViewById(R.id.btnBody);
        btnBody.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, BodyActivity.class);
            startActivityForResult(i, REQ_BODY);
        });

        saveButton.setOnClickListener(v -> {
            if (selectedEmotion == null) {
                Toast.makeText(this, "Пожалуйста, выберите эмоцию", Toast.LENGTH_SHORT).show();
                return;
            }

            String details = detailsInput.getText().toString();

            new Thread(() -> {
                AppDatabase db = AppDatabase.getInstance(this);
                MoodEntry entry = new MoodEntry(System.currentTimeMillis(),
                        selectedEmotion.name, selectedEmotion.colorHex, details);
                db.moodDao().insert(entry);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Запись сохранена!", Toast.LENGTH_SHORT).show();
                    detailsInput.setText("");
                    emotionDropdown.setText("");
                    selectedEmotion = null;
                });
            }).start();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<String> picked = BodySelectionBuffer.drain();
        if (!picked.isEmpty()) {
            EditText detailsInput = findViewById(R.id.detailsInput);
            StringBuilder sb = new StringBuilder(detailsInput.getText().toString());
            for (String s : picked) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(s);
            }
            detailsInput.setText(sb.toString());
            detailsInput.setSelection(detailsInput.getText().length());
        }
        loadEmotions();
    }

    private void loadEmotions() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            currentEmotions = db.moodDao().getAllEmotions();

            runOnUiThread(() -> {
                ArrayAdapter<EmotionSetting> adapter = new ArrayAdapter<EmotionSetting>(
                        this, R.layout.item_emotion_dropdown, currentEmotions) {
                    @Override
                    public android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
                        return getCustomView(position, convertView, parent);
                    }

                    @Override
                    public android.view.View getDropDownView(int position, android.view.View convertView, android.view.ViewGroup parent) {
                        return getCustomView(position, convertView, parent);
                    }

                    private android.view.View getCustomView(int position, android.view.View convertView, android.view.ViewGroup parent) {
                        android.view.View view = getLayoutInflater().inflate(R.layout.item_emotion_dropdown, parent, false);
                        EmotionSetting emotion = getItem(position);

                        android.widget.TextView text = view.findViewById(R.id.dropdownText);
                        android.view.View color = view.findViewById(R.id.dropdownColor);

                        if (emotion != null) {
                            text.setText(emotion.name);
                            try {
                                color.setBackgroundColor(android.graphics.Color.parseColor(emotion.colorHex));
                            } catch (Exception e) {
                                color.setBackgroundColor(android.graphics.Color.GRAY);
                            }
                        }
                        return view;
                    }
                };

                emotionDropdown.setAdapter(adapter);
            });
        }).start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_VOICE && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                EditText detailsInput = findViewById(R.id.detailsInput);
                String current = detailsInput.getText().toString();
                String recognized = results.get(0);
                detailsInput.setText(current.isEmpty() ? recognized : current + " " + recognized);
                detailsInput.setSelection(detailsInput.getText().length());
            }
        } else if (requestCode == REQ_BODY && resultCode == RESULT_OK && data != null) {
            String sensation = data.getStringExtra("body_sensation");
            if (sensation != null) {
                EditText detailsInput = findViewById(R.id.detailsInput);
                String current = detailsInput.getText().toString();
                detailsInput.setText(current.isEmpty() ? sensation : current + ", " + sensation);
                detailsInput.setSelection(detailsInput.getText().length());
            }
        }
    }
}