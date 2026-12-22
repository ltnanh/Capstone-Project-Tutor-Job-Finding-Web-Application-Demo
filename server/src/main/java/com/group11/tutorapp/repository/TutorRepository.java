package com.group11.tutorapp.repository;

import com.group11.tutorapp.model.Tutor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TutorRepository extends JpaRepository<Tutor, String> {
}
