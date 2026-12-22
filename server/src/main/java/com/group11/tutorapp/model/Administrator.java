package com.group11.tutorapp.model;

import jakarta.persistence.*;

@Entity
@Table(name = "administrators")
public class Administrator {
    @Id
    @Column(name = "admin_id", length = 36)
    private String adminId;

    @Column(name = "admin_level", length = 30, nullable = false)
    private String adminLevel = "SuperAdmin";

    public String getAdminId() { return adminId; }
    public void setAdminId(String adminId) { this.adminId = adminId; }
    public String getAdminLevel() { return adminLevel; }
    public void setAdminLevel(String adminLevel) { this.adminLevel = adminLevel; }
}
