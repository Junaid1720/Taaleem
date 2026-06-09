package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class StudentDetailsActivity extends AppCompatActivity {

    private TextView nameText, emailText, gradeText, modeText;
    private ChipGroup interestsGroup;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_details_view);

        setupNavigation();

        findViewById(R.id.btn_back_right).setOnClickListener(v -> finish());

        String studentId = getIntent().getStringExtra("STUDENT_ID");

        nameText = findViewById(R.id.student_view_name);
        emailText = findViewById(R.id.student_view_email);
        gradeText = findViewById(R.id.student_view_grade);
        modeText = findViewById(R.id.student_view_mode);
        interestsGroup = findViewById(R.id.student_view_interests_chips);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        if (studentId != null) {
            fetchStudentDetails(studentId);
        }

        // ✅ Add Report Button Logic
        View reportBtn = findViewById(R.id.btn_report_student);
        if (reportBtn != null) {
            reportBtn.setOnClickListener(v -> {
                String name = nameText.getText().toString();
                ReportUtils.showReportDialog(this, studentId, name);
            });
        }
    }

    private void setupNavigation() {
        BottomNavigationView nav = findViewById(R.id.teacher_bottom_navigation);
        nav.setSelectedItemId(R.id.nav_home);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, DashboardActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_chat) {
                startActivity(new Intent(this, ChatActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, TeacherProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void fetchStudentDetails(String studentId) {
        mDatabase.child("Users").child(studentId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User student = snapshot.getValue(User.class);
                if (student != null) {
                    nameText.setText(student.getName());
                    emailText.setText(student.getEmail());
                    gradeText.setText(student.getGrades());
                    modeText.setText(student.getStudyPreference());

                    interestsGroup.removeAllViews();
                    if (student.getInterests() != null) {
                        for (String interest : student.getInterests()) {
                            Chip chip = new Chip(StudentDetailsActivity.this);
                            chip.setText(interest);
                            interestsGroup.addView(chip);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(StudentDetailsActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
