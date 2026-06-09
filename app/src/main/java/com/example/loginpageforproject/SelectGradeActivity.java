package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class SelectGradeActivity extends AppCompatActivity {

    private String selectedSubject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_grade);

        setupNavigation();

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        selectedSubject = getIntent().getStringExtra("SELECTED_SUBJECT");
        TextView subtitle = findViewById(R.id.subject_subtitle);
        if (selectedSubject != null) {
            subtitle.setText(selectedSubject);
        }

        RecyclerView recyclerView = findViewById(R.id.grade_recycler_view);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        List<Grade> grades = new ArrayList<>();
        grades.add(new Grade("Grade 1-5", R.drawable.ic_academic));
        grades.add(new Grade("Grade 6-9", R.drawable.ic_academic));
        grades.add(new Grade("Grade 10-12", R.drawable.ic_academic));
        grades.add(new Grade("University", R.drawable.ic_academic));
        grades.add(new Grade("All Levels", R.drawable.ic_academic));

        GradeAdapter adapter = new GradeAdapter(grades, grade -> {
            Intent intent = new Intent(this, TutorListActivity.class);
            intent.putExtra("SELECTED_SUBJECT", selectedSubject);
            intent.putExtra("SELECTED_GRADE", grade.getRange());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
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
}
