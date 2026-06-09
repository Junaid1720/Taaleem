package com.example.loginpageforproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class GradeAdapter extends RecyclerView.Adapter<GradeAdapter.GradeViewHolder> {

    private List<Grade> grades;
    private OnGradeClickListener listener;

    public interface OnGradeClickListener {
        void onGradeClick(Grade grade);
    }

    public GradeAdapter(List<Grade> grades, OnGradeClickListener listener) {
        this.grades = grades;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GradeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_grade, parent, false);
        return new GradeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GradeViewHolder holder, int position) {
        Grade grade = grades.get(position);
        holder.range.setText(grade.getRange());
        holder.icon.setImageResource(grade.getIconResId());
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onGradeClick(grade);
            }
        });
    }

    @Override
    public int getItemCount() {
        return grades.size();
    }

    static class GradeViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView range;
        MaterialCardView card;

        public GradeViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.grade_icon);
            range = itemView.findViewById(R.id.grade_range);
            card = itemView.findViewById(R.id.grade_card);
        }
    }
}