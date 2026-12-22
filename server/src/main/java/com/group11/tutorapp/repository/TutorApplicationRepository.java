package com.group11.tutorapp.repository;

import com.group11.tutorapp.model.TutorApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TutorApplicationRepository extends JpaRepository<TutorApplication, String> {
    List<TutorApplication> findByRequestId(String requestId);
    List<TutorApplication> findByTutorIdOrderByAppliedDateDesc(String tutorId);
    Optional<TutorApplication> findByRequestIdAndTutorId(String requestId, String tutorId);
    boolean existsByRequestIdAndTutorId(String requestId, String tutorId);
}
