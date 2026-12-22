package com.group11.tutorapp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tutor_applications", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"request_id", "tutor_id"})
})
public class TutorApplication {
    @Id
    @Column(name = "application_id", length = 36)
    private String applicationId = UUID.randomUUID().toString();

    @Column(name = "request_id", length = 36, nullable = false)
    private String requestId;

    @Column(name = "tutor_id", length = 36, nullable = false)
    private String tutorId;

    @Column(name = "status", length = 20, nullable = false)
    private String status = "Pending"; // Pending, Matched, Rejected, Withdrawn

    @Column(name = "applied_date", nullable = false)
    private LocalDateTime appliedDate = LocalDateTime.now();

    @Column(name = "reserved_fee", precision = 12, scale = 2, nullable = false)
    private BigDecimal reservedFee;

    public String getApplicationId() { return applicationId; }
    public void setApplicationId(String applicationId) { this.applicationId = applicationId; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getTutorId() { return tutorId; }
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getAppliedDate() { return appliedDate; }
    public void setAppliedDate(LocalDateTime appliedDate) { this.appliedDate = appliedDate; }
    public BigDecimal getReservedFee() { return reservedFee; }
    public void setReservedFee(BigDecimal reservedFee) { this.reservedFee = reservedFee; }
}
