package com.example.loginpageforproject;

import java.io.Serializable;

public class Report implements Serializable {
    public String reportId;
    public String reportedUserId;
    public String reportedUserName;
    public String reportedByUserId;
    public String reportedByUserName;
    public String reason;
    public String description;
    public long timestamp;
    public String status; // Pending, Reviewed, Resolved, Ignored

    public Report() {}

    public Report(String reportId, String reportedUserId, String reportedUserName, 
                  String reportedByUserId, String reportedByUserName, 
                  String reason, String description, long timestamp, String status) {
        this.reportId = reportId;
        this.reportedUserId = reportedUserId;
        this.reportedUserName = reportedUserName;
        this.reportedByUserId = reportedByUserId;
        this.reportedByUserName = reportedByUserName;
        this.reason = reason;
        this.description = description;
        this.timestamp = timestamp;
        this.status = status;
    }

    // Getters and Setters
    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }
    public String getReportedUserId() { return reportedUserId; }
    public void setReportedUserId(String reportedUserId) { this.reportedUserId = reportedUserId; }
    public String getReportedUserName() { return reportedUserName; }
    public void setReportedUserName(String reportedUserName) { this.reportedUserName = reportedUserName; }
    public String getReportedByUserId() { return reportedByUserId; }
    public void setReportedByUserId(String reportedByUserId) { this.reportedByUserId = reportedByUserId; }
    public String getReportedByUserName() { return reportedByUserName; }
    public void setReportedByUserName(String reportedByUserName) { this.reportedByUserName = reportedByUserName; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
