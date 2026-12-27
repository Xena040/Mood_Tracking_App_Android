package com.example.moodtracker.ui.hints;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.moodtracker.R;

import com.example.moodtracker.data.model.HintSetting;

import java.util.List;

public class HintAdapter extends RecyclerView.Adapter<HintAdapter.VH> {

    public interface OnItemClick { void onClick(int position); }

    private final List<HintSetting> items;
    private final OnItemClick onEdit;
    private final OnItemClick onDelete;
    private final OnItemClick onPersonalize;

    public HintAdapter(List<HintSetting> items,
                       OnItemClick onEdit,
                       OnItemClick onDelete,
                       OnItemClick onPersonalize) {
        this.items = items;
        this.onEdit = onEdit;
        this.onDelete = onDelete;
        this.onPersonalize = onPersonalize;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hint, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.text.setText(items.get(position).text);
        holder.text.setOnClickListener(v -> onEdit.onClick(position));
        holder.btnPersonalize.setOnClickListener(v -> onPersonalize.onClick(position));
    }

    @Override
    public int getItemCount() { return items.size(); }

    public static class VH extends RecyclerView.ViewHolder {
        TextView text;
        ImageButton btnPersonalize;
        public VH(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.hintText);
            btnPersonalize = itemView.findViewById(R.id.btnPersonalize);
        }
    }
}