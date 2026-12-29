CREATE TABLE enrollments (
    enrollment_id VARCHAR(36) PRIMARY KEY,
    student_id VARCHAR(36) NOT NULL,
    academic_year VARCHAR(32) NOT NULL,
    grade_tier VARCHAR(8) NOT NULL,
    section_name VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL,
    enrolled_at TIMESTAMP NOT NULL,
    attempt_id VARCHAR(36) NOT NULL UNIQUE,
    CONSTRAINT uq_enrollment_student_year UNIQUE (student_id, academic_year)
);

CREATE TABLE fee_ledgers (
    ledger_id VARCHAR(36) PRIMARY KEY,
    enrollment_id VARCHAR(36) NOT NULL UNIQUE,
    annual_amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(8) NOT NULL,
    status VARCHAR(32) NOT NULL,
    rule_version VARCHAR(32) NOT NULL,
    CONSTRAINT fk_fee_ledger_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id)
        ON DELETE CASCADE
);
