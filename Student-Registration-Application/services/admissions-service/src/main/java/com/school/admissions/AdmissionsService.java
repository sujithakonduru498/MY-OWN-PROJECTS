package com.school.admissions;

import com.school.common.ApiException;
import com.school.admissions.AdmissionModels.RegistrationRequest;
import com.school.admissions.AdmissionModels.RegistrationResponse;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class AdmissionsService {
    private final Map<String, RegistrationResponse> students = new ConcurrentHashMap<>();
    private final Map<String, String> idempotencyKeys = new ConcurrentHashMap<>();

    public synchronized RegistrationResponse register(String idempotencyKey, RegistrationRequest request) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw ApiException.badRequest("Idempotency-Key header is required");
        }
        String existingStudentId = idempotencyKeys.get(idempotencyKey);
        if (existingStudentId != null) {
            return students.get(existingStudentId);
        }

        String studentId = UUID.randomUUID().toString();
        RegistrationResponse response = new RegistrationResponse(
                UUID.randomUUID().toString(),
                studentId,
                request.academicYear(),
                "SUBMITTED",
                request.student(),
                Instant.now());
        students.put(studentId, response);
        idempotencyKeys.put(idempotencyKey, studentId);
        return response;
    }

    public RegistrationResponse getStudent(String studentId) {
        RegistrationResponse student = students.get(studentId);
        if (student == null) {
            throw ApiException.notFound("Student was not found");
        }
        return student;
    }
}
