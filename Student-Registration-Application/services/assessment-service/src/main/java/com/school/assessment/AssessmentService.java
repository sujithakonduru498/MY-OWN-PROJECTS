package com.school.assessment;

import com.school.assessment.AssessmentModels.BookingRequest;
import com.school.assessment.AssessmentModels.BookingResponse;
import com.school.assessment.AssessmentModels.EvaluationRequest;
import com.school.assessment.AssessmentModels.EvaluationResponse;
import com.school.assessment.AssessmentModels.ExamEvaluatedEvent;
import com.school.common.ApiException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssessmentService {
    private final ExamSlotRepository slots;
    private final ExamBookingRepository bookings;
    private final ExamEvaluationRepository evaluations;
    private final PlacementClient placementClient;
    private final BigDecimal gradeAMinPercent;

    public AssessmentService(ExamSlotRepository slots, ExamBookingRepository bookings,
            ExamEvaluationRepository evaluations, PlacementClient placementClient,
            @Value("${assessment.grade-a-min-percent:75}") BigDecimal gradeAMinPercent) {
        this.slots=slots; this.bookings=bookings; this.evaluations=evaluations;
        this.placementClient=placementClient; this.gradeAMinPercent=gradeAMinPercent;
    }

    @Transactional(readOnly = true)
    public List<AssessmentModels.ExamSlot> listSlots() {
        return slots.findAll().stream()
                .map(s -> new AssessmentModels.ExamSlot(s.getSlotId(),s.getExamDate(),s.getStartTime(),
                        s.getMaxCapacity(),s.getBookedCount(),s.getMode()))
                .sorted((a,b) -> {
                    int date = a.examDate().compareTo(b.examDate());
                    return date != 0 ? date : a.startTime().compareTo(b.startTime());
                }).toList();
    }

    @Transactional
    public BookingResponse book(BookingRequest request) {
        var existing = bookings.findByStudentIdAndSlotId(request.studentId(), request.slotId());
        if (existing.isPresent()) return toResponse(existing.get());
        ExamSlotEntity slot = slots.findLockedById(request.slotId())
                .orElseThrow(() -> ApiException.notFound("Exam slot was not found"));
        if (slot.getBookedCount() >= slot.getMaxCapacity()) throw ApiException.conflict("Exam slot is full");
        slot.incrementBookedCount();
        Instant now = Instant.now();
        ExamBookingEntity saved = bookings.save(new ExamBookingEntity(UUID.randomUUID().toString(),
                request.studentId(),request.academicYear(),request.slotId(),"EXAM_SCHEDULED",now));
        return toResponse(saved);
    }

    @Transactional
    public EvaluationResponse evaluate(String attemptId, EvaluationRequest request) {
        var existing = evaluations.findById(attemptId);
        if (existing.isPresent()) return toResponse(existing.get(), bookings.findById(attemptId)
                .orElseThrow(() -> ApiException.notFound("Exam booking was not found")).getStudentId());
        ExamBookingEntity attempt = bookings.findById(attemptId)
                .orElseThrow(() -> ApiException.notFound("Exam booking was not found"));
        if (request.score().compareTo(request.maxScore()) > 0) {
            throw ApiException.badRequest("Score cannot exceed maxScore");
        }
        BigDecimal percentage = request.score().multiply(BigDecimal.valueOf(100))
                .divide(request.maxScore(), 2, RoundingMode.HALF_UP);
        String tier = percentage.compareTo(gradeAMinPercent) >= 0 ? "A" : "B";
        placementClient.publishEvaluation(new ExamEvaluatedEvent(attemptId,attempt.getStudentId(),
                attempt.getAcademicYear(),tier,percentage));
        ExamEvaluationEntity saved = evaluations.save(new ExamEvaluationEntity(attemptId,request.score(),
                request.maxScore(),percentage,tier,"EVALUATED"));
        return toResponse(saved,attempt.getStudentId());
    }

    private BookingResponse toResponse(ExamBookingEntity b) {
        return new BookingResponse(b.getAttemptId(),b.getStudentId(),b.getAcademicYear(),b.getSlotId(),b.getStatus(),b.getBookedAt());
    }
    private EvaluationResponse toResponse(ExamEvaluationEntity e,String studentId) {
        return new EvaluationResponse(e.getAttemptId(),studentId,e.getScore(),e.getMaxScore(),e.getPercentage(),e.getGradeTier(),e.getStatus());
    }
}
