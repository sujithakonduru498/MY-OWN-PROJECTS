package com.school.progress;

import com.school.common.ApiException;
import com.school.progress.ProgressModels.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgressService {
    private final SubjectMarkRepository marks;
    private final FacultyNoteRepository notes;
    public ProgressService(SubjectMarkRepository marks,FacultyNoteRepository notes){this.marks=marks;this.notes=notes;}
    @Transactional
    public SubjectMark addMark(String studentId,MarkRequest r){
        if(r.marksObtained().compareTo(r.maxMarks())>0)throw ApiException.badRequest("marksObtained cannot exceed maxMarks");
        BigDecimal pct=r.marksObtained().multiply(BigDecimal.valueOf(100)).divide(r.maxMarks(),2,RoundingMode.HALF_UP);
        SubjectMarkEntity e=marks.save(new SubjectMarkEntity(UUID.randomUUID().toString(),studentId,r.examName(),r.academicYear(),r.subject(),r.examDate(),r.marksObtained(),r.maxMarks(),pct));
        return mark(e);
    }
    @Transactional
    public FacultyNote addNote(String studentId,FacultyNoteRequest r){
        FacultyNoteEntity e=notes.save(new FacultyNoteEntity(UUID.randomUUID().toString(),studentId,r.examId(),r.subjectId(),r.observation(),r.actionPlan()));
        return note(e);
    }
    @Transactional(readOnly=true)
    public ProgressCardResponse getProgressCard(String studentId){
        List<SubjectMark> studentMarks=marks.findByStudentIdOrderByExamDate(studentId).stream().map(this::mark).toList();
        List<FacultyNote> studentNotes=notes.findByStudentId(studentId).stream().map(this::note).toList();
        Map<String,List<SubjectMark>> byExam=studentMarks.stream().collect(java.util.stream.Collectors.groupingBy(m->m.examName()+"|"+m.academicYear()));
        List<TrendPoint> trends=byExam.values().stream().map(group->{
            BigDecimal avg=group.stream().map(SubjectMark::percentage).reduce(BigDecimal.ZERO,BigDecimal::add)
                    .divide(BigDecimal.valueOf(group.size()),2,RoundingMode.HALF_UP);
            SubjectMark first=group.get(0);return new TrendPoint(first.examName(),first.academicYear(),avg);
        }).sorted(Comparator.comparing(TrendPoint::academicYear).thenComparing(TrendPoint::examName)).toList();
        return new ProgressCardResponse(studentId,studentMarks,studentNotes,trends);
    }
    private SubjectMark mark(SubjectMarkEntity e){return new SubjectMark(e.getId(),e.getExamName(),e.getAcademicYear(),e.getSubject(),e.getExamDate(),e.getObtained(),e.getMaxMarks(),e.getPercentage());}
    private FacultyNote note(FacultyNoteEntity e){return new FacultyNote(e.getId(),e.getExamId(),e.getSubjectId(),e.getObservation(),e.getActionPlan());}
}
