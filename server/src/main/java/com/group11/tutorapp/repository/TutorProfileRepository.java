package com.group11.tutorapp.repository;

import com.group11.tutorapp.model.TutorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, String> {
    Optional<TutorProfile> findByTutorId(String tutorId);
    List<TutorProfile> findByVerificationStatus(String status);
}
