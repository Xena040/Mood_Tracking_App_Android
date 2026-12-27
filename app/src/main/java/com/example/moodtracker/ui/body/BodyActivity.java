package com.example.moodtracker.ui.body;

import android.app.AlertDialog;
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
import com.example.moodtracker.data.model.BodySensation;
import com.example.moodtracker.ui.base.BaseDrawerActivity;

import java.util.ArrayList;
import java.util.List;

public class BodyActivity extends BaseDrawerActivity {

    private RecyclerView recyclerView;
    private BodyAdapter adapter;
    private final List<BodySensation> sensations = new ArrayList<>();
    private AppDatabase db;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_body;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = AppDatabase.getInstance(this);
        recyclerView = findViewById(R.id.bodyRecyclerView);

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
                        BodySensation toDelete = sensations.get(position);
                        new Thread(() -> {
                            db.moodDao().deleteBodySensation(toDelete);
                            runOnUiThread(BodyActivity.this::loadSensations);
                        }).start();
                    }
                }).attachToRecyclerView(recyclerView);

        adapter = new BodyAdapter(sensations,
                position -> showEditDialog(sensations.get(position)),
                position -> {
                    BodySensation toDelete = sensations.get(position);
                    new Thread(() -> {
                        db.moodDao().deleteBodySensation(toDelete);
                        runOnUiThread(this::loadSensations);
                    }).start();
                },
                position -> {
                    String text = sensations.get(position).text;
                    BodySelectionBuffer.add(text);
                    Toast.makeText(this, "Добавлено: " + text, Toast.LENGTH_SHORT).show();
                });
        recyclerView.setAdapter(adapter);

        Button btnHelp = findViewById(R.id.btnBodyHelp);
        btnHelp.setOnClickListener(v -> showBodyHelp());

        loadSensations();
    }

    private void loadSensations() {
        new Thread(() -> {
            if (db.moodDao().getBodySensationCount() == 0) {
                insertDefaultSensations();
            }
            List<BodySensation> loaded = db.moodDao().getAllBodySensations();
            runOnUiThread(() -> {
                sensations.clear();
                sensations.addAll(loaded);
                adapter.notifyDataSetChanged();
            });
        }).start();
    }

    private void insertDefaultSensations() {
        db.moodDao().insertBodySensation(new BodySensation("Напряжение в плечах"));
        db.moodDao().insertBodySensation(new BodySensation("Ком в горле"));
        db.moodDao().insertBodySensation(new BodySensation("Тяжесть в груди"));
        db.moodDao().insertBodySensation(new BodySensation("Сжатые кулаки"));
        db.moodDao().insertBodySensation(new BodySensation("Дрожь в руках"));
        db.moodDao().insertBodySensation(new BodySensation("Холод в животе"));
        db.moodDao().insertBodySensation(new BodySensation("Тепло в груди"));
        db.moodDao().insertBodySensation(new BodySensation("Учащённое сердцебиение"));
        db.moodDao().insertBodySensation(new BodySensation("Тяжесть в ногах"));
        db.moodDao().insertBodySensation(new BodySensation("Расслабленные мышцы"));
        db.moodDao().insertBodySensation(new BodySensation("Разливающееся тепло"));
        db.moodDao().insertBodySensation(new BodySensation("Жар"));
        db.moodDao().insertBodySensation(new BodySensation("Горячие щёки или уши"));
        db.moodDao().insertBodySensation(new BodySensation("Озноб"));
        db.moodDao().insertBodySensation(new BodySensation("Ледяные ладони или стопы"));
        db.moodDao().insertBodySensation(new BodySensation("Зябкость"));
        db.moodDao().insertBodySensation(new BodySensation("Замерзание"));
        db.moodDao().insertBodySensation(new BodySensation("Мурашки"));
        db.moodDao().insertBodySensation(new BodySensation("Скованность"));
        db.moodDao().insertBodySensation(new BodySensation("Зажим"));
        db.moodDao().insertBodySensation(new BodySensation("Вялость"));
        db.moodDao().insertBodySensation(new BodySensation("Обмякание"));
        db.moodDao().insertBodySensation(new BodySensation("Податливость"));
        db.moodDao().insertBodySensation(new BodySensation("Ком (в горле или груди)"));
        db.moodDao().insertBodySensation(new BodySensation("Пустота"));
        db.moodDao().insertBodySensation(new BodySensation("Наполненность"));
        db.moodDao().insertBodySensation(new BodySensation("Пульсация в висках или кончиках пальцев"));
        db.moodDao().insertBodySensation(new BodySensation("Дрожь"));
        db.moodDao().insertBodySensation(new BodySensation("Тремор"));
        db.moodDao().insertBodySensation(new BodySensation("Вибрация"));
        db.moodDao().insertBodySensation(new BodySensation("Покалывание"));
        db.moodDao().insertBodySensation(new BodySensation("Тошнота"));
        db.moodDao().insertBodySensation(new BodySensation("Головокружение"));
        db.moodDao().insertBodySensation(new BodySensation("Боль ноющая"));
        db.moodDao().insertBodySensation(new BodySensation("Боль тупая"));
        db.moodDao().insertBodySensation(new BodySensation("Боль острая"));
        db.moodDao().insertBodySensation(new BodySensation("Боль тянущая"));
        db.moodDao().insertBodySensation(new BodySensation("Потливость"));
        db.moodDao().insertBodySensation(new BodySensation("Удушье"));
        db.moodDao().insertBodySensation(new BodySensation("Нехватка воздуха"));
        db.moodDao().insertBodySensation(new BodySensation("Утомление"));
        db.moodDao().insertBodySensation(new BodySensation("Слабость"));
        db.moodDao().insertBodySensation(new BodySensation("Бодрость"));
        db.moodDao().insertBodySensation(new BodySensation("Глубокое ровное дыхание"));
    }

    private void showEditDialog(BodySensation existing) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(existing == null ? "Новое ощущение" : "Редактировать ощущение");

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
                    db.moodDao().insertBodySensation(new BodySensation(text));
                } else {
                    existing.text = text;
                    db.moodDao().updateBodySensation(existing);
                }
                runOnUiThread(() -> {
                    Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show();
                    loadSensations();
                });
            }).start();
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void showBodyHelp() {
        android.view.View view = getLayoutInflater().inflate(R.layout.dialog_body_help, null);

        new AlertDialog.Builder(this)
                .setView(view)
                .setPositiveButton("Понятно", null)
                .show();
    }
}