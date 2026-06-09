package com.example.loginpageforproject;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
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
import java.util.List;
import java.util.Map;

public class MyLessonsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private LessonsAdapter adapter;
    private List<Map<String, Object>> lessonsList;
    private DatabaseReference mDatabase;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_lessons);

        setupNavigation();

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        currentUserId = FirebaseAuth.getInstance().getUid();
        
        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        recyclerView = findViewById(R.id.lessons_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        lessonsList = new ArrayList<>();
        adapter = new LessonsAdapter(lessonsList);
        recyclerView.setAdapter(adapter);

        fetchMyBookings();
    }

    private void setupNavigation() {
        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        nav.setSelectedItemId(R.id.nav_lessons);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, CategoriesActivity.class));
                return true;
            } else if (id == R.id.nav_lessons) {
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

    private void fetchMyBookings() {
        if (currentUserId == null) return;

        mDatabase.child("Bookings").orderByChild("studentId").equalTo(currentUserId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        lessonsList.clear();
                        for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                            Map<String, Object> booking = (Map<String, Object>) postSnapshot.getValue();
                            if (booking != null) {
                                String status = (String) booking.get("status");
                                if (!"Cancelled".equals(status)) {
                                    booking.put("bookingId", postSnapshot.getKey());
                                    lessonsList.add(booking);
                                }
                            }
                        }
                        adapter.notifyDataSetChanged();
                        if (lessonsList.isEmpty()) {
                            Toast.makeText(MyLessonsActivity.this, "No bookings found.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(MyLessonsActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private class LessonsAdapter extends RecyclerView.Adapter<LessonsAdapter.LessonViewHolder> {
        private List<Map<String, Object>> lessons;
        public LessonsAdapter(List<Map<String, Object>> lessons) { this.lessons = lessons; }

        @NonNull
        @Override
        public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lesson_booking, parent, false);
            return new LessonViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
            Map<String, Object> booking = lessons.get(position);
            String bookingId = (String) booking.get("bookingId");
            String status = (String) booking.get("status");
            String tutorName = (String) booking.get("tutorName");
            String tutorId = (String) booking.get("tutorId");

            holder.tutorName.setText(tutorName);
            holder.slotText.setText((String) booking.get("slot"));
            holder.statusText.setText(status);

            if ("Cancelled".equals(status)) {
                holder.statusText.setTextColor(android.graphics.Color.RED);
                holder.statusText.setBackgroundColor(android.graphics.Color.parseColor("#FFEBEE"));
                holder.cancelButton.setVisibility(View.GONE);
                holder.joinButton.setVisibility(View.GONE);
                holder.rateButton.setVisibility(View.GONE);
            } else {
                holder.statusText.setTextColor(android.graphics.Color.parseColor("#388E3C"));
                holder.statusText.setBackgroundColor(android.graphics.Color.parseColor("#E8F5E9"));
                holder.cancelButton.setVisibility(View.VISIBLE);
                holder.rateButton.setVisibility(View.VISIBLE); // Let student rate confirmed lessons

                String savedBookingLink = (String) booking.get("tutorTeamsLink");

                if (tutorId != null) {
                    mDatabase.child("Users").child(tutorId).child("teamsLink")
                            .addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                    String latestLink = snapshot.getValue(String.class);
                                    if (latestLink != null && !latestLink.isEmpty()) {
                                        setupJoinButton(holder.joinButton, latestLink);
                                    } else if (savedBookingLink != null && !savedBookingLink.isEmpty()) {
                                        setupJoinButton(holder.joinButton, savedBookingLink);
                                    } else {
                                        holder.joinButton.setVisibility(View.GONE);
                                    }
                                }
                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {
                                    if (savedBookingLink != null && !savedBookingLink.isEmpty()) {
                                        setupJoinButton(holder.joinButton, savedBookingLink);
                                    } else {
                                        holder.joinButton.setVisibility(View.GONE);
                                    }
                                }
                            });
                } else if (savedBookingLink != null && !savedBookingLink.isEmpty()) {
                    setupJoinButton(holder.joinButton, savedBookingLink);
                } else {
                    holder.joinButton.setVisibility(View.GONE);
                }
            }

            holder.cancelButton.setOnClickListener(v -> {
                if (bookingId != null) {
                    mDatabase.child("Bookings").child(bookingId).removeValue()
                            .addOnSuccessListener(aVoid -> Toast.makeText(MyLessonsActivity.this, "Booking deleted", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(MyLessonsActivity.this, "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            });

            holder.rateButton.setOnClickListener(v -> {
                showRateDialog(tutorId, tutorName, bookingId);
            });
        }

        private void showRateDialog(String tutorId, String tutorName, String sessionId) {
            AlertDialog.Builder builder = new AlertDialog.Builder(MyLessonsActivity.this);
            View view = LayoutInflater.from(MyLessonsActivity.this).inflate(R.layout.dialog_rate_teacher, null);
            builder.setView(view);

            TextView nameTxt = view.findViewById(R.id.rate_tutor_name);
            RatingBar ratingBar = view.findViewById(R.id.input_rating_bar);
            TextInputEditText reviewEdit = view.findViewById(R.id.input_review_text);
            Button submitBtn = view.findViewById(R.id.btn_submit_rating);
            Button cancelBtn = view.findViewById(R.id.btn_cancel_rating);

            nameTxt.setText("Tutor: " + tutorName);
            AlertDialog dialog = builder.create();

            submitBtn.setOnClickListener(v -> {
                float rating = ratingBar.getRating();
                String reviewText = reviewEdit.getText().toString().trim();

                if (rating == 0) {
                    Toast.makeText(MyLessonsActivity.this, "Please select a star rating", Toast.LENGTH_SHORT).show();
                    return;
                }

                submitReview(tutorId, sessionId, rating, reviewText, dialog);
            });

            cancelBtn.setOnClickListener(v -> dialog.dismiss());
            dialog.show();
        }

        private void submitReview(String tutorId, String sessionId, float rating, String reviewText, AlertDialog dialog) {
            // Fetch student name to save with review
            mDatabase.child("Users").child(currentUserId).child("name")
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot nameSnapshot) {
                            String studentName = nameSnapshot.getValue(String.class);
                            if (studentName == null) studentName = "Anonymous Student";

                            String reviewId = mDatabase.child("Reviews").child(tutorId).push().getKey();
                            Review review = new Review(reviewId, tutorId, currentUserId, studentName,
                                    sessionId, rating, reviewText, System.currentTimeMillis());

                            mDatabase.child("Reviews").child(tutorId).child(reviewId).setValue(review)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(MyLessonsActivity.this, "Review submitted! Thank you.", Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                    });
                        }
                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });
        }

        private void setupJoinButton(Button button, String link) {
            button.setVisibility(View.VISIBLE);
            button.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(MyLessonsActivity.this, "Cannot open Teams link", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @Override
        public int getItemCount() { return lessons.size(); }

        class LessonViewHolder extends RecyclerView.ViewHolder {
            TextView tutorName, slotText, statusText;
            Button joinButton, cancelButton, rateButton;
            public LessonViewHolder(@NonNull View itemView) {
                super(itemView);
                tutorName = itemView.findViewById(R.id.lesson_tutor_name);
                slotText = itemView.findViewById(R.id.lesson_slot);
                statusText = itemView.findViewById(R.id.lesson_status);
                joinButton = itemView.findViewById(R.id.btn_join_teams);
                cancelButton = itemView.findViewById(R.id.btn_cancel_booking);
                rateButton = itemView.findViewById(R.id.btn_rate_lesson);
            }
        }
    }
}
