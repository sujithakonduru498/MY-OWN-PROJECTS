package com.school.progress;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FacultyNoteRepository extends JpaRepository<FacultyNoteEntity,String> {
 List<FacultyNoteEntity> findByStudentId(String studentId);
}
