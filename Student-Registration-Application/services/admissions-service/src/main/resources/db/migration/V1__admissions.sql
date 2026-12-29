CREATE TABLE admission_applications (
    application_id VARCHAR(36) PRIMARY KEY,
    student_id VARCHAR(36) NOT NULL UNIQUE,
    academic_year VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    first_name VARCHAR(128) NOT NULL,
    last_name VARCHAR(128) NOT NULL,
    date_of_birth DATE NOT NULL,
    created_at TIMESTAMP NOT NULL,
    idempotency_key VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE application_guardians (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    application_id VARCHAR(36) NOT NULL,
    name VARCHAR(255) NOT NULL,
    relationship VARCHAR(64) NOT NULL,
    phone VARCHAR(64) NOT NULL,
    email VARCHAR(255) NOT NULL,
    CONSTRAINT fk_application_guardian_application
        FOREIGN KEY (application_id) REFERENCES admission_applications(application_id)
        ON DELETE CASCADE
);
