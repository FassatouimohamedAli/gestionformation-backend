package com.example.gestionformation.repository;

import com.example.gestionformation.entity.Admin;
import com.example.gestionformation.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepo extends JpaRepository<Admin, Long> {
    Optional<Admin> findByRole(Role role);
    Optional<Admin> findByEmail(String email);
}
