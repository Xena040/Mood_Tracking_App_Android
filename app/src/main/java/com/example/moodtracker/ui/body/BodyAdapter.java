package com.example.moodtracker.ui.body;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.moodtracker.R;

import com.example.moodtracker.data.model.BodySensation;

import java.util.List;

public class BodyAdapter extends RecyclerView.Adapter<BodyAdapter.VH> {

    public interface OnItemClick {
        void onClick(int position);
    }

    private final List<BodySensation> items;
    private final OnItemClick onEdit;
    private final OnItemClick onDelete;
    private final OnItemClick onSendToSurvey;

    public BodyAdapter(List<BodySensation> items,
                       OnItemClick onEdit,
                       OnItemClick onDelete,
                       OnItemClick onSendToSurvey) {
        this.items = items;
        this.onEdit = onEdit;
        this.onDelete = onDelete;
        this.onSendToSurvey = onSendToSurvey;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_body, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.text.setText(items.get(position).text);
        holder.text.setOnClickListener(v -> onEdit.onClick(position));
        holder.btnSend.setOnClickListener(v -> onSendToSurvey.onClick(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class VH extends RecyclerView.ViewHolder {
        TextView text;
        ImageButton btnSend;

        public VH(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.hintText);
            btnSend = itemView.findViewById(R.id.btnSendToSurvey);
        }
    }
}