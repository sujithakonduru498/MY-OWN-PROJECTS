package com.school.admissions;

import com.school.admissions.AdmissionModels.RegistrationRequest;
import com.school.admissions.AdmissionModels.RegistrationResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AdmissionsController {
    private final AdmissionsService admissionsService;

    public AdmissionsController(AdmissionsService admissionsService) {
        this.admissionsService = admissionsService;
    }

    @PostMapping("/admissions/students")
    public ResponseEntity<RegistrationResponse> register(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody RegistrationRequest request) {
        RegistrationResponse response = admissionsService.register(idempotencyKey, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/admissions/students/{studentId}")
    public RegistrationResponse getStudent(@PathVariable String studentId) {
        return admissionsService.getStudent(studentId);
    }
}
