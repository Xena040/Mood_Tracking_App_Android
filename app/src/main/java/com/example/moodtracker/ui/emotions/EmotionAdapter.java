package com.example.moodtracker.ui.emotions;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.moodtracker.R;

import com.example.moodtracker.data.model.EmotionSetting;

import java.util.List;

public class EmotionAdapter extends RecyclerView.Adapter<EmotionAdapter.ViewHolder> {

    private List<EmotionSetting> emotions;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(EmotionSetting emotion);
    }

    public EmotionAdapter(List<EmotionSetting> emotions, OnItemClickListener listener) {
        this.emotions = emotions;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_emotion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EmotionSetting emotion = emotions.get(position);
        holder.emotionName.setText(emotion.name);

        try {
            holder.colorView.setBackgroundColor(Color.parseColor(emotion.colorHex));
        } catch (Exception e) {
            holder.colorView.setBackgroundColor(Color.GRAY);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(emotion);
        });
    }

    @Override
    public int getItemCount() {
        return emotions.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View colorView;
        TextView emotionName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            colorView = itemView.findViewById(R.id.colorView);
            emotionName = itemView.findViewById(R.id.emotionName);
        }
    }
}