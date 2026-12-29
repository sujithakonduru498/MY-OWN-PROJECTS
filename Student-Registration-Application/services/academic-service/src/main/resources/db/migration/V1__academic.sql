CREATE TABLE class_sessions (
    session_id VARCHAR(36) PRIMARY KEY,
    section_id VARCHAR(64) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    teacher_id VARCHAR(64) NOT NULL,
    session_date DATE NOT NULL,
    start_time TIME NOT NULL,
    delivery_mode VARCHAR(32) NOT NULL,
    meeting_url VARCHAR(1000),
    classroom VARCHAR(255),
    teacher_attendance VARCHAR(32) NOT NULL
);

CREATE TABLE homework (
    homework_id VARCHAR(36) PRIMARY KEY,
    section_id VARCHAR(64) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    title VARCHAR(500) NOT NULL,
    due_date DATE NOT NULL
);

CREATE TABLE homework_attachments (
    homework_id VARCHAR(36) NOT NULL,
    attachment_link VARCHAR(2000) NOT NULL,
    CONSTRAINT fk_homework_attachment FOREIGN KEY (homework_id) REFERENCES homework(homework_id)
        ON DELETE CASCADE
);
