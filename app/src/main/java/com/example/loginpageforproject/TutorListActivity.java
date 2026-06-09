package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class TutorListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TutorAdapter adapter;
    private List<User> tutorList;
    private DatabaseReference mDatabase;
    private String selectedSubject, selectedGrade;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutor_list);

        setupNavigation();

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        selectedSubject = getIntent().getStringExtra("SELECTED_SUBJECT");
        selectedGrade = getIntent().getStringExtra("SELECTED_GRADE");

        TextView subtitle = findViewById(R.id.tutor_list_subtitle);
        subtitle.setText(selectedSubject + (selectedGrade != null ? " - " + selectedGrade : ""));

        recyclerView = findViewById(R.id.tutor_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        tutorList = new ArrayList<>();
        adapter = new TutorAdapter(tutorList);
        recyclerView.setAdapter(adapter);

        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        fetchTutors();
    }

    private void setupNavigation() {
        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        nav.setSelectedItemId(R.id.nav_home);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, CategoriesActivity.class));
                return true;
            } else if (id == R.id.nav_lessons) {
                startActivity(new Intent(this, MyLessonsActivity.class));
                return true;
            } else if (id == R.id.nav_chat) {
                startActivity(new Intent(this, ChatActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ViewStudentProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void fetchTutors() {
        mDatabase.child("Users").orderByChild("role").equalTo("teacher")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        tutorList.clear();
                        for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                            User tutor = postSnapshot.getValue(User.class);
                            if (tutor != null) {
                                tutor.setUid(postSnapshot.getKey());
                                String tutorSubject = tutor.getTeachingSubject();
                                if (tutorSubject == null) continue;
                                
                                boolean subjectMatch = selectedSubject.equalsIgnoreCase(tutorSubject);
                                boolean gradeMatch = true;
                                if (selectedGrade != null) {
                                    String tutorGrade = tutor.getGrades();
                                    gradeMatch = selectedGrade.equals(tutorGrade) || "All Levels".equals(tutorGrade);
                                }
                                
                                if (subjectMatch && gradeMatch) {
                                    tutorList.add(tutor);
                                }
                            }
                        }
                        adapter.notifyDataSetChanged();
                        if (tutorList.isEmpty()) {
                            Toast.makeText(TutorListActivity.this, "No tutors found for this category.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(TutorListActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private class TutorAdapter extends RecyclerView.Adapter<TutorAdapter.TutorViewHolder> {
        private List<User> tutors;
        public TutorAdapter(List<User> tutors) { this.tutors = tutors; }

        @NonNull
        @Override
        public TutorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tutor, parent, false);
            return new TutorViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull TutorViewHolder holder, int position) {
            User tutor = tutors.get(position);
            holder.nameText.setText(tutor.getName());
            holder.experienceText.setText(tutor.getYearsOfExperience() + " years experience");
            holder.aboutText.setText(tutor.getAboutMe());
            
            holder.viewButton.setOnClickListener(v -> {
                Intent intent = new Intent(TutorListActivity.this, TutorProfileActivity.class);
                intent.putExtra("TUTOR_DATA", tutor);
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() { return tutors.size(); }

        class TutorViewHolder extends RecyclerView.ViewHolder {
            TextView nameText, experienceText, aboutText;
            Button viewButton;
            public TutorViewHolder(@NonNull View itemView) {
                super(itemView);
                nameText = itemView.findViewById(R.id.tutor_name);
                experienceText = itemView.findViewById(R.id.tutor_experience);
                aboutText = itemView.findViewById(R.id.tutor_about);
                viewButton = itemView.findViewById(R.id.view_profile_button);
            }
        }
    }
}
