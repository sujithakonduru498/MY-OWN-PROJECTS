package com.school.academic;

import com.school.academic.AcademicModels.ClassSessionRequest;
import com.school.academic.AcademicModels.ClassSessionView;
import com.school.academic.AcademicModels.HomeworkRequest;
import com.school.academic.AcademicModels.HomeworkView;
import com.school.academic.AcademicModels.MonthlyDashboardResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AcademicController {
    private final AcademicService academicService;

    public AcademicController(AcademicService academicService) {
        this.academicService = academicService;
    }

    @PostMapping("/academic/sessions")
    public ClassSessionView createSession(@Valid @RequestBody ClassSessionRequest request) {
        return academicService.createSession(request);
    }

    @PostMapping("/academic/homework")
    public HomeworkView createHomework(@Valid @RequestBody HomeworkRequest request) {
        return academicService.createHomework(request);
    }

    @GetMapping("/dashboard/monthly")
    public MonthlyDashboardResponse monthlyDashboard(
            @RequestParam("section_id") String sectionId,
            @RequestParam String month) {
        return academicService.monthlyDashboard(sectionId, month);
    }

    @GetMapping("/sections/{sectionId}/dashboard")
    public MonthlyDashboardResponse sectionDashboard(
            @PathVariable String sectionId,
            @RequestParam String month) {
        return academicService.monthlyDashboard(sectionId, month);
    }
}
