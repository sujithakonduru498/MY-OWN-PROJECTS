package com.school.assessment;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ExamBookingRepository extends JpaRepository<ExamBookingEntity,String> {
    Optional<ExamBookingEntity> findByStudentIdAndSlotId(String studentId,String slotId);
}
