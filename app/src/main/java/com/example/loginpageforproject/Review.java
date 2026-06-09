package com.example.loginpageforproject;

import java.io.Serializable;

public class Review implements Serializable {
    public String reviewId;
    public String teacherId;
    public String studentId;
    public String studentName;
    public String sessionId;
    public float rating;
    public String reviewText;
    public long timestamp;

    public Review() {}

    public Review(String reviewId, String teacherId, String studentId, String studentName, 
                  String sessionId, float rating, String reviewText, long timestamp) {
        this.reviewId = reviewId;
        this.teacherId = teacherId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.sessionId = sessionId;
        this.rating = rating;
        this.reviewText = reviewText;
        this.timestamp = timestamp;
    }
}
