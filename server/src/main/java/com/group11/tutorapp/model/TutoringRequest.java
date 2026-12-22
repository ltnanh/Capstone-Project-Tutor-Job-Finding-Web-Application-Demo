package com.group11.tutorapp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tutoring_requests")
public class TutoringRequest {
    @Id
    @Column(name = "request_id", length = 36)
    private String requestId = UUID.randomUUID().toString();

    @Column(name = "student_parent_id", length = 36, nullable = false)
    private String studentParentId;

    @Column(name = "subject", length = 100, nullable = false)
    private String subject;

    @Column(name = "grade", length = 50, nullable = false)
    private String grade;

    @Column(name = "academic_level", length = 50, nullable = false)
    private String academicLevel;

    @Column(name = "learning_format", length = 20, nullable = false)
    private String learningFormat; // Online, Offline, Hybrid

    @Column(name = "location", length = 255, nullable = false)
    private String location;

    @Column(name = "budget", precision = 12, scale = 2, nullable = false)
    private BigDecimal budget;

    @Column(name = "schedule", length = 255, nullable = false)
    private String schedule;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "status", length = 20, nullable = false)
    private String status = "Open"; // Open, Matched, Closed

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getStudentParentId() { return studentParentId; }
    public void setStudentParentId(String studentParentId) { this.studentParentId = studentParentId; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getAcademicLevel() { return academicLevel; }
    public void setAcademicLevel(String academicLevel) { this.academicLevel = academicLevel; }
    public String getLearningFormat() { return learningFormat; }
    public void setLearningFormat(String learningFormat) { this.learningFormat = learningFormat; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
