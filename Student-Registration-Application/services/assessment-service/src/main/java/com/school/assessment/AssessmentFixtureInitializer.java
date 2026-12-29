package com.school.assessment;

import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AssessmentFixtureInitializer implements ApplicationRunner {
    private final ExamSlotRepository slots;
    public AssessmentFixtureInitializer(ExamSlotRepository slots) { this.slots=slots; }
    @Override @Transactional
    public void run(ApplicationArguments args) {
        if (slots.count() != 0) return;
        LocalDate date=LocalDate.now().plusDays(7);
        slots.save(new ExamSlotEntity("SLOT-001",date,LocalTime.of(9,0),30,"OFFLINE"));
        slots.save(new ExamSlotEntity("SLOT-002",date,LocalTime.of(13,0),30,"OFFLINE"));
        slots.save(new ExamSlotEntity("SLOT-003",date.plusDays(2),LocalTime.of(10,0),20,"ONLINE"));
    }
}
