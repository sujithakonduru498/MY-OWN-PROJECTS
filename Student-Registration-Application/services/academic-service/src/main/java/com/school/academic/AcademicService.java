package com.school.academic;

import com.school.academic.AcademicModels.*;
import com.school.common.ApiException;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AcademicService {
    private final ClassSessionRepository sessions;
    private final HomeworkRepository homework;
    public AcademicService(ClassSessionRepository sessions,HomeworkRepository homework){this.sessions=sessions;this.homework=homework;}
    @Transactional
    public ClassSessionView createSession(ClassSessionRequest r){
        String mode=r.deliveryMode().toUpperCase();
        if(!mode.equals("ONLINE")&&!mode.equals("OFFLINE"))throw ApiException.badRequest("deliveryMode must be ONLINE or OFFLINE");
        if(mode.equals("ONLINE")&&(r.meetingUrl()==null||r.meetingUrl().isBlank()))throw ApiException.badRequest("meetingUrl is required for an online class");
        if(mode.equals("OFFLINE")&&(r.classroom()==null||r.classroom().isBlank()))throw ApiException.badRequest("classroom is required for an offline class");
        String attendance=r.teacherAttendance().toUpperCase();
        if(!List.of("PRESENT","SUBSTITUTE_ASSIGNED","ABSENT").contains(attendance))throw ApiException.badRequest("teacherAttendance must be PRESENT, SUBSTITUTE_ASSIGNED, or ABSENT");
        return view(sessions.save(new ClassSessionEntity(UUID.randomUUID().toString(),r.sectionId(),r.subject(),r.teacherId(),
                r.date(),r.startTime(),mode,r.meetingUrl(),r.classroom(),attendance)));
    }
    @Transactional
    public HomeworkView createHomework(HomeworkRequest r){
        return view(homework.save(new HomeworkEntity(UUID.randomUUID().toString(),r.sectionId(),r.subject(),r.title(),
                r.dueDate(),r.attachmentLinks()==null?List.of():r.attachmentLinks())));
    }
    @Transactional(readOnly=true)
    public MonthlyDashboardResponse monthlyDashboard(String sectionId,String monthValue){
        YearMonth month; try{month=YearMonth.parse(monthValue);}catch(DateTimeParseException ex){throw ApiException.badRequest("month must use YYYY-MM format");}
        List<ClassSessionView> classViews=sessions.findAll().stream().filter(e->e.getSectionId().equals(sectionId))
                .filter(e->YearMonth.from(e.getDate()).equals(month)).map(this::view)
                .sorted((a,b)->{int c=a.date().compareTo(b.date());return c!=0?c:a.startTime().compareTo(b.startTime());}).toList();
        List<HomeworkView> homeworkViews=homework.findAll().stream().filter(e->e.getSectionId().equals(sectionId))
                .filter(e->YearMonth.from(e.getDueDate()).equals(month)).map(this::view)
                .sorted((a,b)->a.dueDate().compareTo(b.dueDate())).toList();
        int online=(int)classViews.stream().filter(e->e.deliveryMode().equals("ONLINE")).count();
        int present=(int)classViews.stream().filter(e->List.of("PRESENT","SUBSTITUTE_ASSIGNED").contains(e.teacherAttendance())).count();
        return new MonthlyDashboardResponse(sectionId,month.toString(),classViews.size(),online,classViews.size()-online,present,classViews,homeworkViews);
    }
    private ClassSessionView view(ClassSessionEntity e){return new ClassSessionView(e.getId(),e.getSectionId(),e.getSubject(),e.getTeacherId(),e.getDate(),e.getStartTime(),e.getDeliveryMode(),e.getMeetingUrl(),e.getClassroom(),e.getTeacherAttendance());}
    private HomeworkView view(HomeworkEntity e){return new HomeworkView(e.getId(),e.getSectionId(),e.getSubject(),e.getTitle(),e.getDueDate(),e.getAttachmentLinks());}
}
