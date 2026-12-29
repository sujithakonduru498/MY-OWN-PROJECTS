package com.school.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "guardian_student_links")
public class GuardianStudentLink {
    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "guardian_user_id", nullable = false)
    private String guardianUserId;

    @Column(name = "student_id", nullable = false)
    private String studentId;

    @Column(nullable = false)
    private String relationship;

    @Column(nullable = false)
    private String status;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected GuardianStudentLink() {
    }

    public GuardianStudentLink(String id, String guardianUserId, String studentId,
                               String relationship, String status, Instant verifiedAt, Instant createdAt) {
        this.id = id;
        this.guardianUserId = guardianUserId;
        this.studentId = studentId;
        this.relationship = relationship;
        this.status = status;
        this.verifiedAt = verifiedAt;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getGuardianUserId() { return guardianUserId; }
    public String getStudentId() { return studentId; }
    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }
    public String getStatus() { return status; }
    public void setStatus(String status) {
        this.status = status;
        this.verifiedAt = "ACTIVE".equals(status) ? Instant.now() : this.verifiedAt;
    }
    public Instant getVerifiedAt() { return verifiedAt; }
    public Instant getCreatedAt() { return createdAt; }
}
