package com.example.loginpageforproject;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Model class for User data
 */
public class User implements Serializable {
    private String uid;
    private String name;
    private String email;
    private String role;
    private String teachingCategory;
    private String teachingSubject;
    private String grades;
    private String yearsOfExperience; // Changed to String for Firebase compatibility
    private String experience; // Added for Firebase compatibility
    private String aboutMe;
    private String qualifications;
    private String teamsLink;
    private Schedule schedule;
    
    // Student specific fields
    private List<String> interests;
    private String studyPreference; // Online / Physical
    private String assistanceFrequency; // Rarely, Sometimes, Often, Very Often
    private List<String> supportTypes;
    private String cgpa;
    private String marks;
    private Map<String, String> subjectMarks;
    private List<String> currentSubjects;
    private boolean profileCompleted;

    // Required empty constructor for Firebase
    public User() {}

    public static class Schedule implements Serializable {
        public String timezone;
        public Map<String, List<TimeSlot>> availability;

        public Schedule() {}
    }

    public static class TimeSlot implements Serializable {
        public String from;
        public String to;

        public TimeSlot() {}
    }

    // Getters and Setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getTeachingCategory() { return teachingCategory; }
    public void setTeachingCategory(String teachingCategory) { this.teachingCategory = teachingCategory; }

    public String getTeachingSubject() { return teachingSubject; }
    public void setTeachingSubject(String teachingSubject) { this.teachingSubject = teachingSubject; }

    public String getGrades() { return grades; }
    public void setGrades(String grades) { this.grades = grades; }

    public String getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Object val) { 
        if (val == null) return;
        this.yearsOfExperience = String.valueOf(val);
        this.experience = this.yearsOfExperience;
    }

    public String getExperience() { return experience; }
    public void setExperience(Object val) {
        if (val == null) return;
        this.experience = String.valueOf(val);
        this.yearsOfExperience = this.experience;
    }

    public String getAboutMe() { return aboutMe; }
    public void setAboutMe(String aboutMe) { this.aboutMe = aboutMe; }

    public String getQualifications() { return qualifications; }
    public void setQualifications(String qualifications) { this.qualifications = qualifications; }

    public String getTeamsLink() { return teamsLink; }
    public void setTeamsLink(String teamsLink) { this.teamsLink = teamsLink; }

    public Schedule getSchedule() { return schedule; }
    public void setSchedule(Schedule schedule) { this.schedule = schedule; }

    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = interests; }

    public String getStudyPreference() { return studyPreference; }
    public void setStudyPreference(String studyPreference) { this.studyPreference = studyPreference; }

    public String getAssistanceFrequency() { return assistanceFrequency; }
    public void setAssistanceFrequency(String assistanceFrequency) { this.assistanceFrequency = assistanceFrequency; }

    public List<String> getSupportTypes() { return supportTypes; }
    public void setSupportTypes(List<String> supportTypes) { this.supportTypes = supportTypes; }

    public String getCgpa() { return cgpa; }
    public void setCgpa(Object val) {
        if (val == null) return;
        this.cgpa = String.valueOf(val);
    }

    public String getMarks() { return marks; }
    public void setMarks(Object val) {
        if (val == null) return;
        this.marks = String.valueOf(val);
    }

    public Map<String, String> getSubjectMarks() { return subjectMarks; }
    public void setSubjectMarks(Map<String, String> subjectMarks) { this.subjectMarks = subjectMarks; }

    public List<String> getCurrentSubjects() { return currentSubjects; }
    public void setCurrentSubjects(List<String> currentSubjects) { this.currentSubjects = currentSubjects; }

    public boolean isProfileCompleted() { return profileCompleted; }
    public void setProfileCompleted(boolean profileCompleted) { this.profileCompleted = profileCompleted; }
}
