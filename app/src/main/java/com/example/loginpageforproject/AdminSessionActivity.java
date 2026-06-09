package com.example.loginpageforproject;

import android.os.Bundle;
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

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminSessionActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdminSessionAdapter adapter;
    private List<Map<String, Object>> sessionsList;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_session);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.admin_session_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        sessionsList = new ArrayList<>();
        adapter = new AdminSessionAdapter(sessionsList);
        recyclerView.setAdapter(adapter);

        try {
            mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        } catch (Exception e) {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        }

        fetchSessions();
    }

    private void fetchSessions() {
        mDatabase.child("Bookings").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                sessionsList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Map<String, Object> booking = (Map<String, Object>) postSnapshot.getValue();
                    if (booking != null) {
                        booking.put("bookingId", postSnapshot.getKey());
                        sessionsList.add(booking);
                    }
                }
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private class AdminSessionAdapter extends RecyclerView.Adapter<AdminSessionAdapter.VH> {
        private List<Map<String, Object>> list;
        public AdminSessionAdapter(List<Map<String, Object>> list) { this.list = list; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lesson_booking, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Map<String, Object> booking = list.get(position);
            holder.tutor.setText("Tutor: " + booking.get("tutorName"));
            holder.slot.setText((String) booking.get("slot"));
            holder.status.setText((String) booking.get("status"));

            holder.cancelBtn.setText("Delete Session");
            holder.cancelBtn.setTextColor(android.graphics.Color.RED);
            holder.cancelBtn.setOnClickListener(v -> {
                new AlertDialog.Builder(AdminSessionActivity.this)
                        .setTitle("Cancel Session")
                        .setMessage("Delete this booking permanently?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            mDatabase.child("Bookings").child((String) booking.get("bookingId")).removeValue();
                            Toast.makeText(AdminSessionActivity.this, "Session removed", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("No", null)
                        .show();
            });
            holder.joinBtn.setVisibility(View.GONE);
        }

        @Override
        public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tutor, slot, status;
            Button joinBtn, cancelBtn;
            public VH(@NonNull View itemView) {
                super(itemView);
                tutor = itemView.findViewById(R.id.lesson_tutor_name);
                slot = itemView.findViewById(R.id.lesson_slot);
                status = itemView.findViewById(R.id.lesson_status);
                joinBtn = itemView.findViewById(R.id.btn_join_teams);
                cancelBtn = itemView.findViewById(R.id.btn_cancel_booking);
            }
        }
    }
}
