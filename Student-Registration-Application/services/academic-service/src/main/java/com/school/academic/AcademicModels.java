package com.school.academic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class AcademicModels {
    private AcademicModels() {
    }

    public record ClassSessionRequest(
            @NotBlank String sectionId,
            @NotBlank String subject,
            @NotBlank String teacherId,
            @NotNull LocalDate date,
            @NotNull LocalTime startTime,
            @NotBlank String deliveryMode,
            String meetingUrl,
            String classroom,
            @NotBlank String teacherAttendance) {
    }

    public record HomeworkRequest(
            @NotBlank String sectionId,
            @NotBlank String subject,
            @NotBlank String title,
            @NotNull LocalDate dueDate,
            List<String> attachmentLinks) {
    }

    public record ClassSessionView(
            String sessionId,
            String sectionId,
            String subject,
            String teacherId,
            LocalDate date,
            LocalTime startTime,
            String deliveryMode,
            String meetingUrl,
            String classroom,
            String teacherAttendance) {
    }

    public record HomeworkView(
            String homeworkId,
            String sectionId,
            String subject,
            String title,
            LocalDate dueDate,
            List<String> attachmentLinks) {
    }

    public record MonthlyDashboardResponse(
            String sectionId,
            String month,
            int totalClasses,
            int onlineClassCount,
            int offlineClassCount,
            int facultyPresentCount,
            List<ClassSessionView> sessions,
            List<HomeworkView> homework) {
    }
}
