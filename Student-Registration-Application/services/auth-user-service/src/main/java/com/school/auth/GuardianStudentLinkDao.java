package com.school.auth;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class GuardianStudentLinkDao {
    private final GuardianStudentLinkRepository repository;

    public GuardianStudentLinkDao(GuardianStudentLinkRepository repository) {
        this.repository = repository;
    }

    public List<GuardianStudentLink> findAll() {
        return repository.findAll();
    }

    public Optional<GuardianStudentLink> findById(String id) {
        return repository.findById(id);
    }

    public Optional<GuardianStudentLink> findByGuardianAndStudent(String guardianUserId, String studentId) {
        return repository.findByGuardianUserIdAndStudentId(guardianUserId, studentId);
    }

    public GuardianStudentLink save(GuardianStudentLink link) {
        return repository.save(link);
    }

    public void deleteById(String id) {
        repository.deleteById(id);
    }
}
