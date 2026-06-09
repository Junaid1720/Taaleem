package com.example.loginpageforproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RecommendedTutorAdapter extends RecyclerView.Adapter<RecommendedTutorAdapter.ViewHolder> {

    private List<RecommendedTutor> list;

    public RecommendedTutorAdapter(List<RecommendedTutor> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ai_tutor, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecommendedTutor tutor = list.get(position);
        holder.name.setText(tutor.getName());
        holder.subject.setText(tutor.getSubject());
        holder.rating.setText(tutor.getRating());
        holder.tag.setText(tutor.getAiTag());

        holder.itemView.setOnClickListener(v -> {
            Toast.makeText(v.getContext(), "Booking feature coming soon", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, subject, rating, tag;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.ai_tutor_name);
            subject = itemView.findViewById(R.id.ai_tutor_subject);
            rating = itemView.findViewById(R.id.ai_tutor_rating);
            tag = itemView.findViewById(R.id.ai_tag);
        }
    }
}
