package com.template.example.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.template.example.model.entity.ExampleUser;
import com.template.example.repository.ExampleUserRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExampleUserService {

    private final ExampleUserRepository exampleUserRepository;

    public List<ExampleUser> findAll() {
        return exampleUserRepository.findAll();
    }

    public Optional<ExampleUser> findById(Long id) {
        return exampleUserRepository.findById(id);
    }

    public ExampleUser save(ExampleUser exampleUser) {
        return exampleUserRepository.save(exampleUser);
    }

    public void deleteById(Long id) {
        exampleUserRepository.deleteById(id);
    }
}
