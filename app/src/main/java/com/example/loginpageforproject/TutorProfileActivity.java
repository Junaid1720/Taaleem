package com.example.loginpageforproject;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TutorProfileActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "booking_notifications";
    private RecyclerView reviewsRecycler;
    private ReviewAdapter reviewAdapter;
    private List<Review> reviewList;
    private TextView avgRatingTxt, noReviewsTxt;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutor_profile);

        setupNavigation();
        createNotificationChannel();

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        reviewsRecycler = findViewById(R.id.tutor_reviews_recycler);
        avgRatingTxt = findViewById(R.id.tutor_average_rating);
        noReviewsTxt = findViewById(R.id.no_reviews_text);

        reviewList = new ArrayList<>();
        reviewAdapter = new ReviewAdapter(reviewList);
        reviewsRecycler.setLayoutManager(new LinearLayoutManager(this));
        reviewsRecycler.setAdapter(reviewAdapter);

        User tutor = (User) getIntent().getSerializableExtra("TUTOR_DATA");

        if (tutor != null) {
            loadReviews(tutor.getUid());
            TextView nameText = findViewById(R.id.profile_name);
            TextView subjectText = findViewById(R.id.profile_subject);
            TextView aboutText = findViewById(R.id.profile_about);
            TextView qualificationsText = findViewById(R.id.profile_qualifications);
            TextView experienceText = findViewById(R.id.profile_experience);
            LinearLayout availabilityContainer = findViewById(R.id.profile_availability_container);

            nameText.setText(tutor.getName());
            subjectText.setText(tutor.getTeachingSubject() + " (" + tutor.getGrades() + ")");
            aboutText.setText(tutor.getAboutMe());
            qualificationsText.setText(tutor.getQualifications());
            experienceText.setText(tutor.getYearsOfExperience() + " years");

            // Display Availability
            if (tutor.getSchedule() != null && tutor.getSchedule().availability != null) {
                for (Map.Entry<String, List<User.TimeSlot>> entry : tutor.getSchedule().availability.entrySet()) {
                    TextView dayText = new TextView(this);
                    dayText.setText(entry.getKey() + ":");
                    dayText.setTypeface(null, android.graphics.Typeface.BOLD);
                    dayText.setPadding(0, 10, 0, 0);
                    availabilityContainer.addView(dayText);

                    for (User.TimeSlot slot : entry.getValue()) {
                        TextView slotText = new TextView(this);
                        slotText.setText("  • " + slot.from + " - " + slot.to);
                        availabilityContainer.addView(slotText);
                    }
                }
            } else {
                TextView noAvailability = new TextView(this);
                noAvailability.setText("No availability data provided.");
                availabilityContainer.addView(noAvailability);
            }

            findViewById(R.id.book_lesson_button).setOnClickListener(v -> showBookingDialog(tutor));

            findViewById(R.id.chat_with_tutor_button).setOnClickListener(v -> {
                Intent intent = new Intent(TutorProfileActivity.this, ChatRoomActivity.class);
                intent.putExtra("RECEIVER_ID", tutor.getUid());
                intent.putExtra("RECEIVER_NAME", tutor.getName());
                startActivity(intent);
            });

            findViewById(R.id.btn_rate_tutor_direct).setOnClickListener(v -> {
                showRateDialog(tutor);
            });

            // ✅ Add Report Button Logic
            View reportBtn = findViewById(R.id.btn_report_tutor);
            if (reportBtn != null) {
                reportBtn.setOnClickListener(v -> ReportUtils.showReportDialog(this, tutor.getUid(), tutor.getName()));
            }
        }
    }

    private void showRateDialog(User tutor) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_rate_teacher, null);
        builder.setView(view);

        TextView nameTxt = view.findViewById(R.id.rate_tutor_name);
        RatingBar ratingBar = view.findViewById(R.id.input_rating_bar);
        TextInputEditText reviewEdit = view.findViewById(R.id.input_review_text);
        Button submitBtn = view.findViewById(R.id.btn_submit_rating);
        Button cancelBtn = view.findViewById(R.id.btn_cancel_rating);

        nameTxt.setText("Tutor: " + tutor.getName());
        AlertDialog dialog = builder.create();

        submitBtn.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String reviewText = reviewEdit.getText().toString().trim();

            if (rating == 0) {
                Toast.makeText(this, "Please select a star rating", Toast.LENGTH_SHORT).show();
                return;
            }

            submitReview(tutor.getUid(), "direct_rating", rating, reviewText, dialog);
        });

        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void submitReview(String tutorId, String sessionId, float rating, String reviewText, AlertDialog dialog) {
        String currentUserId = FirebaseAuth.getInstance().getUid();
        if (currentUserId == null) return;

        // Fetch student name to save with review
        mDatabase.child("Users").child(currentUserId).child("name")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String studentName = snapshot.getValue(String.class);
                        if (studentName == null) studentName = "Anonymous Student";

                        String reviewId = mDatabase.child("Reviews").child(tutorId).push().getKey();
                        Review review = new Review(reviewId, tutorId, currentUserId, studentName,
                                sessionId, rating, reviewText, System.currentTimeMillis());

                        mDatabase.child("Reviews").child(tutorId).child(reviewId).setValue(review)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(TutorProfileActivity.this, "Review submitted! Thank you.", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                });
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadReviews(String teacherId) {
        mDatabase.child("Reviews").child(teacherId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reviewList.clear();
                float totalRating = 0;
                int count = 0;

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Review review = ds.getValue(Review.class);
                    if (review != null) {
                        reviewList.add(review);
                        totalRating += review.rating;
                        count++;
                    }
                }

                reviewAdapter.notifyDataSetChanged();
                
                if (count > 0) {
                    float avg = totalRating / count;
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

    private void showBookingDialog(User tutor) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_book_lesson, null);
        builder.setView(dialogView);

        TextView tutorNameText = dialogView.findViewById(R.id.booking_tutor_name);
        AutoCompleteTextView slotSpinner = dialogView.findViewById(R.id.slot_selector_spinner);
        Button confirmBtn = dialogView.findViewById(R.id.confirm_booking_button);

        tutorNameText.setText("Tutor: " + tutor.getName());

        // Prepare slots list
        List<String> formattedSlots = new ArrayList<>();
        if (tutor.getSchedule() != null && tutor.getSchedule().availability != null) {
            for (Map.Entry<String, List<User.TimeSlot>> entry : tutor.getSchedule().availability.entrySet()) {
                for (User.TimeSlot slot : entry.getValue()) {
                    formattedSlots.add(entry.getKey() + ": " + slot.from + " - " + slot.to);
                }
            }
        }

        if (formattedSlots.isEmpty()) {
            Toast.makeText(this, "No slots available for booking.", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, formattedSlots);
        slotSpinner.setAdapter(adapter);

        AlertDialog dialog = builder.create();

        confirmBtn.setOnClickListener(v -> {
            String selectedSlot = slotSpinner.getText().toString();
            if (selectedSlot.isEmpty() || selectedSlot.equals("Available Slots")) {
                Toast.makeText(this, "Please select a time slot", Toast.LENGTH_SHORT).show();
                return;
            }

            saveBookingToFirebase(tutor, selectedSlot, dialog);
        });

        dialog.show();
    }

    private void saveBookingToFirebase(User tutor, String slot, AlertDialog dialog) {
        String studentId = FirebaseAuth.getInstance().getUid();
        if (studentId == null) return;

        DatabaseReference dbRefTemp;
        try {
            dbRefTemp = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            dbRefTemp = FirebaseDatabase.getInstance().getReference();
        }
        final DatabaseReference dbRef = dbRefTemp;

        // Fetch student name first to save it in booking
        dbRef.child("Users").child(studentId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User student = snapshot.getValue(User.class);
                String studentName = (student != null) ? student.getName() : "Unknown Student";

                String bookingId = dbRef.child("Bookings").push().getKey();
                Map<String, Object> bookingData = new HashMap<>();
                String finalBookingId = bookingId != null ? bookingId : String.valueOf(System.currentTimeMillis());

                bookingData.put("tutorName", tutor.getName());
                bookingData.put("tutorId", tutor.getUid());
                bookingData.put("tutorEmail", tutor.getEmail());
                bookingData.put("tutorTeamsLink", tutor.getTeamsLink());
                bookingData.put("subject", tutor.getTeachingSubject()); // ✅ Added subject for analytics
                bookingData.put("slot", slot);
                bookingData.put("studentId", studentId);
                bookingData.put("studentName", studentName); // ✅ Added student name
                bookingData.put("status", "Confirmed");
                bookingData.put("timestamp", System.currentTimeMillis());

                dbRef.child("Bookings").child(finalBookingId).setValue(bookingData)
                        .addOnSuccessListener(aVoid -> {
                            dialog.dismiss();
                            showSuccessNotification(tutor.getName(), slot);
                            Toast.makeText(TutorProfileActivity.this, "Lesson booked successfully!", Toast.LENGTH_LONG).show();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(TutorProfileActivity.this, "Booking failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TutorProfileActivity.this, "Error fetching student info", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showSuccessNotification(String tutorName, String slot) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Lesson Confirmed!")
                .setContentText("Your lesson with " + tutorName + " at " + slot + " is booked.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(1, builder.build());
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Booking Notifications";
            String description = "Notifications for lesson bookings";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = (NotificationManager) getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}
