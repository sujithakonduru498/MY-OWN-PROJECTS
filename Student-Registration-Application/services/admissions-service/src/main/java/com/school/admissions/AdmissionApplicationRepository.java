package com.school.admissions;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdmissionApplicationRepository extends JpaRepository<AdmissionApplicationEntity, String> {
    Optional<AdmissionApplicationEntity> findByStudentId(String studentId);
    Optional<AdmissionApplicationEntity> findByIdempotencyKey(String idempotencyKey);
}
