package com.school.placement;

import com.school.placement.PlacementModels.ExamEvaluatedEvent;
import com.school.placement.PlacementModels.FeeLedgerResponse;
import com.school.placement.PlacementModels.PlacementResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class PlacementFeeController {
    private final PlacementFeeService placementFeeService;

    public PlacementFeeController(PlacementFeeService placementFeeService) {
        this.placementFeeService = placementFeeService;
    }

    @PostMapping("/internal/exam-evaluated")
    public PlacementResponse acceptEvaluation(@Valid @RequestBody ExamEvaluatedEvent event) {
        return placementFeeService.enroll(event);
    }

    @GetMapping("/enrollments/{studentId}")
    public PlacementResponse enrollment(@PathVariable String studentId) {
        return placementFeeService.getEnrollment(studentId);
    }

    @GetMapping("/fees/ledgers/{studentId}")
    public FeeLedgerResponse feeLedger(@PathVariable String studentId) {
        return placementFeeService.getFeeLedger(studentId);
    }
}
