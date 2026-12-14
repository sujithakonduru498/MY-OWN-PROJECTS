package com.school.progress;

import com.school.common.ApiException;
import com.school.progress.ProgressModels.FacultyNote;
import com.school.progress.ProgressModels.FacultyNoteRequest;
import com.school.progress.ProgressModels.MarkRequest;
import com.school.progress.ProgressModels.ProgressCardResponse;
import com.school.progress.ProgressModels.SubjectMark;
import com.school.progress.ProgressModels.TrendPoint;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class ProgressService {
    private final Map<String, List<SubjectMark>> marksByStudent = new ConcurrentHashMap<>();
    private final Map<String, List<FacultyNote>> notesByStudent = new ConcurrentHashMap<>();

    public synchronized SubjectMark addMark(String studentId, MarkRequest request) {
        if (request.marksObtained().compareTo(request.maxMarks()) > 0) {
            throw ApiException.badRequest("marksObtained cannot exceed maxMarks");
        }
        BigDecimal percentage = request.marksObtained()
                .multiply(BigDecimal.valueOf(100))
                .divide(request.maxMarks(), 2, RoundingMode.HALF_UP);
        SubjectMark mark = new SubjectMark(
                UUID.randomUUID().toString(),
                request.examName(),
                request.academicYear(),
                request.subject(),
                request.examDate(),
                request.marksObtained(),
                request.maxMarks(),
                percentage);
        List<SubjectMark> studentMarks = new ArrayList<>(marksByStudent.getOrDefault(studentId, List.of()));
        studentMarks.add(mark);
        marksByStudent.put(studentId, List.copyOf(studentMarks));
        return mark;
    }

    public synchronized FacultyNote addNote(String studentId, FacultyNoteRequest request) {
        FacultyNote note = new FacultyNote(
                UUID.randomUUID().toString(),
                request.examId(),
                request.subjectId(),
                request.observation(),
                request.actionPlan());
        List<FacultyNote> studentNotes = new ArrayList<>(notesByStudent.getOrDefault(studentId, List.of()));
        studentNotes.add(note);
        notesByStudent.put(studentId, List.copyOf(studentNotes));
        return note;
    }

    public ProgressCardResponse getProgressCard(String studentId) {
        List<SubjectMark> marks = marksByStudent.getOrDefault(studentId, List.of()).stream()
                .sorted(Comparator.comparing(SubjectMark::examDate))
                .toList();
        List<FacultyNote> notes = notesByStudent.getOrDefault(studentId, List.of());
        Map<String, List<SubjectMark>> byExam = marks.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        item -> item.examName() + "|" + item.academicYear()));
        List<TrendPoint> trends = byExam.entrySet().stream()
                .map(entry -> {
                    List<SubjectMark> examMarks = entry.getValue();
                    BigDecimal average = examMarks.stream()
                            .map(SubjectMark::percentage)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(BigDecimal.valueOf(examMarks.size()), 2, RoundingMode.HALF_UP);
                    SubjectMark first = examMarks.get(0);
                    return new TrendPoint(first.examName(), first.academicYear(), average);
                })
                .sorted(Comparator.comparing(TrendPoint::academicYear).thenComparing(TrendPoint::examName))
                .toList();
        return new ProgressCardResponse(studentId, marks, notes, trends);
    }
}
