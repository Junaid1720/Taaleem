package com.example.loginpageforproject;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Arrays;
import java.util.List;

public class ReportUtils {

    public static void showReportDialog(Context context, String reportedUserId, String reportedUserName) {
        String currentUserId = FirebaseAuth.getInstance().getUid();
        if (currentUserId == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_report_user, null);
        builder.setView(view);

        TextView targetName = view.findViewById(R.id.report_target_name);
        AutoCompleteTextView reasonSpinner = view.findViewById(R.id.report_reason_spinner);
        TextInputEditText descriptionEdit = view.findViewById(R.id.report_description);
        Button submitBtn = view.findViewById(R.id.btn_submit_report);
        Button cancelBtn = view.findViewById(R.id.btn_cancel_report);

        targetName.setText("Reporting: " + reportedUserName);

        List<String> reasons = Arrays.asList(
                "Inappropriate Behavior", "Fake Information", "Did Not Attend Class",
                "Spam", "Offensive Language", "Scam/Fraud", "Other"
        );
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_dropdown_item_1line, reasons);
        reasonSpinner.setAdapter(adapter);

        AlertDialog dialog = builder.create();

        submitBtn.setOnClickListener(v -> {
            String reason = reasonSpinner.getText().toString();
            String description = descriptionEdit.getText().toString().trim();

            if (reason.isEmpty() || reason.equals("Select a reason")) {
                Toast.makeText(context, "Please select a reason", Toast.LENGTH_SHORT).show();
                return;
            }

            checkAndSubmitReport(context, currentUserId, reportedUserId, reportedUserName, reason, description, dialog);
        });

        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private static void checkAndSubmitReport(Context context, String reporterId, String targetId, 
                                             String targetName, String reason, String description, AlertDialog dialog) {
        
        DatabaseReference mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();
        
        // Prevent spam: Check if this user already reported this person in the last 24 hours
        mDatabase.child("Reports").orderByChild("reportedByUserId").equalTo(reporterId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        boolean tooSoon = false;
                        long oneDayAgo = System.currentTimeMillis() - (24 * 60 * 60 * 1000);
                        
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Report existing = ds.getValue(Report.class);
                            // ✅ Handle null safely
                            if (existing != null && targetId != null && targetId.equals(existing.reportedUserId) && existing.timestamp > oneDayAgo) {
                                tooSoon = true;
                                break;
                            }
                        }

                        if (tooSoon) {
                            Toast.makeText(context, "You have already reported this user recently.", Toast.LENGTH_LONG).show();
                            dialog.dismiss();
                        } else {
                            submitFinalReport(context, reporterId, targetId, targetName, reason, description, dialog, mDatabase);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private static void submitFinalReport(Context context, String reporterId, String targetId, 
                                          String targetName, String reason, String description, 
                                          AlertDialog dialog, DatabaseReference mDatabase) {
        
        // Get reporter name
        mDatabase.child("Users").child(reporterId).child("name").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String reporterName = snapshot.getValue(String.class);
                if (reporterName == null) reporterName = "Anonymous Student";

                String reportId = mDatabase.child("Reports").push().getKey();
                if (reportId == null) reportId = String.valueOf(System.currentTimeMillis());

                Report report = new Report(reportId, targetId, targetName, reporterId, reporterName, 
                                          reason, description, System.currentTimeMillis(), "Pending");

                mDatabase.child("Reports").child(reportId).setValue(report)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "User reported successfully. Admin will review.", Toast.LENGTH_LONG).show();
                            if (dialog != null && dialog.isShowing()) {
                                dialog.dismiss();
                            }
                        })
                        .addOnFailureListener(e -> {
                            android.util.Log.e("ReportUtils", "Failed to save report: " + e.getMessage());
                            Toast.makeText(context, "Error sending report: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(context, "Connection error. Try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
