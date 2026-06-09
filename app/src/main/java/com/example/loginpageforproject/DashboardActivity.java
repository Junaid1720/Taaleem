package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    private TextView userNameTextView;
    private TextView userLocationTextView;
    private RecyclerView bookingsRecycler;
    private DashboardBookingsAdapter adapter;
    private List<Map<String, Object>> bookingsList;
    private DatabaseReference mDatabase;
    private String currentTeacherId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        currentTeacherId = FirebaseAuth.getInstance().getUid();
        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        userNameTextView = findViewById(R.id.user_name);
        userLocationTextView = findViewById(R.id.user_location);
        bookingsRecycler = findViewById(R.id.teacher_dashboard_bookings_recycler);

        findViewById(R.id.btn_back_right).setOnClickListener(v -> finish());

        bookingsRecycler.setLayoutManager(new LinearLayoutManager(this));
        bookingsList = new ArrayList<>();
        adapter = new DashboardBookingsAdapter(bookingsList);
        bookingsRecycler.setAdapter(adapter);

        Intent intent = getIntent();
        String userName = intent.getStringExtra("USER_NAME");
        String userLocation = intent.getStringExtra("USER_LOCATION");

        if (userName != null) userNameTextView.setText(userName);
        if (userLocation != null) userLocationTextView.setText(userLocation);

        setupNavigation();
        fetchMyBookings();
    }

    private void fetchMyBookings() {
        if (currentTeacherId == null) return;
        mDatabase.child("Bookings").orderByChild("tutorId").equalTo(currentTeacherId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        bookingsList.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Map<String, Object> booking = (Map<String, Object>) ds.getValue();
                            if (booking != null) bookingsList.add(booking);
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void setupNavigation() {
        BottomNavigationView nav = findViewById(R.id.teacher_bottom_navigation);
        nav.setSelectedItemId(R.id.nav_home);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_chat) {
                startActivity(new Intent(this, ChatActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, TeacherProfileActivity.class));
                return true;
            }
            return id == R.id.nav_home;
        });
    }

    private class DashboardBookingsAdapter extends RecyclerView.Adapter<DashboardBookingsAdapter.VH> {
        private List<Map<String, Object>> list;
        public DashboardBookingsAdapter(List<Map<String, Object>> list) { this.list = list; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_teacher_booking, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Map<String, Object> b = list.get(position);
            String name = (String) b.get("studentName");
            String sid = (String) b.get("studentId");
            holder.name.setText(name != null ? name : "Student (" + sid + ")");
            holder.slot.setText((String) b.get("slot"));

            holder.itemView.setOnClickListener(v -> {
                Intent i = new Intent(DashboardActivity.this, StudentDetailsActivity.class);
                i.putExtra("STUDENT_ID", sid);
                startActivity(i);
            });

            holder.chatBtn.setOnClickListener(v -> {
                Intent i = new Intent(DashboardActivity.this, ChatRoomActivity.class);
                i.putExtra("RECEIVER_ID", sid);
                i.putExtra("RECEIVER_NAME", name != null ? name : "Student");
                startActivity(i);
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView name, slot;
            Button chatBtn;
            public VH(@NonNull View itemView) {
                super(itemView);
                name = itemView.findViewById(R.id.dashboard_student_name);
                slot = itemView.findViewById(R.id.dashboard_lesson_slot);
                chatBtn = itemView.findViewById(R.id.btn_teacher_chat);
            }
        }
    }
}