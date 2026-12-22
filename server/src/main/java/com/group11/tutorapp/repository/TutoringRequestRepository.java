package com.group11.tutorapp.repository;

import com.group11.tutorapp.model.TutoringRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TutoringRequestRepository extends JpaRepository<TutoringRequest, String> {
    List<TutoringRequest> findByStudentParentIdOrderByCreatedAtDesc(String studentParentId);
    List<TutoringRequest> findByStatusOrderByCreatedAtDesc(String status);
    List<TutoringRequest> findAllByOrderByCreatedAtDesc();
}
