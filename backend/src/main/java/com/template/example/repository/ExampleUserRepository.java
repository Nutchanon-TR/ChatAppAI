package com.template.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.template.example.model.entity.ExampleUser;

public interface ExampleUserRepository extends JpaRepository<ExampleUser, Long> {
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
