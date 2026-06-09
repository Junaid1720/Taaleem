package com.example.loginpageforproject;

public class Grade {
    private String range;
    private int iconResId;

    public Grade(String range, int iconResId) {
        this.range = range;
        this.iconResId = iconResId;
    }

    public String getRange() { return range; }
    public int getIconResId() { return iconResId; }
}