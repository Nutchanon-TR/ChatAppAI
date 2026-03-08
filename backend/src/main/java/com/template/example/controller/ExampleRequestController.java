package com.template.example.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.template.example.model.entity.ExampleRequest;
import com.template.example.service.ExampleRequestService;

import java.util.List;

@RestController
@RequestMapping("${api.base-url}/example-requests")
@RequiredArgsConstructor
public class ExampleRequestController {

    private final ExampleRequestService exampleRequestService;

    @GetMapping
    public ResponseEntity<List<ExampleRequest>> getAllRequests() {
        return ResponseEntity.ok(exampleRequestService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExampleRequest> getRequestById(@PathVariable Long id) {
        return exampleRequestService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/uid/{uid}")
    public ResponseEntity<ExampleRequest> getRequestByUid(@PathVariable String uid) {
        return exampleRequestService.findByUid(uid)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ExampleRequest> createRequest(@RequestBody ExampleRequest exampleRequest) {
        return ResponseEntity.ok(exampleRequestService.createRequest(exampleRequest));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExampleRequest> updateRequest(@PathVariable Long id,
            @RequestBody ExampleRequest exampleRequest) {
        return exampleRequestService.findById(id)
                .map(existingRequest -> {
                    exampleRequest.setId(id);
                    return ResponseEntity.ok(exampleRequestService.updateRequest(exampleRequest));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long id) {
        exampleRequestService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
