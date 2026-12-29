package com.school.progress;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SubjectMarkRepository extends JpaRepository<SubjectMarkEntity,String> {
 List<SubjectMarkEntity> findByStudentIdOrderByExamDate(String studentId);
}
