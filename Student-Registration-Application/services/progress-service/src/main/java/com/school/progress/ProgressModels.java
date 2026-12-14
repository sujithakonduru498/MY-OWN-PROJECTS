package com.school.progress;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ProgressModels {
    private ProgressModels() {
    }

    public record MarkRequest(
            @NotBlank String examName,
            @NotBlank String academicYear,
            @NotBlank String subject,
            @NotNull LocalDate examDate,
            @NotNull @DecimalMin("0.0") BigDecimal marksObtained,
            @NotNull @DecimalMin("0.01") BigDecimal maxMarks) {
    }

    public record SubjectMark(
            String markId,
            String examName,
            String academicYear,
            String subject,
            LocalDate examDate,
            BigDecimal marksObtained,
            BigDecimal maxMarks,
            BigDecimal percentage) {
    }

    public record FacultyNoteRequest(
            @NotBlank String examId,
            @NotBlank String subjectId,
            @NotBlank String observation,
            @NotBlank String actionPlan) {
    }

    public record FacultyNote(
            String noteId,
            String examId,
            String subjectId,
            String observation,
            String actionPlan) {
    }

    public record TrendPoint(
            String examName,
            String academicYear,
            BigDecimal averagePercentage) {
    }

    public record ProgressCardResponse(
            String studentId,
            List<SubjectMark> subjectMarks,
            List<FacultyNote> facultyNotes,
            List<TrendPoint> historicalTrend) {
    }
}
