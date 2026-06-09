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

public class AdminReportsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ReportsAdapter adapter;
    private List<Report> reportsList;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reports);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.admin_reports_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        reportsList = new ArrayList<>();
        adapter = new ReportsAdapter(reportsList);
        recyclerView.setAdapter(adapter);

        mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        fetchReports();
    }

    private void fetchReports() {
        mDatabase.child("Reports").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reportsList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    try {
                        Report r = ds.getValue(Report.class);
                        if (r != null) {
                            // ✅ Only show Pending reports. Remove auto-deletion if you want to keep logs, 
                            // but per request we hide/remove them.
                            if (r.status == null || "Pending".equals(r.status)) {
                                if (r.reportId == null) r.setReportId(ds.getKey());
                                reportsList.add(r);
                            }
                        }
                    } catch (Exception e) {
                        android.util.Log.e("AdminReports", "Error parsing report: " + ds.getKey(), e);
                    }
                }
                adapter.notifyDataSetChanged();
                if (reportsList.isEmpty()) {
                    android.util.Log.d("AdminReports", "No reports found in database node 'Reports'");
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                android.util.Log.e("AdminReports", "Database error: " + error.getMessage());
                Toast.makeText(AdminReportsActivity.this, "Permission Denied or Connection Error", Toast.LENGTH_LONG).show();
            }
        });
    }

    private class ReportsAdapter extends RecyclerView.Adapter<ReportsAdapter.VH> {
        private List<Report> list;
        public ReportsAdapter(List<Report> list) { this.list = list; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_report, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Report r = list.get(position);
            holder.reason.setText("Reason: " + (r.reason != null ? r.reason : "N/A"));
            holder.status.setText(r.status != null ? r.status : "Pending");
            holder.target.setText("Reported: " + (r.reportedUserName != null ? r.reportedUserName : "Unknown"));
            holder.reporter.setText("By: " + (r.reportedByUserName != null ? r.reportedByUserName : "Unknown"));
            holder.desc.setText(r.description != null ? r.description : "No description provided");

            holder.resolveBtn.setOnClickListener(v -> {
                if (r.reportId != null) {
                    mDatabase.child("Reports").child(r.reportId).removeValue()
                            .addOnSuccessListener(aVoid -> Toast.makeText(AdminReportsActivity.this, "Report dismissed", Toast.LENGTH_SHORT).show());
                }
            });

            holder.deleteBtn.setOnClickListener(v -> {
                if (r.reportedUserId == null) {
                    Toast.makeText(AdminReportsActivity.this, "Cannot delete: User ID missing", Toast.LENGTH_SHORT).show();
                    return;
                }
                new AlertDialog.Builder(AdminReportsActivity.this)
                        .setTitle("Delete User")
                        .setMessage("Permanently delete this reported user and remove this report?")
                        .setPositiveButton("Delete Everything", (d, w) -> {
                            // 1. Delete the user
                            mDatabase.child("Users").child(r.reportedUserId).removeValue();
                            // 2. Delete the report itself
                            if (r.reportId != null) {
                                mDatabase.child("Reports").child(r.reportId).removeValue();
                            }
                            Toast.makeText(AdminReportsActivity.this, "User and report removed", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView reason, status, target, reporter, desc;
            Button resolveBtn, deleteBtn;
            public VH(@NonNull View itemView) {
                super(itemView);
                reason = itemView.findViewById(R.id.report_item_reason);
                status = itemView.findViewById(R.id.report_item_status);
                target = itemView.findViewById(R.id.report_item_target);
                reporter = itemView.findViewById(R.id.report_item_reporter);
                desc = itemView.findViewById(R.id.report_item_desc);
                resolveBtn = itemView.findViewById(R.id.btn_report_resolve);
                deleteBtn = itemView.findViewById(R.id.btn_report_delete_user);
            }
        }
    }
}
