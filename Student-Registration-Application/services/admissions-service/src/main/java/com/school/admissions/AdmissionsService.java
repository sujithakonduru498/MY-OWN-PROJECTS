package com.school.admissions;

import com.school.common.ApiException;
import com.school.admissions.AdmissionModels.RegistrationRequest;
import com.school.admissions.AdmissionModels.RegistrationResponse;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdmissionsService {
    private final AdmissionApplicationRepository applications;

    public AdmissionsService(AdmissionApplicationRepository applications) {
        this.applications = applications;
    }

    @Transactional
    public synchronized RegistrationResponse register(String idempotencyKey, RegistrationRequest request) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw ApiException.badRequest("Idempotency-Key header is required");
        }
        return applications.findByIdempotencyKey(idempotencyKey)
                .map(this::toResponse)
                .orElseGet(() -> createApplication(idempotencyKey, request));
    }

    private RegistrationResponse createApplication(String idempotencyKey, RegistrationRequest request) {
        String studentId = UUID.randomUUID().toString();
        Instant now = Instant.now();
        AdmissionApplicationEntity application = new AdmissionApplicationEntity(
                UUID.randomUUID().toString(), studentId, request.academicYear(), "SUBMITTED",
                request.student().firstName(), request.student().lastName(),
                request.student().dateOfBirth(), now, idempotencyKey);
        request.guardians().forEach(guardian -> application.addGuardian(
                new ApplicationGuardianEntity(guardian.name(), guardian.relationship(),
                        guardian.phone(), guardian.email())));
        return toResponse(applications.saveAndFlush(application));
    }

    public RegistrationResponse getStudent(String studentId) {
        return applications.findByStudentId(studentId)
                .map(this::toResponse)
                .orElseThrow(() -> ApiException.notFound("Student was not found"));
    }

    private RegistrationResponse toResponse(AdmissionApplicationEntity application) {
        return new RegistrationResponse(application.getApplicationId(), application.getStudentId(),
                application.getAcademicYear(), application.getStatus(),
                new AdmissionModels.StudentDetails(application.getFirstName(), application.getLastName(),
                        application.getDateOfBirth()), application.getCreatedAt());
    }
}
