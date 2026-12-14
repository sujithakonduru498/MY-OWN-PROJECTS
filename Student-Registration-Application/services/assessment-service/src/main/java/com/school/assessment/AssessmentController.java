package com.school.assessment;

import com.school.assessment.AssessmentModels.BookingRequest;
import com.school.assessment.AssessmentModels.BookingResponse;
import com.school.assessment.AssessmentModels.EvaluationRequest;
import com.school.assessment.AssessmentModels.EvaluationResponse;
import com.school.assessment.AssessmentModels.ExamSlot;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/exams")
public class AssessmentController {
    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @GetMapping("/slots")
    public List<ExamSlot> slots() {
        return assessmentService.listSlots();
    }

    @PostMapping("/bookings")
    public BookingResponse book(@Valid @RequestBody BookingRequest request) {
        return assessmentService.book(request);
    }

    @PostMapping("/{attemptId}/evaluate")
    public EvaluationResponse evaluate(
            @PathVariable String attemptId,
            @Valid @RequestBody EvaluationRequest request) {
        return assessmentService.evaluate(attemptId, request);
    }
}
