package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class SubcategoriesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subcategories);

        setupNavigation();

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        TextView header = findViewById(R.id.subcategory_header);
        ListView listView = findViewById(R.id.subcategories_list);

        String categoryTitle = getIntent().getStringExtra("CATEGORY_TITLE");
        if (categoryTitle != null) {
            header.setText(categoryTitle);
        }

        List<String> subcategories = getSubcategories(categoryTitle);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, subcategories);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedSubject = subcategories.get(position);
                
                if ("Core Academic".equals(categoryTitle)) {
                    Intent intent = new Intent(SubcategoriesActivity.this, SelectGradeActivity.class);
                    intent.putExtra("SELECTED_SUBJECT", selectedSubject);
                    startActivity(intent);
                } else {
                    Intent intent = new Intent(SubcategoriesActivity.this, TutorListActivity.class);
                    intent.putExtra("SELECTED_SUBJECT", selectedSubject);
                    startActivity(intent);
                }
            }
        });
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

    private List<String> getSubcategories(String category) {
        List<String> list = new ArrayList<>();
        if (category == null) return list;

        switch (category) {
            case "Core Academic":
                list.add("Mathematics");
                list.add("Physics");
                list.add("Chemistry");
                list.add("Biology");
                list.add("English");
                list.add("Arabic");
                break;
            case "School & Exam":
                list.add("SAT Preparation");
                list.add("IELTS/TOEFL");
                list.add("GCSE Revision");
                list.add("Homework Help");
                list.add("Study Planning");
                break;
            case "Skills & Tech":
                list.add("Python Programming");
                list.add("Java Development");
                list.add("Web Development (HTML/CSS)");
                list.add("Data Science");
                list.add("Microsoft Excel");
                break;
            case "Languages":
                list.add("French");
                list.add("Spanish");
                list.add("German");
                list.add("Chinese (Mandarin)");
                list.add("Urdu/Hindi");
                break;
            case "Personal Development":
                list.add("Public Speaking");
                list.add("Time Management");
                list.add("Leadership Skills");
                list.add("Career Coaching");
                break;
            default:
                list.add("General Tutoring");
                break;
        }
        return list;
    }
}
