package com.example.loginpageforproject;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class RoleSelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        MaterialCardView studentCard = findViewById(R.id.student_card);
        MaterialCardView teacherCard = findViewById(R.id.teacher_card);

        studentCard.setOnClickListener(v -> navigateToSignup("student"));
        teacherCard.setOnClickListener(v -> navigateToSignup("teacher"));
    }

    private void navigateToSignup(String role) {
        // Save role locally
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putString("USER_ROLE", role);
        editor.apply();

        // Go to Signup screen
        Intent intent = new Intent(this, SignupActivity.class);
        intent.putExtra("USER_ROLE", role);
        startActivity(intent);
    }
}