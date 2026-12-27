package com.example.moodtracker.ui.emotions;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import com.example.moodtracker.R;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.moodtracker.data.db.AppDatabase;
import com.example.moodtracker.data.model.EmotionSetting;
import com.example.moodtracker.ui.base.BaseDrawerActivity;

import java.util.ArrayList;
import java.util.List;

public class EmotionsActivity extends BaseDrawerActivity {

    @Override
    protected int getLayoutId() {
        return R.layout.activity_emotions;
    }

    private RecyclerView recyclerView;
    private EmotionAdapter adapter;
    private List<EmotionSetting> emotionList = new ArrayList<>();
    private AppDatabase db;
    private int currentEditingColor = Color.parseColor("#FCCAE4");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = AppDatabase.getInstance(this);
        recyclerView = findViewById(R.id.emotionsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        new androidx.recyclerview.widget.ItemTouchHelper(new androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback(0, androidx.recyclerview.widget.ItemTouchHelper.LEFT | androidx.recyclerview.widget.ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                EmotionSetting deletedEmotion = emotionList.get(position);

                new Thread(() -> {
                    db.moodDao().deleteEmotion(deletedEmotion);
                    runOnUiThread(() -> loadEmotions());
                }).start();
            }
        }).attachToRecyclerView(recyclerView);

        Button btnAdd = findViewById(R.id.btnAddEmotion);
        btnAdd.setOnClickListener(v -> showEditDialog(null, null));

        loadEmotions();

        String prefill = getIntent().getStringExtra("prefill_name");
        if (prefill != null && !prefill.isEmpty()) {
            showEditDialog(null, prefill);
        }
    }

    private void loadEmotions() {
        new Thread(() -> {
            emotionList = db.moodDao().getAllEmotions();
            runOnUiThread(() -> {
                adapter = new EmotionAdapter(emotionList, emotion -> showEditDialog(emotion, null));
                recyclerView.setAdapter(adapter);
            });
        }).start();
    }

    private void showEditDialog(EmotionSetting existingEmotion, String prefillName) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(existingEmotion == null ? "Новая эмоция" : "Редактировать эмоцию");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText nameInput = new EditText(this);
        nameInput.setHint("Название эмоции");
        nameInput.setInputType(InputType.TYPE_CLASS_TEXT);

        if (existingEmotion != null) {
            nameInput.setText(existingEmotion.name);
            try {
                currentEditingColor = Color.parseColor(existingEmotion.colorHex);
            } catch (Exception ignored) {}
        } else {
            currentEditingColor = Color.parseColor("#FCCAE4");
            if (prefillName != null) {
                nameInput.setText(prefillName);
            }
        }

        layout.addView(nameInput);

        final View colorView = new View(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(100, 100);
        params.setMargins(0, 30, 0, 30);
        colorView.setLayoutParams(params);
        colorView.setBackgroundColor(currentEditingColor);

        colorView.setOnClickListener(v -> {
            yuku.ambilwarna.AmbilWarnaDialog dialog = new yuku.ambilwarna.AmbilWarnaDialog(this, currentEditingColor, new yuku.ambilwarna.AmbilWarnaDialog.OnAmbilWarnaListener() {
                @Override
                public void onOk(yuku.ambilwarna.AmbilWarnaDialog dialog, int color) {
                    currentEditingColor = color;
                    colorView.setBackgroundColor(currentEditingColor);
                }

                @Override
                public void onCancel(yuku.ambilwarna.AmbilWarnaDialog dialog) {
                }
            });
            dialog.show();
        });

        layout.addView(colorView);
        builder.setView(layout);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String name = nameInput.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Введите название", Toast.LENGTH_SHORT).show();
                return;
            }

            String hexColor = String.format("#%06X", (0xFFFFFF & currentEditingColor));

            new Thread(() -> {
                if (existingEmotion == null) {
                    db.moodDao().insertEmotion(new EmotionSetting(name, hexColor));
                } else {
                    existingEmotion.name = name;
                    existingEmotion.colorHex = hexColor;
                    db.moodDao().updateEmotion(existingEmotion);
                }

                runOnUiThread(() -> {
                    Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show();
                    loadEmotions();
                });
            }).start();
        });

        builder.setNegativeButton("Отмена", null);
        builder.show();
    }
}