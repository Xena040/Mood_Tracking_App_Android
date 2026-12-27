package com.example.moodtracker.ui.tracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.moodtracker.R;

import com.example.moodtracker.data.db.AppDatabase;
import com.example.moodtracker.data.model.MoodEntry;
import com.example.moodtracker.ui.base.BaseDrawerActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TrackerActivity extends BaseDrawerActivity {

    @Override
    protected int getLayoutId() {
        return R.layout.activity_tracker;
    }
    private RecyclerView recyclerView;
    private MoodAdapter adapter;
    private List<MoodEntry> allEntries = new ArrayList<>();
    private TextView monthTitle;
    private Calendar currentCalendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        recyclerView = findViewById(R.id.trackerRecyclerView);
        monthTitle = findViewById(R.id.monthTitle);
        Button btnPrev = findViewById(R.id.btnPrev);
        Button btnNext = findViewById(R.id.btnNext);

        // Сетка 7 колонок
        recyclerView.setLayoutManager(new GridLayoutManager(this, 7));

        adapter = new MoodAdapter(entries -> {
            // Теперь мы получаем список записей за день
            if (entries.size() == 1) {
                // Если запись одна - показываем просто диалог
                MoodEntry entry = entries.get(0);
                new AlertDialog.Builder(TrackerActivity.this)
                        .setTitle(entry.emotion)
                        .setMessage("Ваши ощущения:\n\n" + entry.details)
                        .setPositiveButton("Закрыть", null)
                        .show();
            } else {
                // Если записей несколько - показываем список (диалог с элементами)
                String[] items = new String[entries.size()];
                for (int i = 0; i < entries.size(); i++) {
                    items[i] = entries.get(i).emotion + ": " + entries.get(i).details;
                }

                new AlertDialog.Builder(TrackerActivity.this)
                        .setTitle("Записи за день")
                        .setItems(items, (dialog, which) -> {
                            // При клике на конкретную запись показываем её подробно
                            MoodEntry selected = entries.get(which);
                            new AlertDialog.Builder(TrackerActivity.this)
                                    .setTitle(selected.emotion)
                                    .setMessage(selected.details)
                                    .setPositiveButton("Закрыть", null)
                                    .show();
                        })
                        .setPositiveButton("Закрыть", null)
                        .show();
            }
        });
        recyclerView.setAdapter(adapter);

        // Листание назад
        btnPrev.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, -1);
            updateUI();
        });

        // Листание вперед
        btnNext.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, 1);
            updateUI();
        });

        updateUI();
    }

    private void updateUI() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            allEntries = db.moodDao().getAllEntries();

            runOnUiThread(() -> {
                // Заголовок (например, "Декабрь 2026")
                SimpleDateFormat sdf = new SimpleDateFormat("LLLL yyyy", new Locale("ru"));
                String title = sdf.format(currentCalendar.getTime());
                title = title.substring(0, 1).toUpperCase() + title.substring(1);
                monthTitle.setText(title);

                // Передаем данные в адаптер (только для текущего месяца)
                adapter.setData(allEntries, currentCalendar);
            });
        }).start();
    }
}