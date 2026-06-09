package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ViewStudentProfileActivity extends AppCompatActivity {

    private TextView nameText, emailText, gradeText, modeText, frequencyText, performanceLabel, performanceValue;
    private ChipGroup subjectsChipGroup, supportChipGroup, academicSubjectsChipGroup;
    private LinearLayout academicSection;
    private Button editButton, logoutButton;

    private DatabaseReference mDatabase;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_student_profile);

        setupNavigation();

        userId = FirebaseAuth.getInstance().getUid();
        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        nameText = findViewById(R.id.view_profile_name);
        emailText = findViewById(R.id.view_profile_email);
        gradeText = findViewById(R.id.view_profile_grade);
        modeText = findViewById(R.id.view_profile_mode);
        frequencyText = findViewById(R.id.view_profile_frequency);
        subjectsChipGroup = findViewById(R.id.view_subjects_chip_group);
        supportChipGroup = findViewById(R.id.view_support_chip_group);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        
        academicSection = findViewById(R.id.view_academic_section);
        performanceLabel = findViewById(R.id.view_performance_label);
        performanceValue = findViewById(R.id.view_performance_value);
        academicSubjectsChipGroup = findViewById(R.id.view_academic_subjects_chip_group);
        
        editButton = findViewById(R.id.edit_profile_button);
        logoutButton = findViewById(R.id.logout_button);

        loadProfileData();

        editButton.setOnClickListener(v -> {
            startActivity(new Intent(ViewStudentProfileActivity.this, StudentProfileActivity.class));
        });

        logoutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(ViewStudentProfileActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void setupNavigation() {
        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        nav.setSelectedItemId(R.id.nav_profile);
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
                return true;
            }
            return false;
        });
    }

    private void loadProfileData() {
        mDatabase.child("Users").child(userId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    nameText.setText(user.getName());
                    emailText.setText(user.getEmail());
                    gradeText.setText(user.getGrades() != null ? user.getGrades() : "Not set");
                    modeText.setText(user.getStudyPreference() != null ? user.getStudyPreference() : "Not set");
                    frequencyText.setText(user.getAssistanceFrequency() != null ? user.getAssistanceFrequency() : "Not set");

                    // Academic Details
                    String grade = user.getGrades();
                    if ("University".equals(grade) || (grade != null && grade.startsWith("Grade"))) {
                        academicSection.setVisibility(View.VISIBLE);
                        
                        if ("University".equals(grade)) {
                            performanceLabel.setVisibility(View.VISIBLE);
                            performanceValue.setVisibility(View.VISIBLE);
                            performanceLabel.setText("CGPA");
                            performanceValue.setText(user.getCgpa() != null ? user.getCgpa() : "Not set");
                        } else {
                            performanceLabel.setVisibility(View.GONE);
                            performanceValue.setVisibility(View.GONE);
                        }

                        academicSubjectsChipGroup.removeAllViews();
                        if (user.getCurrentSubjects() != null) {
                            for (String sub : user.getCurrentSubjects()) {
                                Chip chip = new Chip(ViewStudentProfileActivity.this);
                                String mark = null;
                                if (user.getSubjectMarks() != null) {
                                    mark = user.getSubjectMarks().get(sub);
                                }
                                if (mark != null) {
                                    chip.setText(sub + " (" + mark + ")");
                                } else {
                                    chip.setText(sub);
                                }
                                academicSubjectsChipGroup.addView(chip);
                            }
                        }
                    } else {
                        academicSection.setVisibility(View.GONE);
                    }

                    subjectsChipGroup.removeAllViews();
                    if (user.getInterests() != null) {
                        for (String interest : user.getInterests()) {
                            Chip chip = new Chip(ViewStudentProfileActivity.this);
                            chip.setText(interest);
                            subjectsChipGroup.addView(chip);
                        }
                    }

                    supportChipGroup.removeAllViews();
                    if (user.getSupportTypes() != null) {
                        for (String support : user.getSupportTypes()) {
                            Chip chip = new Chip(ViewStudentProfileActivity.this);
                            chip.setText(support);
                            supportChipGroup.addView(chip);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewStudentProfileActivity.this, "Error loading profile", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
