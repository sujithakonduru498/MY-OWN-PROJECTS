package com.school.assessment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public final class AssessmentModels {
    private AssessmentModels() {
    }

    public record ExamSlot(
            String slotId,
            LocalDate examDate,
            LocalTime startTime,
            int maxCapacity,
            int bookedCount,
            String mode) {
    }

    public record BookingRequest(
            @NotBlank String studentId,
            @NotBlank String academicYear,
            @NotBlank String slotId) {
    }

    public record BookingResponse(
            String attemptId,
            String studentId,
            String academicYear,
            String slotId,
            String status,
            Instant bookedAt) {
    }

    public record EvaluationRequest(
            @NotNull @DecimalMin("0.0") BigDecimal score,
            @NotNull @DecimalMin("0.01") BigDecimal maxScore) {
    }

    public record ExamEvaluatedEvent(
            String attemptId,
            String studentId,
            String academicYear,
            String gradeTier,
            BigDecimal percentage) {
    }

    public record EvaluationResponse(
            String attemptId,
            String studentId,
            BigDecimal score,
            BigDecimal maxScore,
            BigDecimal percentage,
            String gradeTier,
            String status) {
    }
}
