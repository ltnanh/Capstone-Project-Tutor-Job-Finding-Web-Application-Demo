package com.group11.tutorapp.repository;

import com.group11.tutorapp.model.Administrator;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdministratorRepository extends JpaRepository<Administrator, String> {
}
