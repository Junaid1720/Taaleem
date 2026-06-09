package com.example.loginpageforproject;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CategoriesActivity extends AppCompatActivity {

    private RecyclerView recyclerView, recommendedRecycler;
    private CategoryAdapter adapter;
    private RecommendationAdapter aiAdapter;
    private List<RecommendationModel> aiRecommendedList;
    private BottomNavigationView bottomNavigationView;
    
    private DatabaseReference mDatabase;
    private String currentUserId;
    private User currentStudent;
    private RecommendationApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        currentUserId = FirebaseAuth.getInstance().getUid();
        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }
        apiService = new RecommendationApiService(this);

        recyclerView = findViewById(R.id.categories_recycler_view);
        recommendedRecycler = findViewById(R.id.ai_recommended_recycler);
        
        aiRecommendedList = new ArrayList<>();
        aiAdapter = new RecommendationAdapter(aiRecommendedList);
        recommendedRecycler.setAdapter(aiAdapter);

        fetchStudentAndInitializeAI();

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_home);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_lessons) {
                startActivity(new Intent(this, MyLessonsActivity.class));
                return true;
            } else if (itemId == R.id.nav_chat) {
                startActivity(new Intent(this, ChatActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ViewStudentProfileActivity.class));
                return true;
            }
            return false;
        });

        setupCategories();
    }

    private void setupCategories() {
        List<Category> categories = new ArrayList<>();
        categories.add(new Category("Core Academic", "Math, Science, English, Arabic", R.drawable.ic_academic, Color.parseColor("#E3F2FD")));
        categories.add(new Category("School & Exam", "Exam Prep, Homework, Study Skills", R.drawable.ic_school_support, Color.parseColor("#E8F5E9")));
        categories.add(new Category("Skills & Tech", "Coding, CS, Microsoft Office", R.drawable.ic_tech, Color.parseColor("#FFF3E0")));
        categories.add(new Category("Languages", "French, Hindi, Chinese", R.drawable.ic_languages, Color.parseColor("#F3E5F5")));
        categories.add(new Category("Personal Development", "Public Speaking, Career, Time", R.drawable.ic_personal_dev, Color.parseColor("#FCE4EC")));

        adapter = new CategoryAdapter(categories, category -> {
            Intent intent = new Intent(this, SubcategoriesActivity.class);
            intent.putExtra("CATEGORY_TITLE", category.getTitle());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    private void fetchStudentAndInitializeAI() {
        if (currentUserId == null) return;

        mDatabase.child("Users").child(currentUserId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                currentStudent = snapshot.getValue(User.class);
                if (currentStudent != null) {
                    fetchTeachersAndGetAIRecommendations();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void fetchTeachersAndGetAIRecommendations() {
        mDatabase.child("Users").orderByChild("role").equalTo("teacher")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<User> teachers = new ArrayList<>();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            User teacher = ds.getValue(User.class);
                            if (teacher != null) {
                                teacher.setUid(ds.getKey());
                                teachers.add(teacher);
                            }
                        }
                        processAIRecommendations(teachers);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void processAIRecommendations(List<User> teachers) {
        aiRecommendedList.clear();
        for (User teacher : teachers) {
            apiService.getRecommendation(currentStudent, teacher, new RecommendationApiService.RecommendationCallback() {
                @Override
                public void onResponse(boolean recommended, double probability) {
                    Log.d("AI_DEBUG", "Tutor: " + teacher.getName() + " | Recommended: " + recommended + " | Probability: " + (probability * 100) + "%");
                    
                    // ✅ Temporary: Show tutors if probability > 10% just to verify UI is working
                    if (probability > 0.10) { 
                        String reason = generateAIReason(teacher, probability);
                        aiRecommendedList.add(new RecommendationModel(teacher, probability, reason));
                        
                        aiRecommendedList.sort((o1, o2) -> Double.compare(o2.getMatchProbability(), o1.getMatchProbability()));
                        aiAdapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void onError(String error) {
                    Log.e("AI_API", "Error: " + error);
                }
            });
        }
    }

    private String generateAIReason(User teacher, double probability) {
        if (probability > 0.85) return "Best match for your level";
        
        int exp = 0;
        try {
            if (teacher.getYearsOfExperience() != null) {
                exp = Integer.parseInt(teacher.getYearsOfExperience());
            }
        } catch (NumberFormatException ignored) {}

        if (exp > 10) return "Highly experienced expert";
        if (teacher.getQualifications() != null && teacher.getQualifications().contains("PhD")) return "Advanced academic profile";
        return "Great fit for your needs";
    }
}
