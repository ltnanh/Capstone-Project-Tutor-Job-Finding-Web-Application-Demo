package com.group11.tutorapp.model;

import jakarta.persistence.*;

@Entity
@Table(name = "student_parents")
public class StudentParent {
    @Id
    @Column(name = "student_parent_id", length = 36)
    private String studentParentId;

    @Column(name = "grade_level", length = 50)
    private String gradeLevel;

    @Column(name = "school_name", length = 150)
    private String schoolName;

    public String getStudentParentId() { return studentParentId; }
    public void setStudentParentId(String studentParentId) { this.studentParentId = studentParentId; }
    public String getGradeLevel() { return gradeLevel; }
    public void setGradeLevel(String gradeLevel) { this.gradeLevel = gradeLevel; }
    public String getSchoolName() { return schoolName; }
    public void setSchoolName(String schoolName) { this.schoolName = schoolName; }
}
