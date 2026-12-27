package com.example.moodtracker.ui.hints;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.example.moodtracker.R;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.moodtracker.data.db.AppDatabase;
import com.example.moodtracker.data.model.EmotionSetting;
import com.example.moodtracker.data.model.HintSetting;
import com.example.moodtracker.ui.base.BaseDrawerActivity;
import com.example.moodtracker.ui.emotions.EmotionsActivity;

import java.util.ArrayList;
import java.util.List;

public class HintsActivity extends BaseDrawerActivity {

    private RecyclerView recyclerView;
    private HintAdapter adapter;
    private final List<HintSetting> hints = new ArrayList<>();
    private AppDatabase db;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_hints;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = AppDatabase.getInstance(this);
        recyclerView = findViewById(R.id.hintsRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(
                new androidx.recyclerview.widget.DividerItemDecoration(
                        this, androidx.recyclerview.widget.DividerItemDecoration.VERTICAL));

        new androidx.recyclerview.widget.ItemTouchHelper(
                new androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback(
                        0,
                        androidx.recyclerview.widget.ItemTouchHelper.LEFT | androidx.recyclerview.widget.ItemTouchHelper.RIGHT) {
                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView,
                                          @NonNull RecyclerView.ViewHolder viewHolder,
                                          @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                        int position = viewHolder.getAdapterPosition();
                        if (position == RecyclerView.NO_POSITION) return;
                        HintSetting toDelete = hints.get(position);
                        new Thread(() -> {
                            db.moodDao().deleteHint(toDelete);
                            runOnUiThread(HintsActivity.this::loadHints);
                        }).start();
                    }
                }).attachToRecyclerView(recyclerView);

        Button btnAdd = findViewById(R.id.btnAddHint);

