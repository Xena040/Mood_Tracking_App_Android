package com.example.moodtracker.ui.tracker;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.moodtracker.R;

import com.example.moodtracker.data.model.MoodEntry;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MoodAdapter extends RecyclerView.Adapter<MoodAdapter.ViewHolder> {

    private List<DayCell> dayCells = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(List<MoodEntry> entries);
    }

    public MoodAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<MoodEntry> entries, Calendar calendar) {
        dayCells.clear();
        // Группируем записи по дням (ключ - день месяца)
        Map<Integer, List<MoodEntry>> entriesMap = new HashMap<>();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);

        for (MoodEntry entry : entries) {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(entry.date);
            if (cal.get(Calendar.YEAR) == year && cal.get(Calendar.MONTH) == month) {
                int day = cal.get(Calendar.DAY_OF_MONTH);
                if (!entriesMap.containsKey(day)) {
                    entriesMap.put(day, new ArrayList<>());
                }
                entriesMap.get(day).add(entry);
            }
        }

        // Генерируем сетку для месяца
        Calendar tempCal = (Calendar) calendar.clone();
        tempCal.set(Calendar.DAY_OF_MONTH, 1);

        int firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK);
        int emptyDays = (firstDayOfWeek == Calendar.SUNDAY) ? 6 : firstDayOfWeek - 2;

        // Пустые ячейки в начале
        for (int i = 0; i < emptyDays; i++) {
            dayCells.add(new DayCell(0, null));
        }

        // Ячейки с днями
        int maxDay = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH);
        for (int i = 1; i <= maxDay; i++) {
            dayCells.add(new DayCell(i, entriesMap.get(i)));
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mood_day, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DayCell cell = dayCells.get(position);

        // Очищаем контейнер перед перерисовкой
        holder.emotionsContainer.removeAllViews();

        if (cell.dayNumber == 0) {
            holder.textDayNumber.setText("");
            holder.itemView.setBackgroundColor(Color.TRANSPARENT); // Прозрачный фон для пустых дней
            holder.itemView.setClickable(false);
        } else {
            holder.textDayNumber.setText(String.valueOf(cell.dayNumber));
            holder.itemView.setClickable(true);
            holder.textDayNumber.setTextColor(Color.BLACK);

            // Если есть записи — рисуем цветные полоски
            if (cell.entries != null && !cell.entries.isEmpty()) {
                for (MoodEntry entry : cell.entries) {
                    View colorBar = new View(holder.itemView.getContext());
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.MATCH_PARENT, 1.0f);
                    colorBar.setLayoutParams(params);

                    try {
                        colorBar.setBackgroundColor(Color.parseColor(entry.colorHex));
                    } catch (Exception e) {
                        colorBar.setBackgroundColor(Color.LTGRAY);
                    }

                    holder.emotionsContainer.addView(colorBar);
                }

                // Обработка нажатия (передаем список всех записей за этот день)
                holder.itemView.setOnClickListener(v -> {
                    if (listener != null) listener.onItemClick(cell.entries);
                });
            } else {
                // Если записей нет - нажатие не работает
                holder.itemView.setOnClickListener(null);
            }
        }
    }

    @Override
    public int getItemCount() {
        return dayCells.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textDayNumber;
        LinearLayout emotionsContainer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textDayNumber = itemView.findViewById(R.id.textDayNumber);
            emotionsContainer = itemView.findViewById(R.id.emotionsContainer);
        }
    }

    public static class DayCell {
        public int dayNumber;
        public List<MoodEntry> entries;

        public DayCell(int dayNumber, List<MoodEntry> entries) {
            this.dayNumber = dayNumber;
            this.entries = entries;
        }
    }
}