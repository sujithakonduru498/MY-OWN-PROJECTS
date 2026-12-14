package com.school.admissions;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.Instant;
import java.util.List;

public final class AdmissionModels {
    private AdmissionModels() {
    }

    public record StudentDetails(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotNull LocalDate dateOfBirth) {
    }

    public record GuardianRequest(
            @NotBlank String name,
            @NotBlank String relationship,
            @NotBlank String phone,
            @Email @NotBlank String email) {
    }

    public record RegistrationRequest(
            @NotBlank String academicYear,
            @NotNull @Valid StudentDetails student,
            @NotEmpty List<@Valid GuardianRequest> guardians) {
    }

    public record RegistrationResponse(
            String applicationId,
            String studentId,
            String academicYear,
            String status,
            StudentDetails student,
            Instant createdAt) {
    }
}
