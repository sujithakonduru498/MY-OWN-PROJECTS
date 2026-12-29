package com.school.assessment;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface ExamSlotRepository extends JpaRepository<ExamSlotEntity,String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ExamSlotEntity s where s.slotId = :id")
    Optional<ExamSlotEntity> findLockedById(@Param("id") String id);
}
