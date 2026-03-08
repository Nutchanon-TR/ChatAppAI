package com.template.example.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.template.example.model.entity.ExampleUser;
import com.template.example.service.ExampleUserService;

import java.util.List;

@RestController
@RequestMapping("${api.base-url}/example-users")
@RequiredArgsConstructor
public class ExampleUserController {

    private final ExampleUserService exampleUserService;

    @GetMapping
    public ResponseEntity<List<ExampleUser>> getAllUsers() {
        return ResponseEntity.ok(exampleUserService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExampleUser> getUserById(@PathVariable Long id) {
        return exampleUserService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ExampleUser> createUser(@RequestBody ExampleUser exampleUser) {
        return ResponseEntity.ok(exampleUserService.save(exampleUser));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExampleUser> updateUser(@PathVariable Long id, @RequestBody ExampleUser exampleUser) {
        return exampleUserService.findById(id)
                .map(existingUser -> {
                    exampleUser.setId(id);
                    return ResponseEntity.ok(exampleUserService.save(exampleUser));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        exampleUserService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
