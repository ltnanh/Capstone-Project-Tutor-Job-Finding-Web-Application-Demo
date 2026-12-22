package com.group11.tutorapp.repository;

import com.group11.tutorapp.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, String> {
    List<Review> findByTutorIdOrderByCreatedAtDesc(String tutorId);
    List<Review> findByStudentParentIdOrderByCreatedAtDesc(String studentParentId);
    boolean existsByRequestId(String requestId);
}