        adapter = new HintAdapter(hints,
                position -> showEditDialog(hints.get(position)),
                position -> {
                    HintSetting toDelete = hints.get(position);
                    new Thread(() -> {
                        db.moodDao().deleteHint(toDelete);
                        runOnUiThread(this::loadHints);
                    }).start();
                },
                position -> {
                    String emotionName = hints.get(position).text;
                    new Thread(() -> {
                        List<EmotionSetting> existing = db.moodDao().getAllEmotions();
                        EmotionSetting match = null;
                        for (EmotionSetting e : existing) {
                            if (e.name.equalsIgnoreCase(emotionName)) {
                                match = e;
                                break;
                            }
                        }
                        final EmotionSetting finalMatch = match;
                        runOnUiThread(() -> {
                            if (finalMatch != null) {
                                Toast.makeText(this,
                                        "Вы уже персонализировали эту эмоцию и можете выбрать её в выпадающем списке",
                                        Toast.LENGTH_LONG).show();
                            } else {
                                Intent i = new Intent(HintsActivity.this, EmotionsActivity.class);
                                i.putExtra("prefill_name", emotionName);
                                startActivity(i);
                            }
                        });
                    }).start();
                });
        recyclerView.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> showEditDialog(null));

        loadHints();
    }

    private void loadHints() {
        new Thread(() -> {
            if (db.moodDao().getHintCount() == 0) {
                insertDefaultHints();
            }
            List<HintSetting> loaded = db.moodDao().getAllHints();
            runOnUiThread(() -> {
                hints.clear();
                hints.addAll(loaded);
                adapter.notifyDataSetChanged();
            });
        }).start();
    }

    private void insertDefaultHints() {
        // ГНЕВ
        db.moodDao().insertHint(new HintSetting("Бешенство"));
        db.moodDao().insertHint(new HintSetting("Ярость"));
        db.moodDao().insertHint(new HintSetting("Ненависть"));
        db.moodDao().insertHint(new HintSetting("Истерия"));
        db.moodDao().insertHint(new HintSetting("Злость"));
        db.moodDao().insertHint(new HintSetting("Раздражение"));
        db.moodDao().insertHint(new HintSetting("Презрение"));
        db.moodDao().insertHint(new HintSetting("Негодование"));
        db.moodDao().insertHint(new HintSetting("Обида"));
        db.moodDao().insertHint(new HintSetting("Ревность"));
        db.moodDao().insertHint(new HintSetting("Уязвлённость"));
        db.moodDao().insertHint(new HintSetting("Досада"));
        db.moodDao().insertHint(new HintSetting("Зависть"));
        db.moodDao().insertHint(new HintSetting("Въедливость"));
        db.moodDao().insertHint(new HintSetting("Возмущение"));
        db.moodDao().insertHint(new HintSetting("Отвращение"));

        // СТРАХ
        db.moodDao().insertHint(new HintSetting("Ужас"));
        db.moodDao().insertHint(new HintSetting("Отчаяние"));
        db.moodDao().insertHint(new HintSetting("Испуг"));
        db.moodDao().insertHint(new HintSetting("Оцепенение"));
        db.moodDao().insertHint(new HintSetting("Подозрение"));
        db.moodDao().insertHint(new HintSetting("Тревога"));
        db.moodDao().insertHint(new HintSetting("Ошарашенность"));
        db.moodDao().insertHint(new HintSetting("Беспокойство"));
        db.moodDao().insertHint(new HintSetting("Боязнь"));
        db.moodDao().insertHint(new HintSetting("Унижение"));
        db.moodDao().insertHint(new HintSetting("Замешательство"));
        db.moodDao().insertHint(new HintSetting("Растерянность"));
        db.moodDao().insertHint(new HintSetting("Вина, стыд"));
        db.moodDao().insertHint(new HintSetting("Сомнение"));
        db.moodDao().insertHint(new HintSetting("Застенчивость"));
        db.moodDao().insertHint(new HintSetting("Опасение"));
        db.moodDao().insertHint(new HintSetting("Смущение"));
        db.moodDao().insertHint(new HintSetting("Сломленность"));
        db.moodDao().insertHint(new HintSetting("Подвох"));
        db.moodDao().insertHint(new HintSetting("Надменность"));

        // ГРУСТЬ
        db.moodDao().insertHint(new HintSetting("Горечь"));
        db.moodDao().insertHint(new HintSetting("Тоска"));
        db.moodDao().insertHint(new HintSetting("Скорбь"));
        db.moodDao().insertHint(new HintSetting("Лень"));
        db.moodDao().insertHint(new HintSetting("Жалость"));
        db.moodDao().insertHint(new HintSetting("Отрешённость"));
        db.moodDao().insertHint(new HintSetting("Отчаяние"));
        db.moodDao().insertHint(new HintSetting("Беспомощность"));
        db.moodDao().insertHint(new HintSetting("Душевная боль"));
        db.moodDao().insertHint(new HintSetting("Безнадёжность"));
        db.moodDao().insertHint(new HintSetting("Отчуждённость"));
        db.moodDao().insertHint(new HintSetting("Разочарование"));
        db.moodDao().insertHint(new HintSetting("Потрясение"));
        db.moodDao().insertHint(new HintSetting("Сожаление"));
        db.moodDao().insertHint(new HintSetting("Скука"));
        db.moodDao().insertHint(new HintSetting("Безысходность"));
        db.moodDao().insertHint(new HintSetting("Печаль"));
        db.moodDao().insertHint(new HintSetting("Загнанность"));

        // РАДОСТЬ
        db.moodDao().insertHint(new HintSetting("Счастье"));
        db.moodDao().insertHint(new HintSetting("Восторг"));
        db.moodDao().insertHint(new HintSetting("Ликование"));
        db.moodDao().insertHint(new HintSetting("Приподнятость"));
        db.moodDao().insertHint(new HintSetting("Оживление"));
        db.moodDao().insertHint(new HintSetting("Умиротворение"));
        db.moodDao().insertHint(new HintSetting("Увлечение"));
        db.moodDao().insertHint(new HintSetting("Интерес"));
        db.moodDao().insertHint(new HintSetting("Забота"));
        db.moodDao().insertHint(new HintSetting("Ожидание"));
        db.moodDao().insertHint(new HintSetting("Возбуждение"));
        db.moodDao().insertHint(new HintSetting("Предвкушение"));
        db.moodDao().insertHint(new HintSetting("Надежда"));
        db.moodDao().insertHint(new HintSetting("Любопытство"));
        db.moodDao().insertHint(new HintSetting("Освобождение"));
        db.moodDao().insertHint(new HintSetting("Принятие"));
        db.moodDao().insertHint(new HintSetting("Нетерпение"));
        db.moodDao().insertHint(new HintSetting("Вера"));
        db.moodDao().insertHint(new HintSetting("Изумление"));

        // ЛЮБОВЬ
        db.moodDao().insertHint(new HintSetting("Нежность"));
        db.moodDao().insertHint(new HintSetting("Теплота"));
        db.moodDao().insertHint(new HintSetting("Сочувствие"));
        db.moodDao().insertHint(new HintSetting("Блаженство"));
        db.moodDao().insertHint(new HintSetting("Доверие"));
        db.moodDao().insertHint(new HintSetting("Безопасность"));
        db.moodDao().insertHint(new HintSetting("Благодарность"));
        db.moodDao().insertHint(new HintSetting("Спокойствие"));
        db.moodDao().insertHint(new HintSetting("Симпатия"));
        db.moodDao().insertHint(new HintSetting("Идентичность"));
        db.moodDao().insertHint(new HintSetting("Гордость"));
        db.moodDao().insertHint(new HintSetting("Восхищение"));
        db.moodDao().insertHint(new HintSetting("Уважение"));
        db.moodDao().insertHint(new HintSetting("Самоценность"));
        db.moodDao().insertHint(new HintSetting("Влюблённость"));
        db.moodDao().insertHint(new HintSetting("Любовь к себе"));
        db.moodDao().insertHint(new HintSetting("Очарованность"));
        db.moodDao().insertHint(new HintSetting("Смирение"));
        db.moodDao().insertHint(new HintSetting("Искренность"));
        db.moodDao().insertHint(new HintSetting("Дружелюбие"));
        db.moodDao().insertHint(new HintSetting("Доброта"));
        db.moodDao().insertHint(new HintSetting("Взаимовыручка"));
    }

    private void showEditDialog(HintSetting existing) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(existing == null ? "Новая подсказка" : "Редактировать подсказку");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        if (existing != null) input.setText(existing.text);
        builder.setView(input);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(this, "Введите текст", Toast.LENGTH_SHORT).show();
                return;
            }
            new Thread(() -> {
                if (existing == null) {
                    db.moodDao().insertHint(new HintSetting(text));
                } else {
                    existing.text = text;
                    db.moodDao().updateHint(existing);
                }
                runOnUiThread(() -> {
                    Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show();
                    loadHints();
                });
            }).start();
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }
}