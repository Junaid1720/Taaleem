package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        MaterialCardView userMgmt = findViewById(R.id.card_user_mgmt);
        MaterialCardView sessionMgmt = findViewById(R.id.card_session_mgmt);
        MaterialCardView analytics = findViewById(R.id.card_analytics);
        MaterialCardView reports = findViewById(R.id.card_reports);
        Button logout = findViewById(R.id.btn_admin_logout);

        userMgmt.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminUserActivity.class));
        });

        sessionMgmt.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminSessionActivity.class));
        });

        analytics.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminAnalyticsActivity.class));
        });

        reports.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminReportsActivity.class));
        });

        logout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
