package com.school.assessment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity @Table(name = "exam_bookings")
public class ExamBookingEntity {
    @Id @Column(name = "attempt_id", length = 36) private String attemptId;
    @Column(name = "student_id", nullable = false, length = 36) private String studentId;
    @Column(name = "academic_year", nullable = false, length = 32) private String academicYear;
    @Column(name = "slot_id", nullable = false, length = 64) private String slotId;
    @Column(nullable = false, length = 32) private String status;
    @Column(name = "booked_at", nullable = false) private Instant bookedAt;
    protected ExamBookingEntity() {}
    public ExamBookingEntity(String id,String student,String year,String slot,String status,Instant at) {
        this.attemptId=id;this.studentId=student;this.academicYear=year;this.slotId=slot;this.status=status;this.bookedAt=at;
    }
    public String getAttemptId(){return attemptId;} public String getStudentId(){return studentId;}
    public String getAcademicYear(){return academicYear;} public String getSlotId(){return slotId;}
    public String getStatus(){return status;} public Instant getBookedAt(){return bookedAt;}
}
