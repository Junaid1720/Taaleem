package com.example.loginpageforproject;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SignupActivity extends AppCompatActivity {

    private static final String TAG = "SignupActivity";

    private EditText nameEditText, emailEditText, passwordEditText, experienceEditText;
    private AutoCompleteTextView categoryAutoComplete, subjectAutoComplete, gradesAutoComplete;
    private TextInputLayout subjectLayout, experienceLayout, nameLayout, emailLayout, gradesLayout;
    private LinearLayout teacherFieldsContainer;
    private TextView titleTextView, subtitleTextView;
    private Button signupButton;
    private String userRole;
    private Map<String, List<String>> categoryToSubjectsMap;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        // ✅ Disables reCAPTCHA verification for development (remove before production release)
        mAuth.getFirebaseAuthSettings().setAppVerificationDisabledForTesting(true);

        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            Log.e(TAG, "Database Error", e);
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        nameEditText = findViewById(R.id.name);
        emailEditText = findViewById(R.id.email);
        passwordEditText = findViewById(R.id.password);
        signupButton = findViewById(R.id.signup_button);
        titleTextView = findViewById(R.id.signup_title);
        subtitleTextView = findViewById(R.id.signup_subtitle);
        teacherFieldsContainer = findViewById(R.id.teacher_fields);
        categoryAutoComplete = findViewById(R.id.category_autocomplete);
        subjectAutoComplete = findViewById(R.id.subject_autocomplete);
        subjectLayout = findViewById(R.id.subject_dropdown_layout);
        nameLayout = findViewById(R.id.name_layout);
        emailLayout = findViewById(R.id.email_layout);
        experienceLayout = findViewById(R.id.experience_layout);
        gradesLayout = findViewById(R.id.grades_layout);
        gradesAutoComplete = findViewById(R.id.grades_autocomplete);
        experienceEditText = findViewById(R.id.experience);

        userRole = getIntent().getStringExtra("USER_ROLE");
        setupData();

        if ("teacher".equals(userRole)) {
            teacherFieldsContainer.setVisibility(View.VISIBLE);
            titleTextView.setText("Teacher Registration");
            signupButton.setText("Next");
            setupDropdowns();
        } else {
            teacherFieldsContainer.setVisibility(View.GONE);
            titleTextView.setText("Student Registration");
        }

        signupButton.setOnClickListener(v -> {
            if (checkPlayServices()) {
                if (isNetworkAvailable()) {
                    performSignup();
                } else {
                    Toast.makeText(this, "No Internet Connection.", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private boolean checkPlayServices() {
        GoogleApiAvailability apiAvailability = GoogleApiAvailability.getInstance();
        int resultCode = apiAvailability.isGooglePlayServicesAvailable(this);
        if (resultCode != ConnectionResult.SUCCESS) {
            if (apiAvailability.isUserResolvableError(resultCode)) {
                android.app.Dialog dialog = apiAvailability.getErrorDialog(this, resultCode, 9000);
                if (dialog != null) dialog.show();
            } else {
                Toast.makeText(this, "Google Play Services are required.", Toast.LENGTH_LONG).show();
            }
            return false;
        }
        return true;
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) return false;

        android.net.Network network = connectivityManager.getActiveNetwork();
        if (network == null) return false;
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
        return capabilities != null && (
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }

    private void performSignup() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String experienceStr = experienceEditText.getText().toString().trim();

        // ✅ Reset Errors
        nameLayout.setError(null);
        emailLayout.setError(null);
        experienceLayout.setError(null);

        // ✅ Basic Empty Check
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Name Validation: No numbers or special characters allowed
        if (!name.matches("^[a-zA-Z\\s]+$")) {
            nameLayout.setError("Name must only contain letters and spaces");
            return;
        }

        // ✅ Email Validation
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError("Please enter a valid email address");
            return;
        }

        int yearsOfExp = 0;
        if ("teacher".equals(userRole)) {
            if (experienceStr.isEmpty()) {
                experienceLayout.setError("Years of experience is required");
                return;
            }
            try {
                yearsOfExp = Integer.parseInt(experienceStr);
                if (yearsOfExp < 0) {
                    experienceLayout.setError("Experience must be a positive number");
                    return;
                }
                experienceLayout.setError(null);
            } catch (NumberFormatException e) {
                experienceLayout.setError("Invalid number");
                return;
            }

            // For teachers, navigate to AboutMeActivity instead of ScheduleActivity
            Intent intent = new Intent(SignupActivity.this, AboutMeActivity.class);
            intent.putExtra("USER_NAME", name);
            intent.putExtra("USER_EMAIL", email);
            intent.putExtra("USER_PASSWORD", password);
            intent.putExtra("USER_ROLE", userRole);
            intent.putExtra("TEACHING_CATEGORY", categoryAutoComplete.getText().toString());
            intent.putExtra("TEACHING_SUBJECT", subjectAutoComplete.getText().toString());
            intent.putExtra("GRADES", gradesAutoComplete.getText().toString());
            intent.putExtra("EXPERIENCE", experienceStr); // Pass as String
            startActivity(intent);
            return;
        }

        signupButton.setEnabled(false);
        Toast.makeText(this, "Creating account...", Toast.LENGTH_SHORT).show();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String userId = mAuth.getCurrentUser().getUid();
                        saveUserToDatabase(userId, name, email, "0"); // Default as String
                    } else {
                        signupButton.setEnabled(true);
                        Exception e = task.getException();
                        Log.e(TAG, "Signup failed detail: ", e);
                        
                        String errorMsg = "Signup failed";
                        if (e instanceof FirebaseNetworkException) {
                            errorMsg = "Network error. Please check your emulator's internet connection and date/time settings.";
                        } else if (e != null) {
                            String message = e.getMessage();
                            if (message != null) {
                                if (message.contains("email")) {
                                    errorMsg = "This email is already registered.";
                                } else if (message.contains("password")) {
                                    errorMsg = "Password must be at least 6 characters.";
                                } else {
                                    errorMsg = message;
                                }
                            }
                        }
                        Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveUserToDatabase(String userId, String name, String email, String yearsOfExperience) {
        Map<String, Object> userProfile = new HashMap<>();
        userProfile.put("name", name);
        userProfile.put("email", email);
        userProfile.put("role", userRole);

        if ("teacher".equals(userRole)) {
            userProfile.put("teachingCategory", categoryAutoComplete.getText().toString());
            userProfile.put("teachingSubject", subjectAutoComplete.getText().toString());
            userProfile.put("grades", gradesAutoComplete.getText().toString());
            userProfile.put("yearsOfExperience", yearsOfExperience);
            userProfile.put("experience", yearsOfExperience);
        }

        mDatabase.child("Users").child(userId).setValue(userProfile)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(SignupActivity.this, "Registration successful!", Toast.LENGTH_LONG).show();
                    
                    Intent intent;
                    if ("teacher".equals(userRole)) {
                        intent = new Intent(SignupActivity.this, ScheduleActivity.class);
                        intent.putExtra("USER_ID", userId);
                    } else {
                        intent = new Intent(SignupActivity.this, MainActivity.class);
                        Toast.makeText(SignupActivity.this, "Please login.", Toast.LENGTH_LONG).show();
                    }

                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    signupButton.setEnabled(true);
                    Toast.makeText(SignupActivity.this, "Data not saved: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setupData() {
        categoryToSubjectsMap = new HashMap<>();
        categoryToSubjectsMap.put("Core Academic", Arrays.asList("Mathematics", "Physics", "Chemistry", "Biology", "English", "Arabic"));
        categoryToSubjectsMap.put("School & Exam Support", Arrays.asList("Exam Preparation", "Homework Help", "Study Skills"));
        categoryToSubjectsMap.put("Skills & Tech", Arrays.asList("Coding", "Computer Science", "Microsoft Office"));
        categoryToSubjectsMap.put("Languages", Arrays.asList("French", "Hindi/Urdu", "Chinese"));
        categoryToSubjectsMap.put("Personal Development", Arrays.asList("Public Speaking", "Time Management", "Career Guidance"));
    }

    private void setupDropdowns() {
        // Setup Category Adapter
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, new ArrayList<>(categoryToSubjectsMap.keySet()));
        categoryAutoComplete.setAdapter(categoryAdapter);

        // Setup Grades Adapter
        List<String> gradesList = Arrays.asList("Grade 1-5", "Grade 6-9", "Grade 10-12", "University", "All Levels");
        ArrayAdapter<String> gradesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, gradesList);
        gradesAutoComplete.setAdapter(gradesAdapter);

        categoryAutoComplete.setOnItemClickListener((p, v, pos, id) -> {
            String selectedCategory = categoryAdapter.getItem(pos);
            List<String> subjects = categoryToSubjectsMap.get(selectedCategory);
            
            // Handle Subjects
            if (subjects != null) {
                subjectLayout.setEnabled(true);
                subjectAutoComplete.setText("");
                subjectAutoComplete.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, subjects));
            }

            // Handle Grades: Only show for "Core Academic"
            if ("Core Academic".equals(selectedCategory)) {
                gradesLayout.setVisibility(View.VISIBLE);
                gradesAutoComplete.setText("");
            } else {
                gradesLayout.setVisibility(View.GONE);
                gradesAutoComplete.setText(""); // Clear value for non-core teachers
            }
        });
    }
}