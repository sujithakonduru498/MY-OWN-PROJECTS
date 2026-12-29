package com.school.progress;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="subject_marks")
public class SubjectMarkEntity {
 @Id @Column(name="mark_id",length=36) private String id;
 @Column(name="student_id",nullable=false,length=36) private String studentId;
 @Column(name="exam_name",nullable=false) private String examName;
 @Column(name="academic_year",nullable=false,length=32) private String academicYear;
 @Column(nullable=false) private String subject;
 @Column(name="exam_date",nullable=false) private LocalDate examDate;
 @Column(name="marks_obtained",nullable=false,precision=12,scale=2) private BigDecimal obtained;
 @Column(name="max_marks",nullable=false,precision=12,scale=2) private BigDecimal maxMarks;
 @Column(nullable=false,precision=6,scale=2) private BigDecimal percentage;
 protected SubjectMarkEntity(){}
 SubjectMarkEntity(String id,String studentId,String exam,String year,String subject,LocalDate date,BigDecimal obtained,BigDecimal max,BigDecimal percentage){
  this.id=id;this.studentId=studentId;examName=exam;academicYear=year;this.subject=subject;examDate=date;this.obtained=obtained;maxMarks=max;this.percentage=percentage;
 }
 String getId(){return id;} String getStudentId(){return studentId;} String getExamName(){return examName;} String getAcademicYear(){return academicYear;}
 String getSubject(){return subject;} LocalDate getExamDate(){return examDate;} BigDecimal getObtained(){return obtained;} BigDecimal getMaxMarks(){return maxMarks;} BigDecimal getPercentage(){return percentage;}
}
