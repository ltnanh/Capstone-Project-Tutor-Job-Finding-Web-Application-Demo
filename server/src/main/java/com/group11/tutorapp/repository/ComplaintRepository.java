package com.group11.tutorapp.repository;

import com.group11.tutorapp.model.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, String> {
    List<Complaint> findByUserIdOrderByCreatedAtDesc(String userId);
    List<Complaint> findAllByOrderByCreatedAtDesc();
}
