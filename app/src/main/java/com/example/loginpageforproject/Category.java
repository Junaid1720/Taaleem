package com.example.loginpageforproject;

public class Category {
    private String title;
    private String subtitle;
    private int iconResId;
    private int backgroundColor;

    public Category(String title, String subtitle, int iconResId, int backgroundColor) {
        this.title = title;
        this.subtitle = subtitle;
        this.iconResId = iconResId;
        this.backgroundColor = backgroundColor;
    }

    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public int getIconResId() { return iconResId; }
    public int getBackgroundColor() { return backgroundColor; }
}