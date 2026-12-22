package com.group11.tutorapp.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "tutor_profiles")
public class TutorProfile {
    @Id
    @Column(name = "profile_id", length = 36)
    private String profileId = UUID.randomUUID().toString();

    @Column(name = "tutor_id", length = 36, nullable = false, unique = true)
    private String tutorId;

    @Column(name = "subjects", length = 255, nullable = false)
    private String subjects = "";

    @Column(name = "qualifications", columnDefinition = "TEXT", nullable = false)
    private String qualifications = "";

    @Column(name = "experiences", columnDefinition = "TEXT", nullable = false)
    private String experiences = "";

    @Column(name = "skills", columnDefinition = "TEXT", nullable = false)
    private String skills = "";

    @Column(name = "preferred_areas", length = 255, nullable = false)
    private String preferredAreas = "";

    @Column(name = "availability", length = 255, nullable = false)
    private String availability = "";

    @Column(name = "cv_files", columnDefinition = "TEXT", nullable = false)
    private String cvFiles = "";

    @Column(name = "verification_status", length = 20, nullable = false)
    private String verificationStatus = "Pending"; // Pending, Verified, Rejected

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    public String getProfileId() { return profileId; }
    public void setProfileId(String profileId) { this.profileId = profileId; }
    public String getTutorId() { return tutorId; }
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }
    public String getSubjects() { return subjects; }
    public void setSubjects(String subjects) { this.subjects = subjects; }
    public String getQualifications() { return qualifications; }
    public void setQualifications(String qualifications) { this.qualifications = qualifications; }
    public String getExperiences() { return experiences; }
    public void setExperiences(String experiences) { this.experiences = experiences; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getPreferredAreas() { return preferredAreas; }
    public void setPreferredAreas(String preferredAreas) { this.preferredAreas = preferredAreas; }
    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }
    public String getCvFiles() { return cvFiles; }
    public void setCvFiles(String cvFiles) { this.cvFiles = cvFiles; }
    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
