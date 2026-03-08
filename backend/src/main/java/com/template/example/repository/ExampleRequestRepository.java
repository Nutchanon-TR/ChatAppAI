package com.template.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.template.example.model.entity.ExampleRequest;

public interface ExampleRequestRepository extends JpaRepository<ExampleRequest, Long> {
    Optional<ExampleRequest> findByRequestUid(String requestUid);
}
