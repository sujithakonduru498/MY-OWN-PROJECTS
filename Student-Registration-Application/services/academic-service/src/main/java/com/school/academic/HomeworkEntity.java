package com.school.academic;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.*;
@Entity @Table(name="homework")
public class HomeworkEntity {
 @Id @Column(name="homework_id",length=36) private String id;
 @Column(name="section_id",nullable=false,length=64) private String sectionId;
 @Column(nullable=false) private String subject;
 @Column(nullable=false,length=500) private String title;
 @Column(name="due_date",nullable=false) private LocalDate dueDate;
 @ElementCollection(fetch=FetchType.EAGER)
 @CollectionTable(name="homework_attachments",joinColumns=@JoinColumn(name="homework_id"))
 @Column(name="attachment_link",nullable=false,length=2000)
 private List<String> attachmentLinks=new ArrayList<>();
 protected HomeworkEntity(){}
 HomeworkEntity(String id,String section,String subject,String title,LocalDate due,List<String> links){
  this.id=id;sectionId=section;this.subject=subject;this.title=title;dueDate=due;attachmentLinks=new ArrayList<>(links);
 }
 String getId(){return id;} String getSectionId(){return sectionId;} String getSubject(){return subject;}
 String getTitle(){return title;} LocalDate getDueDate(){return dueDate;} List<String> getAttachmentLinks(){return List.copyOf(attachmentLinks);}
}
