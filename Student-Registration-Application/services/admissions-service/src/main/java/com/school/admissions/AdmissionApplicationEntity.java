package com.school.admissions;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "admission_applications")
public class AdmissionApplicationEntity {
    @Id @Column(name = "application_id", length = 36)
    private String applicationId;
    @Column(name = "student_id", nullable = false, unique = true, length = 36)
    private String studentId;
    @Column(name = "academic_year", nullable = false, length = 32)
    private String academicYear;
    @Column(nullable = false, length = 32)
    private String status;
    @Column(name = "first_name", nullable = false, length = 128)
    private String firstName;
    @Column(name = "last_name", nullable = false, length = 128)
    private String lastName;
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "idempotency_key", nullable = false, unique = true)
    private String idempotencyKey;
    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ApplicationGuardianEntity> guardians = new ArrayList<>();

    protected AdmissionApplicationEntity() {}

    public AdmissionApplicationEntity(String applicationId, String studentId, String academicYear,
            String status, String firstName, String lastName, LocalDate dateOfBirth,
            Instant createdAt, String idempotencyKey) {
        this.applicationId = applicationId;
        this.studentId = studentId;
        this.academicYear = academicYear;
        this.status = status;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.createdAt = createdAt;
        this.idempotencyKey = idempotencyKey;
    }

    public void addGuardian(ApplicationGuardianEntity guardian) {
        guardians.add(guardian);
        guardian.setApplication(this);
    }

    public String getApplicationId() { return applicationId; }
    public String getStudentId() { return studentId; }
    public String getAcademicYear() { return academicYear; }
    public String getStatus() { return status; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public Instant getCreatedAt() { return createdAt; }
}

@Entity
@Table(name = "application_guardians")
class ApplicationGuardianEntity {
    @jakarta.persistence.Id
    @jakarta.persistence.GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;
    @jakarta.persistence.ManyToOne(fetch = FetchType.LAZY, optional = false)
    @jakarta.persistence.JoinColumn(name = "application_id", nullable = false)
    private AdmissionApplicationEntity application;
    @Column(nullable = false) private String name;
    @Column(nullable = false, length = 64) private String relationship;
    @Column(nullable = false, length = 64) private String phone;
    @Column(nullable = false) private String email;
    protected ApplicationGuardianEntity() {}
    ApplicationGuardianEntity(String name, String relationship, String phone, String email) {
        this.name = name;
        this.relationship = relationship;
        this.phone = phone;
        this.email = email;
    }
    void setApplication(AdmissionApplicationEntity application) { this.application = application; }
}
