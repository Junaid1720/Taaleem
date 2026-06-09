package com.example.loginpageforproject;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class RecommendationAdapter extends RecyclerView.Adapter<RecommendationAdapter.ViewHolder> {

    private List<RecommendationModel> list;

    public RecommendationAdapter(List<RecommendationModel> list) {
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
        RecommendationModel model = list.get(position);
        User tutor = model.getTutor();
        
        holder.name.setText(tutor.getName());
        holder.subject.setText(tutor.getTeachingSubject());
        
        // Match percentage
        int matchPercent = (int) (model.getMatchProbability() * 100);
        holder.tag.setText(String.format(Locale.getDefault(), "%d%% Match", matchPercent));
        holder.tag.setBackgroundColor(vibrantColor(matchPercent));
        
        // Show reason
        holder.aiReason.setText(model.getReason());
        holder.aiReason.setVisibility(View.VISIBLE);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), TutorProfileActivity.class);
            intent.putExtra("TUTOR_DATA", tutor);
            v.getContext().startActivity(intent);
        });
        
        holder.bookBtn.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), TutorProfileActivity.class);
            intent.putExtra("TUTOR_DATA", tutor);
            v.getContext().startActivity(intent);
        });
    }

    private int vibrantColor(int percent) {
        if (percent >= 80) return android.graphics.Color.parseColor("#4CAF50"); // Green
        if (percent >= 60) return android.graphics.Color.parseColor("#FF9800"); // Orange
        return android.graphics.Color.parseColor("#9C27B0"); // Purple
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, subject, rating, tag, aiReason;
        Button bookBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.ai_tutor_name);
            subject = itemView.findViewById(R.id.ai_tutor_subject);
            rating = itemView.findViewById(R.id.ai_tutor_rating);
            tag = itemView.findViewById(R.id.ai_tag);
            aiReason = itemView.findViewById(R.id.ai_reason);
            bookBtn = itemView.findViewById(R.id.ai_book_now);
        }
    }
}
