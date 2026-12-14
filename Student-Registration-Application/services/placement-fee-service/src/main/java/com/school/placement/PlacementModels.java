package com.school.placement;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.Instant;

public final class PlacementModels {
    private PlacementModels() {
    }

    public record ExamEvaluatedEvent(
            @NotBlank String attemptId,
            @NotBlank String studentId,
            @NotBlank String academicYear,
            @NotBlank String gradeTier,
            BigDecimal percentage) {
    }

    public record EnrollmentResponse(
            String enrollmentId,
            String studentId,
            String academicYear,
            String gradeTier,
            String section,
            String status,
            Instant enrolledAt) {
    }

    public record FeeLedgerResponse(
            String ledgerId,
            String studentId,
            String academicYear,
            BigDecimal annualAmount,
            String currency,
            String status,
            String ruleVersion) {
    }

    public record PlacementResponse(
            EnrollmentResponse enrollment,
            FeeLedgerResponse feeLedger) {
    }
}
