package com.example.loginpageforproject;

public class RecommendationModel {
    private User tutor;
    private double matchProbability;
    private String reason;

    public RecommendationModel(User tutor, double matchProbability, String reason) {
        this.tutor = tutor;
        this.matchProbability = matchProbability;
        this.reason = reason;
    }

    public User getTutor() { return tutor; }
    public double getMatchProbability() { return matchProbability; }
    public String getReason() { return reason; }
}
