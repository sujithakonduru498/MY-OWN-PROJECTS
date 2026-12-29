package com.school.assessment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity @Table(name = "exam_slots")
public class ExamSlotEntity {
    @Id @Column(name = "slot_id", length = 64) private String slotId;
    @Column(name = "exam_date", nullable = false) private LocalDate examDate;
    @Column(name = "start_time", nullable = false) private LocalTime startTime;
    @Column(name = "max_capacity", nullable = false) private int maxCapacity;
    @Column(name = "booked_count", nullable = false) private int bookedCount;
    @Column(nullable = false, length = 32) private String mode;
    protected ExamSlotEntity() {}
    public ExamSlotEntity(String id, LocalDate date, LocalTime time, int capacity, String mode) {
        this.slotId=id; this.examDate=date; this.startTime=time; this.maxCapacity=capacity; this.mode=mode;
    }
    public String getSlotId(){return slotId;} public LocalDate getExamDate(){return examDate;}
    public LocalTime getStartTime(){return startTime;} public int getMaxCapacity(){return maxCapacity;}
    public int getBookedCount(){return bookedCount;} public String getMode(){return mode;}
    public void incrementBookedCount(){bookedCount++;}
}
