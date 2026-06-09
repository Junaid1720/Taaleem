package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AboutMeActivity extends AppCompatActivity {

    private TextInputEditText aboutMeEditText, qualificationsEditText, teamsLinkEditText;
    private TextInputLayout aboutMeLayout, qualificationsLayout, teamsLinkLayout;
    private Button nextButton;

    // Data from SignupActivity
    private String name, email, password, role, category, subject, grades, experience;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_me);

        // Retrieve data from Intent
        Intent intent = getIntent();
        name = intent.getStringExtra("USER_NAME");
        email = intent.getStringExtra("USER_EMAIL");
        password = intent.getStringExtra("USER_PASSWORD");
        role = intent.getStringExtra("USER_ROLE");
        category = intent.getStringExtra("TEACHING_CATEGORY");
        subject = intent.getStringExtra("TEACHING_SUBJECT");
        grades = intent.getStringExtra("GRADES");
        experience = intent.getStringExtra("EXPERIENCE");

        aboutMeEditText = findViewById(R.id.about_me_edit_text);
        aboutMeLayout = findViewById(R.id.about_me_layout);
        qualificationsEditText = findViewById(R.id.qualifications_edit_text);
        qualificationsLayout = findViewById(R.id.qualifications_layout);
        teamsLinkEditText = findViewById(R.id.teams_link_edit_text);
        teamsLinkLayout = findViewById(R.id.teams_link_layout);
        nextButton = findViewById(R.id.about_me_next_button);

        nextButton.setOnClickListener(v -> {
            String aboutMe = aboutMeEditText.getText().toString().trim();
            String qualifications = qualificationsEditText.getText().toString().trim();
            String teamsLink = teamsLinkEditText.getText().toString().trim();

            aboutMeLayout.setError(null);
            qualificationsLayout.setError(null);
            teamsLinkLayout.setError(null);

            if (aboutMe.isEmpty()) {
                aboutMeLayout.setError("Please tell us a bit about yourself");
                return;
            }

            if (aboutMe.length() < 20) {
                aboutMeLayout.setError("Please write at least 20 characters");
                return;
            }

            if (qualifications.isEmpty()) {
                qualificationsLayout.setError("Please provide your qualifications");
                return;
            }

            if (!teamsLink.isEmpty() && !android.util.Patterns.WEB_URL.matcher(teamsLink).matches()) {
                teamsLinkLayout.setError("Please provide a valid URL");
                return;
            }

            // Navigate to ScheduleActivity
            Intent nextIntent = new Intent(AboutMeActivity.this, ScheduleActivity.class);
            nextIntent.putExtra("USER_NAME", name);
            nextIntent.putExtra("USER_EMAIL", email);
            nextIntent.putExtra("USER_PASSWORD", password);
            nextIntent.putExtra("USER_ROLE", role);
            nextIntent.putExtra("TEACHING_CATEGORY", category);
            nextIntent.putExtra("TEACHING_SUBJECT", subject);
            nextIntent.putExtra("GRADES", grades);
            nextIntent.putExtra("EXPERIENCE", experience);
            nextIntent.putExtra("ABOUT_ME", aboutMe);
            nextIntent.putExtra("QUALIFICATIONS", qualifications);
            nextIntent.putExtra("TEAMS_LINK", teamsLink);
            startActivity(nextIntent);
        });
    }
}
