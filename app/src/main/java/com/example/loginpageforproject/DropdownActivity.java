package com.example.loginpageforproject;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DropdownActivity extends AppCompatActivity {

    private AutoCompleteTextView categoryAutoComplete;
    private AutoCompleteTextView subjectAutoComplete;
    private TextInputLayout subjectLayout;
    private Map<String, List<String>> categoryToSubjectsMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dropdown);

        categoryAutoComplete = findViewById(R.id.category_autocomplete);
        subjectAutoComplete = findViewById(R.id.subject_autocomplete);
        subjectLayout = findViewById(R.id.subject_dropdown_layout);
        Button saveButton = findViewById(R.id.save_button);

        setupData();
        setupCategoryDropdown();

        saveButton.setOnClickListener(v -> {
            String selectedCategory = categoryAutoComplete.getText().toString();
            String selectedSubject = subjectAutoComplete.getText().toString();
            if (selectedCategory.isEmpty() || selectedSubject.isEmpty()) {
                Toast.makeText(this, "Please select both category and subject", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Saved: " + selectedSubject, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupData() {
        categoryToSubjectsMap = new HashMap<>();

        List<String> coreAcademic = new ArrayList<>();
        coreAcademic.add("Mathematics");
        coreAcademic.add("Physics");
        coreAcademic.add("Chemistry");
        coreAcademic.add("Biology");
        coreAcademic.add("English");
        coreAcademic.add("Arabic");

        List<String> schoolSupport = new ArrayList<>();
        schoolSupport.add("Exam Preparation");
        schoolSupport.add("Homework Help");
        schoolSupport.add("Study Skills");

        List<String> skillsTech = new ArrayList<>();
        skillsTech.add("Coding");
        skillsTech.add("Computer Science");
        skillsTech.add("Microsoft Office");

        List<String> languages = new ArrayList<>();
        languages.add("French");
        languages.add("Hindi/Urdu");
        languages.add("Chinese");

        List<String> personalDev = new ArrayList<>();
        personalDev.add("Public Speaking");
        personalDev.add("Time Management");
        personalDev.add("Career Guidance");

        categoryToSubjectsMap.put("Core Academic", coreAcademic);
        categoryToSubjectsMap.put("School & Exam Support", schoolSupport);
        categoryToSubjectsMap.put("Skills & Tech", skillsTech);
        categoryToSubjectsMap.put("Languages", languages);
        categoryToSubjectsMap.put("Personal Development", personalDev);
    }

    private void setupCategoryDropdown() {
        List<String> categories = new ArrayList<>(categoryToSubjectsMap.keySet());
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        categoryAutoComplete.setAdapter(categoryAdapter);

        categoryAutoComplete.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCategory = (String) parent.getItemAtPosition(position);
            updateSubjectDropdown(selectedCategory);
        });
    }

    private void updateSubjectDropdown(String category) {
        List<String> subjects = categoryToSubjectsMap.get(category);
        if (subjects != null) {
            subjectLayout.setEnabled(true);
            subjectAutoComplete.setText(""); 
            ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, subjects);
            subjectAutoComplete.setAdapter(subjectAdapter);
        }
    }
}