package com.example.loginpageforproject;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;

public class RecommendationApiService {


    private static final String BASE_URL = "http://10.7.122.131:5000/predict";
    private RequestQueue requestQueue;

    public interface RecommendationCallback {
        void onResponse(boolean recommended, double probability);
        void onError(String error);
    }

    public RecommendationApiService(Context context) {
        requestQueue = Volley.newRequestQueue(context);
    }

    public void getRecommendation(User student, User tutor, RecommendationCallback callback) {
        JSONObject jsonBody = new JSONObject();
        try {
            // Student Data dynamically mapped
            jsonBody.put("specialization", student.getGrades() != null ? student.getGrades() : "University");
            jsonBody.put("study_level", student.getRole() != null ? student.getRole() : "student");
            jsonBody.put("academic_assistance", student.getAssistanceFrequency() != null ? student.getAssistanceFrequency() : "Sometimes");
            jsonBody.put("preferred_mode", student.getStudyPreference() != null ? student.getStudyPreference() : "Online");
            

            jsonBody.put("study_hours", 5);
            jsonBody.put("attendance", 90);
            
            double gpaVal = 3.0;
            if (student.getCgpa() != null) {
                try { gpaVal = Double.parseDouble(student.getCgpa()); } catch (Exception ignored) {}
            }
            jsonBody.put("gpa", gpaVal);
            jsonBody.put("stress_levels", 2);
            jsonBody.put("motivation", 4);


            jsonBody.put("teacher_subject", tutor.getTeachingSubject());
            jsonBody.put("teacher_qualification", tutor.getQualifications());
            
            int expYears = 0;
            if (tutor.getYearsOfExperience() != null) {
                try { expYears = Integer.parseInt(tutor.getYearsOfExperience()); } catch (Exception ignored) {}
            }
            jsonBody.put("years_of_experience", expYears);

            jsonBody.put("teacher_rating", 4.5); // Default for now
            jsonBody.put("teacher_reviews", 5);
            jsonBody.put("completed_sessions", 10);

        } catch (JSONException e) {
            callback.onError("JSON Error: " + e.getMessage());
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, BASE_URL, jsonBody,
                response -> {
                    try {

                        boolean recommended = false;
                        if (response.has("recommended")) {
                            String recStr = response.optString("recommended");
                            recommended = recStr.equals("true") || recStr.equals("1") || response.optBoolean("recommended", false);
                        }
                        
                        double probability = response.optDouble("match_probability", 0.0);
                        
                        callback.onResponse(recommended, probability);
                    } catch (Exception e) {
                        callback.onError("Parsing Error: " + e.getMessage());
                    }
                },
                error -> {
                    String errorMsg = "Unknown Error";
                    if (error != null && error.getMessage() != null) {
                        errorMsg = error.getMessage();
                    } else if (error != null) {
                        errorMsg = error.toString();
                    }
                    callback.onError("Server Error: " + errorMsg);
                }
        );

        requestQueue.add(request);
    }
}
