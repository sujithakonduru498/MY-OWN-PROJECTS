package com.school.progress;

import com.school.progress.ProgressModels.FacultyNote;
import com.school.progress.ProgressModels.FacultyNoteRequest;
import com.school.progress.ProgressModels.MarkRequest;
import com.school.progress.ProgressModels.ProgressCardResponse;
import com.school.progress.ProgressModels.SubjectMark;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/students/{studentId}/progress-card")
public class ProgressController {
    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping
    public ProgressCardResponse get(@PathVariable String studentId) {
        return progressService.getProgressCard(studentId);
    }

    @PostMapping("/marks")
    public SubjectMark addMark(
            @PathVariable String studentId,
            @Valid @RequestBody MarkRequest request) {
        return progressService.addMark(studentId, request);
    }

    @PostMapping("/notes")
    public FacultyNote addNote(
            @PathVariable String studentId,
            @Valid @RequestBody FacultyNoteRequest request) {
        return progressService.addNote(studentId, request);
    }
}
