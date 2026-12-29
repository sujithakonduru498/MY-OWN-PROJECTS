package com.school.progress;
import jakarta.persistence.*;
@Entity @Table(name="faculty_notes")
public class FacultyNoteEntity {
 @Id @Column(name="note_id",length=36) private String id;
 @Column(name="student_id",nullable=false,length=36) private String studentId;
 @Column(name="exam_id",nullable=false,length=36) private String examId;
 @Column(name="subject_id",nullable=false,length=64) private String subjectId;
 @Column(nullable=false,length=2000) private String observation;
 @Column(name="action_plan",nullable=false,length=2000) private String actionPlan;
 protected FacultyNoteEntity(){}
 FacultyNoteEntity(String id,String student,String exam,String subject,String observation,String plan){
  this.id=id;studentId=student;examId=exam;subjectId=subject;this.observation=observation;actionPlan=plan;
 }
 String getId(){return id;} String getStudentId(){return studentId;} String getExamId(){return examId;} String getSubjectId(){return subjectId;}
 String getObservation(){return observation;} String getActionPlan(){return actionPlan;}
}
