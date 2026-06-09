package com.example.loginpageforproject;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AdminUserActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdminUserAdapter adapter;
    private List<User> userList;
    private List<User> fullList;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_user);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.admin_user_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        userList = new ArrayList<>();
        fullList = new ArrayList<>();
        adapter = new AdminUserAdapter(userList);
        recyclerView.setAdapter(adapter);

        TextInputEditText searchBar = findViewById(R.id.admin_search_bar);
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        fetchUsers();
    }

    private void fetchUsers() {
        mDatabase.child("Users").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                fullList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    User user = ds.getValue(User.class);
                    if (user != null) {
                        user.setUid(ds.getKey());
                        fullList.add(user);
                    }
                }
                filter(""); // Initial display
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void filter(String text) {
        userList.clear();
        if (text.isEmpty()) {
            userList.addAll(fullList);
        } else {
            for (User u : fullList) {
                if (u.getName().toLowerCase().contains(text.toLowerCase()) || 
                    u.getEmail().toLowerCase().contains(text.toLowerCase())) {
                    userList.add(u);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.VH> {
        private List<User> list;
        public AdminUserAdapter(List<User> list) { this.list = list; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tutor, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            User user = list.get(position);
            holder.name.setText(user.getName());
            holder.role.setText(user.getRole() != null ? user.getRole().toUpperCase() : "USER");
            holder.actionBtn.setText("Delete");
            holder.actionBtn.setTextColor(android.graphics.Color.RED);

            holder.actionBtn.setOnClickListener(v -> {
                new AlertDialog.Builder(AdminUserActivity.this)
                        .setTitle("Delete User")
                        .setMessage("Are you sure you want to delete this user?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            mDatabase.child("Users").child(user.getUid()).removeValue();
                            Toast.makeText(AdminUserActivity.this, "User deleted", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("No", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView name, role;
            Button actionBtn;
            public VH(@NonNull View itemView) {
                super(itemView);
                name = itemView.findViewById(R.id.tutor_name);
                role = itemView.findViewById(R.id.tutor_experience); // Reusing ID
                actionBtn = itemView.findViewById(R.id.view_profile_button);
            }
        }
    }
}
