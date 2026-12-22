package com.group11.tutorapp.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reviews")
public class Review {
    @Id
    @Column(name = "review_id", length = 36)
    private String reviewId = UUID.randomUUID().toString();

    @Column(name = "request_id", length = 36, nullable = false, unique = true)
    private String requestId;

    @Column(name = "tutor_id", length = 36, nullable = false)
    private String tutorId;

    @Column(name = "student_parent_id", length = 36, nullable = false)
    private String studentParentId;

    @Column(name = "rating", nullable = false)
    private Integer rating; // 1 to 5

    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getReviewId() { return reviewId; }
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getTutorId() { return tutorId; }
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }
    public String getStudentParentId() { return studentParentId; }
    public void setStudentParentId(String studentParentId) { this.studentParentId = studentParentId; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
