package com.school.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuardianStudentLinkRepository extends JpaRepository<GuardianStudentLink, String> {
    Optional<GuardianStudentLink> findByGuardianUserIdAndStudentId(String guardianUserId, String studentId);
}
