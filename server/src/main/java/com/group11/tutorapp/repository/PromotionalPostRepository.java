package com.group11.tutorapp.repository;

import com.group11.tutorapp.model.PromotionalPost;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PromotionalPostRepository extends JpaRepository<PromotionalPost, String> {
    List<PromotionalPost> findByStatusOrderByIsFeaturedDescCreatedAtDesc(String status);
    List<PromotionalPost> findByTutorIdOrderByCreatedAtDesc(String tutorId);
    List<PromotionalPost> findAllByOrderByCreatedAtDesc();
}
