package com.template.example.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.template.example.model.entity.ExampleRequest;
import com.template.example.repository.ExampleRequestRepository;
import com.template.example.utils.Util;
import com.template.example.model.enums.RequestStatus;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExampleRequestService {

    private final ExampleRequestRepository exampleRequestRepository;

    public List<ExampleRequest> findAll() {
        return exampleRequestRepository.findAll();
    }

    public Optional<ExampleRequest> findById(Long id) {
        return exampleRequestRepository.findById(id);
    }

    public Optional<ExampleRequest> findByUid(String uid) {
        return exampleRequestRepository.findByRequestUid(uid);
    }

    public ExampleRequest createRequest(ExampleRequest exampleRequest) {
        exampleRequest.setRequestUid(Util.generateRequestUID());
        if (exampleRequest.getRequestStatus() == null) {
            exampleRequest.setRequestStatus(RequestStatus.PENDING);
        }
        return exampleRequestRepository.save(exampleRequest);
    }

    public ExampleRequest updateRequest(ExampleRequest exampleRequest) {
        return exampleRequestRepository.save(exampleRequest);
    }

    public void deleteById(Long id) {
        exampleRequestRepository.deleteById(id);
    }
}
