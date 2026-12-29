CREATE TABLE exam_slots (
    slot_id VARCHAR(64) PRIMARY KEY,
    exam_date DATE NOT NULL,
    start_time TIME NOT NULL,
    max_capacity INT NOT NULL,
    booked_count INT NOT NULL DEFAULT 0,
    mode VARCHAR(32) NOT NULL
);

CREATE TABLE exam_bookings (
    attempt_id VARCHAR(36) PRIMARY KEY,
    student_id VARCHAR(36) NOT NULL,
    academic_year VARCHAR(32) NOT NULL,
    slot_id VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL,
    booked_at TIMESTAMP NOT NULL,
    CONSTRAINT uq_exam_student_slot UNIQUE (student_id, slot_id),
    CONSTRAINT fk_exam_booking_slot FOREIGN KEY (slot_id) REFERENCES exam_slots(slot_id)
);

CREATE TABLE exam_evaluations (
    attempt_id VARCHAR(36) PRIMARY KEY,
    score DECIMAL(12,2) NOT NULL,
    max_score DECIMAL(12,2) NOT NULL,
    percentage DECIMAL(6,2) NOT NULL,
    grade_tier VARCHAR(8) NOT NULL,
    status VARCHAR(32) NOT NULL,
    CONSTRAINT fk_exam_evaluation_booking FOREIGN KEY (attempt_id) REFERENCES exam_bookings(attempt_id)
);
