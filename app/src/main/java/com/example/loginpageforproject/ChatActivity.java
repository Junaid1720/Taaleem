package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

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

public class ChatActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ChatListAdapter adapter;
    private List<User> usersList;
    private DatabaseReference mDatabase;
    private String currentUserId;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        currentUserId = FirebaseAuth.getInstance().getUid();
        mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();

        recyclerView = findViewById(R.id.chat_list_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        usersList = new ArrayList<>();
        adapter = new ChatListAdapter(usersList);
        recyclerView.setAdapter(adapter);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        fetchUserRoleAndChats();
    }

    private void fetchUserRoleAndChats() {
        if (currentUserId == null) return;
        
        mDatabase.child("Users").child(currentUserId).child("role")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        userRole = snapshot.getValue(String.class);
                        setupNavigation(); // ✅ Call after role is fetched
                        fetchActiveChats();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void fetchActiveChats() {
        // Logic: Find everyone this user has a booking with
        String filterField = "student".equals(userRole) ? "studentId" : "tutorId";
        String targetIdField = "student".equals(userRole) ? "tutorId" : "studentId";

        mDatabase.child("Bookings").orderByChild(filterField).equalTo(currentUserId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<String> targetIds = new ArrayList<>();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            String targetId = ds.child(targetIdField).getValue(String.class);
                            if (targetId != null && !targetIds.contains(targetId)) {
                                targetIds.add(targetId);
                            }
                        }
                        loadUserProfiles(targetIds);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadUserProfiles(List<String> ids) {
        usersList.clear();
        if (ids.isEmpty()) {
            adapter.notifyDataSetChanged();
            return;
        }
        
        for (String id : ids) {
            mDatabase.child("Users").child(id).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    User user = snapshot.getValue(User.class);
                    if (user != null) {
                        user.setUid(snapshot.getKey());
                        usersList.add(user);
                        adapter.notifyDataSetChanged();
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            });
        }
    }

    private void setupNavigation() {
        BottomNavigationView nav = findViewById(R.id.chat_list_bottom_navigation);
        
        // Clear and inflate the correct menu based on role
        nav.getMenu().clear();
        if ("teacher".equals(userRole)) {
            nav.inflateMenu(R.menu.teacher_nav_menu);
        } else {
            nav.inflateMenu(R.menu.bottom_nav_menu);
        }

        nav.setSelectedItemId(R.id.nav_chat);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                if ("teacher".equals(userRole)) {
                    startActivity(new Intent(this, DashboardActivity.class));
                } else {
                    startActivity(new Intent(this, CategoriesActivity.class));
                }
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                if ("teacher".equals(userRole)) {
                    startActivity(new Intent(this, TeacherProfileActivity.class));
                } else {
                    startActivity(new Intent(this, ViewStudentProfileActivity.class));
                }
                finish();
                return true;
            } else if (id == R.id.nav_lessons) {
                if ("student".equals(userRole)) {
                    startActivity(new Intent(this, MyLessonsActivity.class));
                    finish();
                    return true;
                }
            }
            return id == R.id.nav_chat;
        });
    }

    private class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ViewHolder> {
        private List<User> users;
        public ChatListAdapter(List<User> users) { this.users = users; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_list, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            User user = users.get(position);
            holder.name.setText(user.getName());
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(ChatActivity.this, ChatRoomActivity.class);
                intent.putExtra("RECEIVER_ID", user.getUid());
                intent.putExtra("RECEIVER_NAME", user.getName());
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() { return users.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView name;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                name = itemView.findViewById(R.id.chat_user_name);
            }
        }
    }
}
