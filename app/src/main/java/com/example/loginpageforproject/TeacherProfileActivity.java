package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TeacherProfileActivity extends AppCompatActivity {

    private TextInputEditText teamsLinkEditText;
    private TextInputLayout teamsLinkLayout;
    private TextView infoDisplay, avgRatingTxt, noReviewsTxt;
    private Button saveButton, logoutButton;
    private RecyclerView reviewsRecycler;
    private ReviewAdapter reviewAdapter;
    private List<Review> reviewList;

    private DatabaseReference mDatabase;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_profile);

        userId = FirebaseAuth.getInstance().getUid();
        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        teamsLinkEditText = findViewById(R.id.edit_teams_link_edit_text);
        teamsLinkLayout = findViewById(R.id.edit_teams_link_layout);
        infoDisplay = findViewById(R.id.teacher_info_display);
        avgRatingTxt = findViewById(R.id.teacher_avg_rating_display);
        noReviewsTxt = findViewById(R.id.teacher_no_reviews_text);
        saveButton = findViewById(R.id.save_teacher_profile_button);
        logoutButton = findViewById(R.id.teacher_logout_button);
        reviewsRecycler = findViewById(R.id.teacher_reviews_recycler);

        reviewList = new ArrayList<>();
        reviewAdapter = new ReviewAdapter(reviewList);
        reviewsRecycler.setLayoutManager(new LinearLayoutManager(this));
        reviewsRecycler.setAdapter(reviewAdapter);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        loadProfile();
        loadMyReviews();

        setupNavigation();

        saveButton.setOnClickListener(v -> saveProfile());
        logoutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(TeacherProfileActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadMyReviews() {
        if (userId == null) return;
        mDatabase.child("Reviews").child(userId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reviewList.clear();
                float totalRatingValue = 0;
                int count = 0;
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Review r = ds.getValue(Review.class);
                    if (r != null) {
                        reviewList.add(r);
                        totalRatingValue += r.rating;
                        count++;
                    }
                }
                reviewAdapter.notifyDataSetChanged();
                if (count > 0) {
                    float avg = totalRatingValue / count;
                    avgRatingTxt.setText(String.format(Locale.getDefault(), "⭐ %.1f (%d Reviews)", avg, count));
                    noReviewsTxt.setVisibility(View.GONE);
                } else {
                    avgRatingTxt.setText("⭐ 0.0 (0 Reviews)");
                    noReviewsTxt.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadProfile() {
        if (userId == null) return;
        mDatabase.child("Users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    if (user.getTeamsLink() != null) {
                        teamsLinkEditText.setText(user.getTeamsLink());
                    }
                    String info = "Name: " + user.getName() + "\n" +
                            "Subject: " + user.getTeachingSubject() + "\n" +
                            "Experience: " + user.getYearsOfExperience() + " years";
                    infoDisplay.setText(info);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void saveProfile() {
        String link = teamsLinkEditText.getText().toString().trim();
        if (!link.isEmpty() && !android.util.Patterns.WEB_URL.matcher(link).matches()) {
            teamsLinkLayout.setError("Invalid URL");
            return;
        }

        saveButton.setEnabled(false);
        mDatabase.child("Users").child(userId).child("teamsLink").setValue(link)
                .addOnSuccessListener(aVoid -> {
                    saveButton.setEnabled(true);
                    Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    saveButton.setEnabled(true);
                    Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void setupNavigation() {
        BottomNavigationView nav = findViewById(R.id.teacher_bottom_navigation);
        if (nav == null) return;
        nav.setSelectedItemId(R.id.nav_profile);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, DashboardActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_chat) {
                startActivity(new Intent(this, ChatActivity.class));
                return true;
            }
            return id == R.id.nav_profile;
        });
    }
}
