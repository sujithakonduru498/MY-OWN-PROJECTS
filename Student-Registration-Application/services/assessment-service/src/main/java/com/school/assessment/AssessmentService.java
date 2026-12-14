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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AssessmentService {
    private final Map<String, SlotState> slots = new ConcurrentHashMap<>();
    private final Map<String, BookingResponse> attempts = new ConcurrentHashMap<>();
    private final Map<String, EvaluationResponse> evaluations = new ConcurrentHashMap<>();
    private final Map<String, String> studentSlotIndex = new ConcurrentHashMap<>();
    private final PlacementClient placementClient;
    private final BigDecimal gradeAMinPercent;

    public AssessmentService(
            PlacementClient placementClient,
            @Value("${assessment.grade-a-min-percent:75}") BigDecimal gradeAMinPercent) {
        this.placementClient = placementClient;
        this.gradeAMinPercent = gradeAMinPercent;
        LocalDate firstExamDate = LocalDate.now().plusDays(7);
        slots.put("SLOT-001", new SlotState("SLOT-001", firstExamDate, LocalTime.of(9, 0), 30, "OFFLINE"));
        slots.put("SLOT-002", new SlotState("SLOT-002", firstExamDate, LocalTime.of(13, 0), 30, "OFFLINE"));
        slots.put("SLOT-003", new SlotState("SLOT-003", firstExamDate.plusDays(2), LocalTime.of(10, 0), 20, "ONLINE"));
    }

    public List<AssessmentModels.ExamSlot> listSlots() {
        return slots.values().stream()
                .map(SlotState::toResponse)
                .sorted((left, right) -> {
                    int dateOrder = left.examDate().compareTo(right.examDate());
                    return dateOrder != 0 ? dateOrder : left.startTime().compareTo(right.startTime());
                })
                .toList();
    }

    public synchronized BookingResponse book(BookingRequest request) {
        String key = request.studentId() + ":" + request.slotId();
        String existingAttemptId = studentSlotIndex.get(key);
        if (existingAttemptId != null) {
            return attempts.get(existingAttemptId);
        }

        SlotState slot = slots.get(request.slotId());
        if (slot == null) {
            throw ApiException.notFound("Exam slot was not found");
        }
        if (slot.bookedCount >= slot.maxCapacity) {
            throw ApiException.conflict("Exam slot is full");
        }

        slot.bookedCount++;
        BookingResponse response = new BookingResponse(
                UUID.randomUUID().toString(),
                request.studentId(),
                request.academicYear(),
                slot.slotId,
                "EXAM_SCHEDULED",
                Instant.now());
        attempts.put(response.attemptId(), response);
        studentSlotIndex.put(key, response.attemptId());
        return response;
    }

    public synchronized EvaluationResponse evaluate(String attemptId, EvaluationRequest request) {
        EvaluationResponse existing = evaluations.get(attemptId);
        if (existing != null) {
            return existing;
        }
        BookingResponse attempt = attempts.get(attemptId);
        if (attempt == null) {
            throw ApiException.notFound("Exam booking was not found");
        }
        if (request.score().compareTo(request.maxScore()) > 0) {
            throw ApiException.badRequest("Score cannot exceed maxScore");
        }

        BigDecimal percentage = request.score()
                .multiply(BigDecimal.valueOf(100))
                .divide(request.maxScore(), 2, RoundingMode.HALF_UP);
        String gradeTier = percentage.compareTo(gradeAMinPercent) >= 0 ? "A" : "B";
        ExamEvaluatedEvent event = new ExamEvaluatedEvent(
                attemptId,
                attempt.studentId(),
                attempt.academicYear(),
                gradeTier,
                percentage);

        placementClient.publishEvaluation(event);
        EvaluationResponse result = new EvaluationResponse(
                attemptId,
                attempt.studentId(),
                request.score(),
                request.maxScore(),
                percentage,
                gradeTier,
                "EVALUATED");
        evaluations.put(attemptId, result);
        return result;
    }

    private static final class SlotState {
        private final String slotId;
        private final LocalDate examDate;
        private final LocalTime startTime;
        private final int maxCapacity;
        private final String mode;
        private int bookedCount;

        private SlotState(
                String slotId,
                LocalDate examDate,
                LocalTime startTime,
                int maxCapacity,
                String mode) {
            this.slotId = slotId;
            this.examDate = examDate;
            this.startTime = startTime;
            this.maxCapacity = maxCapacity;
            this.mode = mode;
        }

        private AssessmentModels.ExamSlot toResponse() {
            return new AssessmentModels.ExamSlot(slotId, examDate, startTime, maxCapacity, bookedCount, mode);
        }
    }
}
