package com.school.academic;

import com.school.academic.AcademicModels.ClassSessionRequest;
import com.school.academic.AcademicModels.ClassSessionView;
import com.school.academic.AcademicModels.HomeworkRequest;
import com.school.academic.AcademicModels.HomeworkView;
import com.school.academic.AcademicModels.MonthlyDashboardResponse;
import com.school.common.ApiException;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class AcademicService {
    private final Map<String, ClassSessionView> sessions = new ConcurrentHashMap<>();
    private final Map<String, HomeworkView> homework = new ConcurrentHashMap<>();

    public ClassSessionView createSession(ClassSessionRequest request) {
        String mode = request.deliveryMode().toUpperCase();
        if (!mode.equals("ONLINE") && !mode.equals("OFFLINE")) {
            throw ApiException.badRequest("deliveryMode must be ONLINE or OFFLINE");
        }
        if (mode.equals("ONLINE") && (request.meetingUrl() == null || request.meetingUrl().isBlank())) {
            throw ApiException.badRequest("meetingUrl is required for an online class");
        }
        if (mode.equals("OFFLINE") && (request.classroom() == null || request.classroom().isBlank())) {
            throw ApiException.badRequest("classroom is required for an offline class");
        }
        String attendance = request.teacherAttendance().toUpperCase();
        if (!List.of("PRESENT", "SUBSTITUTE_ASSIGNED", "ABSENT").contains(attendance)) {
            throw ApiException.badRequest("teacherAttendance must be PRESENT, SUBSTITUTE_ASSIGNED, or ABSENT");
        }

        ClassSessionView view = new ClassSessionView(
                UUID.randomUUID().toString(),
                request.sectionId(),
                request.subject(),
                request.teacherId(),
                request.date(),
                request.startTime(),
                mode,
                request.meetingUrl(),
                request.classroom(),
                attendance);
        sessions.put(view.sessionId(), view);
        return view;
    }

    public HomeworkView createHomework(HomeworkRequest request) {
        HomeworkView view = new HomeworkView(
                UUID.randomUUID().toString(),
                request.sectionId(),
                request.subject(),
                request.title(),
                request.dueDate(),
                request.attachmentLinks() == null ? List.of() : List.copyOf(request.attachmentLinks()));
        homework.put(view.homeworkId(), view);
        return view;
    }

    public MonthlyDashboardResponse monthlyDashboard(String sectionId, String monthValue) {
        YearMonth month;
        try {
            month = YearMonth.parse(monthValue);
        } catch (DateTimeParseException exception) {
            throw ApiException.badRequest("month must use YYYY-MM format");
        }
        List<ClassSessionView> monthSessions = sessions.values().stream()
                .filter(item -> item.sectionId().equals(sectionId))
                .filter(item -> YearMonth.from(item.date()).equals(month))
                .sorted((left, right) -> {
                    int dateOrder = left.date().compareTo(right.date());
                    return dateOrder != 0 ? dateOrder : left.startTime().compareTo(right.startTime());
                })
                .toList();
        List<HomeworkView> monthHomework = homework.values().stream()
                .filter(item -> item.sectionId().equals(sectionId))
                .filter(item -> YearMonth.from(item.dueDate()).equals(month))
                .sorted((left, right) -> left.dueDate().compareTo(right.dueDate()))
                .toList();
        int online = (int) monthSessions.stream().filter(item -> item.deliveryMode().equals("ONLINE")).count();
        int offline = monthSessions.size() - online;
        int facultyPresent = (int) monthSessions.stream()
                .filter(item -> item.teacherAttendance().equals("PRESENT")
                        || item.teacherAttendance().equals("SUBSTITUTE_ASSIGNED"))
                .count();
        return new MonthlyDashboardResponse(
                sectionId,
                month.toString(),
                monthSessions.size(),
                online,
                offline,
                facultyPresent,
                monthSessions,
                monthHomework);
    }
}
