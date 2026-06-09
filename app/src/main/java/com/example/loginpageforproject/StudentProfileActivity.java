package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentProfileActivity extends AppCompatActivity {

    private AutoCompleteTextView levelOfStudySpinner, assistanceFrequencySpinner;
    private LinearLayout interestsContainer, supportTypeContainer;
    private RadioGroup studyModeRadioGroup;
    private Button saveButton;
    private TextView addSupportTypeBtn;

    private DatabaseReference mDatabase;
    private String userId;

    private List<String> supportOptions;
    private Map<String, List<String>> categoryToSubjectsMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_profile);

        userId = FirebaseAuth.getInstance().getUid();
        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        setupData();

        levelOfStudySpinner = findViewById(R.id.level_of_study);
        assistanceFrequencySpinner = findViewById(R.id.assistance_frequency);
        interestsContainer = findViewById(R.id.interests_container);
        supportTypeContainer = findViewById(R.id.support_type_container);
        addSupportTypeBtn = findViewById(R.id.add_support_type_text);
        studyModeRadioGroup = findViewById(R.id.study_mode_radio_group);
        saveButton = findViewById(R.id.save_profile_button);

        findViewById(R.id.btn_back_right).setOnClickListener(v -> finish());

        setupLevelOfStudySpinner();
        setupAssistanceFrequencySpinner();
        setupInterestsList();
        setupSupportTypeSection();
        loadExistingProfile();

        saveButton.setOnClickListener(v -> saveProfile());
        addSupportTypeBtn.setOnClickListener(v -> addSupportTypeRow());
    }

    private void setupData() {
        categoryToSubjectsMap = new HashMap<>();
        categoryToSubjectsMap.put("Core Academic", Arrays.asList("Mathematics", "Physics", "Chemistry", "Biology", "English", "Arabic"));
        categoryToSubjectsMap.put("School & Exam Support", Arrays.asList("Exam Preparation", "Homework Help", "Study Skills"));
        categoryToSubjectsMap.put("Skills & Tech", Arrays.asList("Coding", "Computer Science", "Microsoft Office"));
        categoryToSubjectsMap.put("Languages", Arrays.asList("French", "Hindi/Urdu", "Chinese"));
        categoryToSubjectsMap.put("Personal Development", Arrays.asList("Public Speaking", "Time Management", "Career Guidance"));

        supportOptions = Arrays.asList("Homework Help", "Exam Preparation", "Concept Understanding", "Assignment Help", "Problem Solving", "Study Guidance", "Programming Help");
    }

    private void setupLevelOfStudySpinner() {
        List<String> gradesList = Arrays.asList("Grade 1-5", "Grade 6-9", "Grade 10-12", "University", "All Levels");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, gradesList);
        levelOfStudySpinner.setAdapter(adapter);
    }

    private void setupAssistanceFrequencySpinner() {
        List<String> frequencyOptions = Arrays.asList("Rarely", "Sometimes", "Often", "Very Often");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, frequencyOptions);
        assistanceFrequencySpinner.setAdapter(adapter);
    }

    private void setupInterestsList() {
        LayoutInflater inflater = LayoutInflater.from(this);
        List<String> categories = new ArrayList<>(categoryToSubjectsMap.keySet());
        java.util.Collections.sort(categories); // Keep it consistent

        for (String category : categories) {
            View categoryView = inflater.inflate(R.layout.item_student_interest_category, interestsContainer, false);
            CheckBox categoryCheckbox = categoryView.findViewById(R.id.category_checkbox);
            categoryCheckbox.setText(category);

            LinearLayout detailsContainer = categoryView.findViewById(R.id.category_details_container);
            LinearLayout subjectsList = categoryView.findViewById(R.id.subjects_list_container);
            TextView addSubjectBtn = categoryView.findViewById(R.id.add_subject_text);

            categoryCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                detailsContainer.setVisibility(isChecked ? View.VISIBLE : View.GONE);
                if (isChecked && subjectsList.getChildCount() == 0) {
                    addSubjectRow(category, subjectsList);
                }
            });

            addSubjectBtn.setOnClickListener(v -> addSubjectRow(category, subjectsList));
            interestsContainer.addView(categoryView);
        }
    }

    private void addSubjectRow(String category, LinearLayout container) {
        View rowView = LayoutInflater.from(this).inflate(R.layout.item_student_subject_row, container, false);
        AutoCompleteTextView subjectSpinner = rowView.findViewById(R.id.subject_auto_complete);
        ImageButton deleteBtn = rowView.findViewById(R.id.delete_subject_button);

        List<String> subjects = categoryToSubjectsMap.get(category);
        if (subjects != null) {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, subjects);
            subjectSpinner.setAdapter(adapter);
        }

        deleteBtn.setOnClickListener(v -> {
            container.removeView(rowView);
            if (container.getChildCount() == 0) {
                View parent = (View) container.getParent().getParent();
                ((CheckBox) parent.findViewById(R.id.category_checkbox)).setChecked(false);
            }
        });

        container.addView(rowView);
    }

    private void loadExistingProfile() {
        mDatabase.child("Users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    if (user.getGrades() != null) {
                        levelOfStudySpinner.setText(user.getGrades(), false);
                    }
                    if (user.getAssistanceFrequency() != null) {
                        assistanceFrequencySpinner.setText(user.getAssistanceFrequency(), false);
                    }
                    if (user.getStudyPreference() != null) {
                        if ("Online".equals(user.getStudyPreference())) {
                            ((RadioButton) findViewById(R.id.radio_online)).setChecked(true);
                        } else if ("Physical".equals(user.getStudyPreference())) {
                            ((RadioButton) findViewById(R.id.radio_physical)).setChecked(true);
                        }
                    }
                    // For interests, we'll just check if they have any saved. 
                    // Complex mapping back to dynamic UI omitted for brevity in this step, 
                    // but the save logic handles it correctly.
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupSupportTypeSection() {
        if (supportTypeContainer.getChildCount() == 0) {
            addSupportTypeRow();
        }
    }

    private void addSupportTypeRow() {
        View rowView = LayoutInflater.from(this).inflate(R.layout.item_student_subject_row, supportTypeContainer, false);
        TextInputLayout layout = rowView.findViewById(R.id.subject_input_layout);
        AutoCompleteTextView spinner = rowView.findViewById(R.id.subject_auto_complete);
        ImageButton deleteBtn = rowView.findViewById(R.id.delete_subject_button);

        if (layout != null) {
            layout.setHint("Select support type");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, supportOptions);
        spinner.setAdapter(adapter);

        deleteBtn.setOnClickListener(v -> {
            if (supportTypeContainer.getChildCount() > 1) {
                supportTypeContainer.removeView(rowView);
            } else {
                Toast.makeText(this, "At least one support type is required", Toast.LENGTH_SHORT).show();
            }
        });

        supportTypeContainer.addView(rowView);
    }

    private void saveProfile() {
        String level = levelOfStudySpinner.getText().toString();
        if (level.isEmpty()) {
            Toast.makeText(this, "Please select your level of study", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> allInterests = new ArrayList<>();
        java.util.Set<String> uniqueInterests = new java.util.HashSet<>();
        boolean atLeastOneCategory = false;
        boolean duplicateFound = false;

        for (int i = 0; i < interestsContainer.getChildCount(); i++) {
            View catView = interestsContainer.getChildAt(i);
            CheckBox cb = catView.findViewById(R.id.category_checkbox);
            if (cb.isChecked()) {
                atLeastOneCategory = true;
                LinearLayout subjectsList = catView.findViewById(R.id.subjects_list_container);
                for (int j = 0; j < subjectsList.getChildCount(); j++) {
                    View row = subjectsList.getChildAt(j);
                    String sub = ((AutoCompleteTextView) row.findViewById(R.id.subject_auto_complete)).getText().toString();
                    if (!sub.isEmpty()) {
                        if (uniqueInterests.contains(sub)) {
                            duplicateFound = true;
                        }
                        uniqueInterests.add(sub);
                        allInterests.add(sub);
                    }
                }
            }
        }

        if (duplicateFound) {
            Toast.makeText(this, "You have selected the same subject more than once. Please remove duplicates.", Toast.LENGTH_LONG).show();
            return;
        }

        if (!atLeastOneCategory || allInterests.isEmpty()) {
            Toast.makeText(this, "Please select at least one subject of interest", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedModeId = studyModeRadioGroup.getCheckedRadioButtonId();
        if (selectedModeId == -1) {
            Toast.makeText(this, "Please select preferred study mode", Toast.LENGTH_SHORT).show();
            return;
        }
        String mode = ((RadioButton) findViewById(selectedModeId)).getText().toString();

        String frequency = assistanceFrequencySpinner.getText().toString();
        if (frequency.isEmpty()) {
            Toast.makeText(this, "Please select how often you need assistance", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> selectedSupportTypes = new ArrayList<>();
        java.util.Set<String> uniqueSupport = new java.util.HashSet<>();
        boolean supportDuplicate = false;

        for (int i = 0; i < supportTypeContainer.getChildCount(); i++) {
            View row = supportTypeContainer.getChildAt(i);
            String val = ((AutoCompleteTextView) row.findViewById(R.id.subject_auto_complete)).getText().toString();
            if (!val.isEmpty()) {
                if (uniqueSupport.contains(val)) supportDuplicate = true;
                uniqueSupport.add(val);
                selectedSupportTypes.add(val);
            }
        }

        if (supportDuplicate) {
            Toast.makeText(this, "Remove duplicate support types.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedSupportTypes.isEmpty()) {
            Toast.makeText(this, "Select at least one support type.", Toast.LENGTH_SHORT).show();
            return;
        }

        saveButton.setEnabled(false);
        Map<String, Object> updates = new HashMap<>();
        updates.put("grades", level);
        updates.put("interests", allInterests);
        updates.put("studyPreference", mode);
        updates.put("assistanceFrequency", frequency);
        updates.put("supportTypes", selectedSupportTypes);
        updates.put("profileCompleted", true);

        mDatabase.child("Users").child(userId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(StudentProfileActivity.this, "Preferences saved!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(StudentProfileActivity.this, AcademicDetailsActivity.class);
                    intent.putExtra("LEVEL_OF_STUDY", level);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    saveButton.setEnabled(true);
                    Toast.makeText(StudentProfileActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
