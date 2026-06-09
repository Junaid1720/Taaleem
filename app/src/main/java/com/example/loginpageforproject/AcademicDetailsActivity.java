package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AcademicDetailsActivity extends AppCompatActivity {

    private TextInputLayout cgpaLayout;
    private TextInputEditText cgpaEditText;
    private LinearLayout subjectsSection, subjectsContainer;
    private Button confirmButton;
    private TextView addSubjectBtn;

    private String levelOfStudy, userId;
    private DatabaseReference mDatabase;
    private List<String> allPossibleSubjects;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_academic_details);

        userId = FirebaseAuth.getInstance().getUid();
        
        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        levelOfStudy = getIntent().getStringExtra("LEVEL_OF_STUDY");

        cgpaLayout = findViewById(R.id.cgpa_layout);
        cgpaEditText = findViewById(R.id.cgpa_edit_text);
        subjectsSection = findViewById(R.id.subjects_section);
        subjectsContainer = findViewById(R.id.academic_subjects_container);
        addSubjectBtn = findViewById(R.id.add_academic_subject_text);
        confirmButton = findViewById(R.id.confirm_profile_button);

        findViewById(R.id.btn_back_right).setOnClickListener(v -> finish());

        // ✅ IMPORTANT: setupData() must come BEFORE setupVisibility() 
        // to prevent NullPointerException when adding subjects
        setupData();
        setupVisibility();

        addSubjectBtn.setOnClickListener(v -> addSubjectRow());
        confirmButton.setOnClickListener(v -> validateAndSave());
    }

    private void setupVisibility() {
        if ("University".equals(levelOfStudy)) {
            cgpaLayout.setVisibility(View.VISIBLE);
            subjectsSection.setVisibility(View.VISIBLE);
            addSubjectRow();
        } else if (levelOfStudy != null && levelOfStudy.startsWith("Grade")) {
            cgpaLayout.setVisibility(View.GONE);
            subjectsSection.setVisibility(View.VISIBLE);
            addSubjectRow();
        } else {
            // "All Levels" or other: hide both as per requirements
            cgpaLayout.setVisibility(View.GONE);
            subjectsSection.setVisibility(View.GONE);
        }
    }

    private void setupData() {
        allPossibleSubjects = Arrays.asList(
                "Mathematics", "Physics", "Chemistry", "Biology", "English", "Arabic",
                "Computer Science", "Economics", "Business Studies", "History", "Geography"
        );
    }

    private void addSubjectRow() {
        View rowView = LayoutInflater.from(this).inflate(R.layout.item_student_subject_row, subjectsContainer, false);
        TextInputLayout layout = rowView.findViewById(R.id.subject_input_layout);
        AutoCompleteTextView spinner = rowView.findViewById(R.id.subject_auto_complete);
        TextInputLayout marksLayout = rowView.findViewById(R.id.individual_marks_layout);
        ImageButton deleteBtn = rowView.findViewById(R.id.delete_subject_button);

        if (layout != null) layout.setHint("Subject Name");
        
        // Show marks field only if NOT university
        if (!"University".equals(levelOfStudy) && marksLayout != null) {
            marksLayout.setVisibility(View.VISIBLE);
        }
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, allPossibleSubjects);
        spinner.setAdapter(adapter);

        deleteBtn.setOnClickListener(v -> {
            if (subjectsContainer.getChildCount() > 1) {
                subjectsContainer.removeView(rowView);
            } else {
                Toast.makeText(this, "At least one subject is required", Toast.LENGTH_SHORT).show();
            }
        });

        subjectsContainer.addView(rowView);
    }

    private void validateAndSave() {
        Map<String, Object> updates = new HashMap<>();
        
        if (cgpaLayout.getVisibility() == View.VISIBLE) {
            if (cgpaEditText.getText() == null) return;
            String cgpa = cgpaEditText.getText().toString().trim();
            if (cgpa.isEmpty()) {
                cgpaLayout.setError("CGPA is required");
                return;
            }
            updates.put("cgpa", cgpa);
        }

        if (subjectsSection.getVisibility() == View.VISIBLE) {
            List<String> currentSubs = new ArrayList<>();
            Map<String, String> subjectMarks = new HashMap<>();
            
            for (int i = 0; i < subjectsContainer.getChildCount(); i++) {
                View row = subjectsContainer.getChildAt(i);
                AutoCompleteTextView subSpinner = row.findViewById(R.id.subject_auto_complete);
                TextInputEditText marksEdit = row.findViewById(R.id.individual_marks_edit_text);
                
                String sub = subSpinner.getText().toString().trim();
                if (!sub.isEmpty()) {
                    currentSubs.add(sub);
                    
                    // Collect marks if NOT university
                    if (!"University".equals(levelOfStudy) && marksEdit != null) {
                        String m = marksEdit.getText() != null ? marksEdit.getText().toString().trim() : "";
                        if (!m.isEmpty()) {
                            subjectMarks.put(sub, m);
                        }
                    }
                }
            }
            
            if (currentSubs.isEmpty()) {
                Toast.makeText(this, "Please add at least one subject", Toast.LENGTH_SHORT).show();
                return;
            }
            updates.put("currentSubjects", currentSubs);
            if (!subjectMarks.isEmpty()) {
                updates.put("subjectMarks", subjectMarks);
            }
        }

        confirmButton.setEnabled(false);
        mDatabase.child("Users").child(userId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(AcademicDetailsActivity.this, "Profile Completed!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(AcademicDetailsActivity.this, CategoriesActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    confirmButton.setEnabled(true);
                    Toast.makeText(AcademicDetailsActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
