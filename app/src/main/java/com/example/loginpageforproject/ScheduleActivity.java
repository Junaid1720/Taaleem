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
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public class ScheduleActivity extends AppCompatActivity {

    private AutoCompleteTextView timezoneSpinner;
    private LinearLayout daysContainer;
    private Button saveButton;
    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;

    // Data from SignupActivity and AboutMeActivity
    private String name, email, password, role, category, subject, grades, aboutMe, qualifications, teamsLink, experience;

    private final String[] daysOfWeek = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
    private final String[] timeOptions = {"08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "12:00", "12:30", "13:00", "13:30", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30", "17:00", "17:30", "18:00", "18:30", "19:00", "19:30", "20:00", "20:30", "21:00", "21:30", "22:00", "22:30", "23:00", "23:30", "00:00"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        mAuth = FirebaseAuth.getInstance();
        
        // Retrieve data from Intent
        Intent intent = getIntent();
        name = intent.getStringExtra("USER_NAME");
        email = intent.getStringExtra("USER_EMAIL");
        password = intent.getStringExtra("USER_PASSWORD");
        role = intent.getStringExtra("USER_ROLE");
        category = intent.getStringExtra("TEACHING_CATEGORY");
        subject = intent.getStringExtra("TEACHING_SUBJECT");
        grades = intent.getStringExtra("GRADES");
        aboutMe = intent.getStringExtra("ABOUT_ME");
        qualifications = intent.getStringExtra("QUALIFICATIONS");
        teamsLink = intent.getStringExtra("TEAMS_LINK");
        experience = intent.getStringExtra("EXPERIENCE");

        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        timezoneSpinner = findViewById(R.id.timezone_spinner);
        daysContainer = findViewById(R.id.days_container);
        saveButton = findViewById(R.id.save_schedule_button);
        saveButton.setText("Sign Up");

        findViewById(R.id.btn_back_right).setOnClickListener(v -> finish());

        setupTimezoneSpinner();
        setupDaysList();

        saveButton.setOnClickListener(v -> performFinalSignup());
    }

    private void setupTimezoneSpinner() {
        // Curated list of major timezones to keep it simple
        String[] curatedTimezones = {
                "GMT-12:00 (International Date Line)",
                "GMT-11:00 (Samoa)",
                "GMT-10:00 (Hawaii)",
                "GMT-09:00 (Alaska)",
                "GMT-08:00 (Pacific Time - LA, Vancouver)",
                "GMT-07:00 (Mountain Time - Denver, Phoenix)",
                "GMT-06:00 (Central Time - Chicago, Mexico City)",
                "GMT-05:00 (Eastern Time - NY, Toronto)",
                "GMT-04:00 (Atlantic Time - Halifax, Santiago)",
                "GMT-03:00 (Brazil - Brasilia, Buenos Aires)",
                "GMT-02:00 (Mid-Atlantic)",
                "GMT-01:00 (Azores, Cape Verde)",
                "GMT+00:00 (London, Dublin, Lisbon, Casablanca)",
                "GMT+01:00 (Berlin, Paris, Rome, Madrid, Lagos)",
                "GMT+02:00 (Cairo, Johannesburg, Jerusalem)",
                "GMT+03:00 (Moscow, Riyadh, Nairobi, Istanbul)",
                "GMT+04:00 (Dubai, Abu Dhabi, Baku, Muscat)",
                "GMT+05:00 (Karachi, Islamabad, Tashkent)",
                "GMT+05:30 (Mumbai, New Delhi, Colombo)",
                "GMT+06:00 (Dhaka, Almaty)",
                "GMT+07:00 (Bangkok, Jakarta, Ho Chi Minh)",
                "GMT+08:00 (Beijing, Singapore, HK, Perth, Taipei)",
                "GMT+09:00 (Tokyo, Seoul)",
                "GMT+10:00 (Sydney, Melbourne, Port Moresby)",
                "GMT+11:00 (Solomon Is., New Caledonia)",
                "GMT+12:00 (Auckland, Fiji)",
                "GMT+13:00 (Tonga)"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, curatedTimezones);
        timezoneSpinner.setAdapter(adapter);
        
        // Default to a common timezone or prompt
        timezoneSpinner.setText("Select your timezone", false);
    }

    private void setupDaysList() {
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String day : daysOfWeek) {
            View dayView = inflater.inflate(R.layout.item_schedule_day, daysContainer, false);
            CheckBox dayCheckbox = dayView.findViewById(R.id.day_checkbox);
            dayCheckbox.setText(day);

            LinearLayout detailsContainer = dayView.findViewById(R.id.day_details_container);
            LinearLayout slotsList = dayView.findViewById(R.id.slots_list);
            TextView addSlotButton = dayView.findViewById(R.id.add_another_slot);

            dayCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                detailsContainer.setVisibility(isChecked ? View.VISIBLE : View.GONE);
                if (isChecked && slotsList.getChildCount() == 0) {
                    addTimeSlot(slotsList);
                }
            });

            addSlotButton.setOnClickListener(v -> addTimeSlot(slotsList));

            daysContainer.addView(dayView);
        }
    }

    private void addTimeSlot(LinearLayout container) {
        View slotView = LayoutInflater.from(this).inflate(R.layout.item_time_slot, container, false);
        AutoCompleteTextView fromTime = slotView.findViewById(R.id.from_time);
        AutoCompleteTextView toTime = slotView.findViewById(R.id.to_time);
        ImageButton deleteBtn = slotView.findViewById(R.id.delete_slot);

        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, timeOptions);
        fromTime.setAdapter(timeAdapter);
        toTime.setAdapter(timeAdapter);

        deleteBtn.setOnClickListener(v -> {
            container.removeView(slotView);
            if (container.getChildCount() == 0) {
                View parent = (View) container.getParent().getParent();
                CheckBox cb = parent.findViewById(R.id.day_checkbox);
                cb.setChecked(false);
            }
        });

        container.addView(slotView);
    }

    private void performFinalSignup() {
        String selectedTimezone = timezoneSpinner.getText().toString();
        if (selectedTimezone.equals("Select Timezone") || selectedTimezone.isEmpty()) {
            Toast.makeText(this, "Please select a timezone", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean atLeastOneDaySelected = false;
        for (int i = 0; i < daysContainer.getChildCount(); i++) {
            if (((CheckBox) daysContainer.getChildAt(i).findViewById(R.id.day_checkbox)).isChecked()) {
                atLeastOneDaySelected = true;
                break;
            }
        }

        if (!atLeastOneDaySelected) {
            Toast.makeText(this, "Please select at least one day of availability", Toast.LENGTH_SHORT).show();
            return;
        }

        saveButton.setEnabled(false);
        Toast.makeText(this, "Creating your teacher account...", Toast.LENGTH_SHORT).show();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String newUserId = mAuth.getCurrentUser().getUid();
                        saveAllDataToDatabase(newUserId, selectedTimezone);
                    } else {
                        saveButton.setEnabled(true);
                        String error = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                        Toast.makeText(this, "Signup failed: " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveAllDataToDatabase(String uid, String timezone) {
        Map<String, Object> userProfile = new HashMap<>();
        userProfile.put("name", name);
        userProfile.put("email", email);
        userProfile.put("role", role);
        userProfile.put("teachingCategory", category);
        userProfile.put("teachingSubject", subject);
        userProfile.put("grades", grades);
        userProfile.put("aboutMe", aboutMe);
        userProfile.put("qualifications", qualifications);
        userProfile.put("teamsLink", teamsLink);
        userProfile.put("yearsOfExperience", experience);
        userProfile.put("experience", experience);

        Map<String, Object> scheduleMap = new HashMap<>();
        scheduleMap.put("timezone", timezone);
        Map<String, Object> availability = new HashMap<>();

        for (int i = 0; i < daysContainer.getChildCount(); i++) {
            View dayView = daysContainer.getChildAt(i);
            CheckBox dayCheckbox = dayView.findViewById(R.id.day_checkbox);
            if (dayCheckbox.isChecked()) {
                String day = dayCheckbox.getText().toString();
                LinearLayout slotsList = dayView.findViewById(R.id.slots_list);
                List<Map<String, String>> slots = new ArrayList<>();
                for (int j = 0; j < slotsList.getChildCount(); j++) {
                    View slotView = slotsList.getChildAt(j);
                    Map<String, String> slot = new HashMap<>();
                    slot.put("from", ((AutoCompleteTextView) slotView.findViewById(R.id.from_time)).getText().toString());
                    slot.put("to", ((AutoCompleteTextView) slotView.findViewById(R.id.to_time)).getText().toString());
                    slots.add(slot);
                }
                availability.put(day, slots);
            }
        }
        scheduleMap.put("availability", availability);
        userProfile.put("schedule", scheduleMap);

        mDatabase.child("Users").child(uid).setValue(userProfile)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(ScheduleActivity.this, "Teacher account created successfully!", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(ScheduleActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    saveButton.setEnabled(true);
                    Toast.makeText(ScheduleActivity.this, "Data sync failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
