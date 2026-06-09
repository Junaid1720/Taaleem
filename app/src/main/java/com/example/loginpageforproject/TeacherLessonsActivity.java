package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TeacherLessonsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TeacherLessonsAdapter adapter;
    private List<Map<String, Object>> lessonsList;
    private DatabaseReference mDatabase;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_lessons);

        currentUserId = FirebaseAuth.getInstance().getUid();
        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        recyclerView = findViewById(R.id.teacher_lessons_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        lessonsList = new ArrayList<>();
        adapter = new TeacherLessonsAdapter(lessonsList);
        recyclerView.setAdapter(adapter);

        findViewById(R.id.btn_back_right).setOnClickListener(v -> finish());

        setupNavigation();
        fetchTutorBookings();
    }

    private void setupNavigation() {
        BottomNavigationView nav = findViewById(R.id.teacher_lessons_bottom_navigation);
        nav.setSelectedItemId(R.id.nav_chat);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, DashboardActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, TeacherProfileActivity.class));
                return true;
            }
            return id == R.id.nav_chat;
        });
    }

    private void fetchTutorBookings() {
        mDatabase.child("Bookings").orderByChild("tutorId").equalTo(currentUserId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        lessonsList.clear();
                        for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                            Map<String, Object> booking = (Map<String, Object>) postSnapshot.getValue();
                            if (booking != null) {
                                lessonsList.add(booking);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private class TeacherLessonsAdapter extends RecyclerView.Adapter<TeacherLessonsAdapter.ViewHolder> {
        private List<Map<String, Object>> lessons;

        public TeacherLessonsAdapter(List<Map<String, Object>> lessons) {
            this.lessons = lessons;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lesson_booking, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Map<String, Object> b = lessons.get(position);
            String studentName = (String) b.get("studentName");
            String studentId = (String) b.get("studentId");
            
            if (studentName != null) {
                holder.title.setText("Class with: " + studentName);
            } else {
                holder.title.setText("Class with Student ID: " + studentId);
                // Try to fetch student name for older bookings
                mDatabase.child("Users").child(studentId).child("name")
                        .addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                String name = snapshot.getValue(String.class);
                                if (name != null) {
                                    holder.title.setText("Class with: " + name);
                                }
                            }
                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {}
                        });
            }

            holder.slot.setText((String) b.get("slot"));
            holder.status.setText((String) b.get("status"));
        }

        @Override
        public int getItemCount() { return lessons.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView title, slot, status;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                title = itemView.findViewById(R.id.lesson_tutor_name);
                slot = itemView.findViewById(R.id.lesson_slot);
                status = itemView.findViewById(R.id.lesson_status);
                itemView.findViewById(R.id.btn_join_teams).setVisibility(View.GONE);
            }
        }
    }
}
