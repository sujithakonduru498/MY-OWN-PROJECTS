package com.school.placement;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FeeLedgerRepository extends JpaRepository<FeeLedgerEntity,String> {
 java.util.Optional<FeeLedgerEntity> findByEnrollmentId(String enrollmentId);
}
