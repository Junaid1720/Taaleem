package com.example.loginpageforproject;

public class RecommendedTutor {
    private String name;
    private String subject;
    private String rating;
    private String aiTag;

    public RecommendedTutor(String name, String subject, String rating, String aiTag) {
        this.name = name;
        this.subject = subject;
        this.rating = rating;
        this.aiTag = aiTag;
    }

    public String getName() { return name; }
    public String getSubject() { return subject; }
    public String getRating() { return rating; }
    public String getAiTag() { return aiTag; }
}
