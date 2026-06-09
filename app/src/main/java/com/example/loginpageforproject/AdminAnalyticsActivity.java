package com.example.loginpageforproject;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdminAnalyticsActivity extends AppCompatActivity {

    private TextView totalUsersTxt, totalBookingsTxt, utilizationPercentTxt, noDataTxt;
    private ProgressBar utilizationProgress;
    private RecyclerView barChartRecycler;
    private BarChartAdapter barChartAdapter;
    private List<SubjectStat> subjectStats;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_analytics);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        totalUsersTxt = findViewById(R.id.stat_total_users);
        totalBookingsTxt = findViewById(R.id.stat_total_bookings);
        utilizationPercentTxt = findViewById(R.id.utilization_percent);
        utilizationProgress = findViewById(R.id.utilization_progress);
        noDataTxt = findViewById(R.id.no_data_text);
        
        barChartRecycler = findViewById(R.id.subjects_bar_chart_recycler);
        barChartRecycler.setLayoutManager(new LinearLayoutManager(this));
        subjectStats = new ArrayList<>();
        barChartAdapter = new BarChartAdapter(subjectStats);
        barChartRecycler.setAdapter(barChartAdapter);

        mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();

        loadStats();
    }

    private void loadStats() {
        // Users Count
        mDatabase.child("Users").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                long userCount = snapshot.getChildrenCount();
                totalUsersTxt.setText(String.valueOf(userCount));
                updateUtilization(userCount, -1);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Bookings Count & Subjects
        mDatabase.child("Bookings").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                long bookingCount = snapshot.getChildrenCount();
                totalBookingsTxt.setText(String.valueOf(bookingCount));
                
                Map<String, Integer> subjectCounts = new HashMap<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String subject = ds.child("subject").getValue(String.class);
                    if (subject != null) {
                        Integer count = subjectCounts.get(subject);
                        subjectCounts.put(subject, (count == null ? 0 : count) + 1);
                    }
                }

                subjectStats.clear();
                int maxCount = 0;
                for (Map.Entry<String, Integer> entry : subjectCounts.entrySet()) {
                    subjectStats.add(new SubjectStat(entry.getKey(), entry.getValue()));
                    if (entry.getValue() > maxCount) maxCount = entry.getValue();
                }

                // Sort and set max for progress bars
                subjectStats.sort((o1, o2) -> Integer.compare(o2.count, o1.count));
                for (SubjectStat stat : subjectStats) stat.max = maxCount;

                barChartAdapter.notifyDataSetChanged();
                noDataTxt.setVisibility(subjectStats.isEmpty() ? View.VISIBLE : View.GONE);
                if (subjectStats.isEmpty()) noDataTxt.setText("No booking data available yet.");
                
                updateUtilization(-1, bookingCount);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private long cachedUserCount = 0;
    private long cachedBookingCount = 0;

    private void updateUtilization(long users, long bookings) {
        if (users != -1) cachedUserCount = users;
        if (bookings != -1) cachedBookingCount = bookings;

        if (cachedUserCount > 0) {
            // Utilization = average sessions per user (clamped at 100% for visual)
            int percent = (int) Math.min(100, (cachedBookingCount * 100) / (cachedUserCount * 2)); // Assuming 2 sessions/user is "100% active"
            utilizationProgress.setProgress(percent);
            utilizationPercentTxt.setText(percent + "%");
        }
    }

    private static class SubjectStat {
        String name;
        int count;
        int max;
        SubjectStat(String name, int count) { this.name = name; this.count = count; }
    }

    private class BarChartAdapter extends RecyclerView.Adapter<BarChartAdapter.VH> {
        private List<SubjectStat> list;
        BarChartAdapter(List<SubjectStat> list) { this.list = list; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_analytics_bar, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            SubjectStat stat = list.get(position);
            holder.label.setText(stat.name);
            holder.value.setText(String.valueOf(stat.count));
            holder.progress.setMax(stat.max);
            holder.progress.setProgress(stat.count);
        }

        @Override
        public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView label, value;
            ProgressBar progress;
            VH(View v) {
                super(v);
                label = v.findViewById(R.id.bar_label);
                value = v.findViewById(R.id.bar_value);
                progress = v.findViewById(R.id.bar_progress);
            }
        }
    }
}
