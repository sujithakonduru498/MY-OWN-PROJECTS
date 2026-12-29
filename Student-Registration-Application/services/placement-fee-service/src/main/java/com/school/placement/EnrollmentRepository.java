package com.school.placement;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EnrollmentRepository extends JpaRepository<EnrollmentEntity,String> {
 Optional<EnrollmentEntity> findByAttemptId(String attemptId);
 Optional<EnrollmentEntity> findFirstByStudentIdOrderByEnrolledAtDesc(String studentId);
 boolean existsByStudentIdAndYear(String studentId,String year);
}
