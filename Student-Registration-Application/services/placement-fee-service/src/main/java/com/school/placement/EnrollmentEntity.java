package com.school.placement;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="enrollments")
public class EnrollmentEntity {
 @Id @Column(name="enrollment_id",length=36) private String id;
 @Column(name="student_id",nullable=false,length=36) private String studentId;
 @Column(name="academic_year",nullable=false,length=32) private String year;
 @Column(name="grade_tier",nullable=false,length=8) private String tier;
 @Column(name="section_name",nullable=false,length=64) private String section;
 @Column(nullable=false,length=32) private String status;
 @Column(name="enrolled_at",nullable=false) private Instant enrolledAt;
 @Column(name="attempt_id",nullable=false,unique=true,length=36) private String attemptId;
 protected EnrollmentEntity(){}
 EnrollmentEntity(String id,String studentId,String year,String tier,String section,String status,Instant at,String attemptId){
  this.id=id;this.studentId=studentId;this.year=year;this.tier=tier;this.section=section;this.status=status;this.enrolledAt=at;this.attemptId=attemptId;
 }
 public String getId(){return id;} public String getStudentId(){return studentId;} public String getYear(){return year;}
 public String getTier(){return tier;} public String getSection(){return section;} public String getStatus(){return status;}
 public Instant getEnrolledAt(){return enrolledAt;} public String getAttemptId(){return attemptId;}
}
