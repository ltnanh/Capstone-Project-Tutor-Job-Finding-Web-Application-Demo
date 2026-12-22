package com.group11.tutorapp.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "promotional_posts")
public class PromotionalPost {
    @Id
    @Column(name = "post_id", length = 36)
    private String postId = UUID.randomUUID().toString();

    @Column(name = "tutor_id", length = 36, nullable = false)
    private String tutorId;

    @Column(name = "title", length = 200, nullable = false)
    private String title;

    @Column(name = "qualifications", columnDefinition = "TEXT", nullable = false)
    private String qualifications;

    @Column(name = "experience", columnDefinition = "TEXT", nullable = false)
    private String experience;

    @Column(name = "achievements", columnDefinition = "TEXT")
    private String achievements;

    @Column(name = "services", columnDefinition = "TEXT", nullable = false)
    private String services;

    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured = false;

    @Column(name = "status", length = 20, nullable = false)
    private String status = "Pending"; // Pending, Published, Rejected

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getPostId() { return postId; }
    public void setPostId(String postId) { this.postId = postId; }
    public String getTutorId() { return tutorId; }
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getQualifications() { return qualifications; }
    public void setQualifications(String qualifications) { this.qualifications = qualifications; }
    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }
    public String getAchievements() { return achievements; }
    public void setAchievements(String achievements) { this.achievements = achievements; }
    public String getServices() { return services; }
    public void setServices(String services) { this.services = services; }
    public Boolean getIsFeatured() { return isFeatured; }
    public void setIsFeatured(Boolean isFeatured) { this.isFeatured = isFeatured; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
