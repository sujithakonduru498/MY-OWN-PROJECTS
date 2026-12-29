package com.school.placement;

import com.school.common.ApiException;
import com.school.placement.PlacementModels.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlacementFeeService {
    private final EnrollmentRepository enrollments;
    private final FeeLedgerRepository ledgers;
    private final String currency;
    public PlacementFeeService(EnrollmentRepository enrollments, FeeLedgerRepository ledgers,
            @Value("${placement.currency:INR}") String currency) {
        this.enrollments=enrollments; this.ledgers=ledgers; this.currency=currency;
    }

    @Transactional
    public PlacementResponse enroll(ExamEvaluatedEvent event) {
        var existing=enrollments.findByAttemptId(event.attemptId());
        if(existing.isPresent()) return response(existing.get());
        if(enrollments.existsByStudentIdAndYear(event.studentId(),event.academicYear()))
            throw ApiException.conflict("Student already has an enrollment for this academic year");
        String section; BigDecimal amount;
        switch(event.gradeTier()) {
            case "A" -> {section="Section A"; amount=new BigDecimal("100000.00");}
            case "B" -> {section="Section B"; amount=new BigDecimal("150000.00");}
            default -> throw ApiException.badRequest("No placement rule is configured for grade tier");
        }
        String enrollmentId=UUID.randomUUID().toString();
        Instant now=Instant.now();
        EnrollmentEntity enrollment=enrollments.save(new EnrollmentEntity(enrollmentId,event.studentId(),
                event.academicYear(),event.gradeTier(),section,"ENROLLED",now,event.attemptId()));
        ledgers.save(new FeeLedgerEntity(UUID.randomUUID().toString(),enrollmentId,amount,currency,"ISSUED","DEFAULT-1"));
        return response(enrollment);
    }

    @Transactional(readOnly=true)
    public PlacementResponse getEnrollment(String studentId) {
        return enrollments.findFirstByStudentIdOrderByEnrolledAtDesc(studentId)
                .map(this::response).orElseThrow(() -> ApiException.notFound("Enrollment was not found"));
    }
    @Transactional(readOnly=true)
    public FeeLedgerResponse getFeeLedger(String studentId) { return getEnrollment(studentId).feeLedger(); }

    private PlacementResponse response(EnrollmentEntity e) {
        FeeLedgerEntity l=ledgers.findByEnrollmentId(e.getId())
                .orElseThrow(() -> ApiException.notFound("Fee ledger was not found"));
        return new PlacementResponse(
                new EnrollmentResponse(e.getId(),e.getStudentId(),e.getYear(),e.getTier(),e.getSection(),e.getStatus(),e.getEnrolledAt()),
                new FeeLedgerResponse(l.getId(),e.getStudentId(),e.getYear(),l.getAmount(),l.getCurrency(),l.getStatus(),l.getRuleVersion()));
    }
}
