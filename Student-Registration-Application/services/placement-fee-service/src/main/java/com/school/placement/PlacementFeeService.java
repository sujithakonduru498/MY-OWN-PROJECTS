package com.school.placement;

import com.school.common.ApiException;
import com.school.placement.PlacementModels.EnrollmentResponse;
import com.school.placement.PlacementModels.ExamEvaluatedEvent;
import com.school.placement.PlacementModels.FeeLedgerResponse;
import com.school.placement.PlacementModels.PlacementResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PlacementFeeService {
    private final Map<String, PlacementResponse> byAttempt = new ConcurrentHashMap<>();
    private final Map<String, PlacementResponse> byStudentYear = new ConcurrentHashMap<>();
    private final String currency;

    public PlacementFeeService(@Value("${placement.currency:INR}") String currency) {
        this.currency = currency;
    }

    public synchronized PlacementResponse enroll(ExamEvaluatedEvent event) {
        PlacementResponse existingAttempt = byAttempt.get(event.attemptId());
        if (existingAttempt != null) {
            return existingAttempt;
        }

        String key = event.studentId() + ":" + event.academicYear();
        PlacementResponse existingEnrollment = byStudentYear.get(key);
        if (existingEnrollment != null) {
            throw ApiException.conflict("Student already has an enrollment for this academic year");
        }

        String section;
        BigDecimal annualAmount;
        switch (event.gradeTier()) {
            case "A" -> {
                section = "Section A";
                annualAmount = new BigDecimal("100000.00");
            }
            case "B" -> {
                section = "Section B";
                annualAmount = new BigDecimal("150000.00");
            }
            default -> throw ApiException.badRequest("No placement rule is configured for grade tier");
        }

        Instant now = Instant.now();
        EnrollmentResponse enrollment = new EnrollmentResponse(
                UUID.randomUUID().toString(),
                event.studentId(),
                event.academicYear(),
                event.gradeTier(),
                section,
                "ENROLLED",
                now);
        FeeLedgerResponse feeLedger = new FeeLedgerResponse(
                UUID.randomUUID().toString(),
                event.studentId(),
                event.academicYear(),
                annualAmount,
                currency,
                "ISSUED",
                "DEFAULT-1");
        PlacementResponse response = new PlacementResponse(enrollment, feeLedger);
        byAttempt.put(event.attemptId(), response);
        byStudentYear.put(key, response);
        return response;
    }

    public PlacementResponse getEnrollment(String studentId) {
        return byStudentYear.values().stream()
                .filter(item -> item.enrollment().studentId().equals(studentId))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("Enrollment was not found"));
    }

    public FeeLedgerResponse getFeeLedger(String studentId) {
        return getEnrollment(studentId).feeLedger();
    }
}
