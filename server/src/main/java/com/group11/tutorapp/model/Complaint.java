package com.group11.tutorapp.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "complaints")
public class Complaint {
    @Id
    @Column(name = "complaint_id", length = 36)
    private String complaintId = UUID.randomUUID().toString();

    @Column(name = "user_id", length = 36, nullable = false)
    private String userId;

    @Column(name = "related_request_id", length = 36)
    private String relatedRequestId;

    @Column(name = "details", columnDefinition = "TEXT", nullable = false)
    private String details;

    @Column(name = "evidence_files", columnDefinition = "TEXT")
    private String evidenceFiles;

    @Column(name = "status", length = 20, nullable = false)
    private String status = "Pending"; // Pending, UnderReview, Resolved, Rejected

    @Column(name = "resolution_decision", columnDefinition = "TEXT")
    private String resolutionDecision;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getComplaintId() { return complaintId; }
    public void setComplaintId(String complaintId) { this.complaintId = complaintId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getRelatedRequestId() { return relatedRequestId; }
    public void setRelatedRequestId(String relatedRequestId) { this.relatedRequestId = relatedRequestId; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public String getEvidenceFiles() { return evidenceFiles; }
    public void setEvidenceFiles(String evidenceFiles) { this.evidenceFiles = evidenceFiles; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getResolutionDecision() { return resolutionDecision; }
    public void setResolutionDecision(String resolutionDecision) { this.resolutionDecision = resolutionDecision; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
