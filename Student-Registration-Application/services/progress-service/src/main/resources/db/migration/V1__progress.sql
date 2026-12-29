CREATE TABLE subject_marks (
    mark_id VARCHAR(36) PRIMARY KEY,
    student_id VARCHAR(36) NOT NULL,
    exam_name VARCHAR(255) NOT NULL,
    academic_year VARCHAR(32) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    exam_date DATE NOT NULL,
    marks_obtained DECIMAL(12,2) NOT NULL,
    max_marks DECIMAL(12,2) NOT NULL,
    percentage DECIMAL(6,2) NOT NULL
);

CREATE INDEX idx_subject_marks_student_date ON subject_marks(student_id, exam_date);

CREATE TABLE faculty_notes (
    note_id VARCHAR(36) PRIMARY KEY,
    student_id VARCHAR(36) NOT NULL,
    exam_id VARCHAR(36) NOT NULL,
    subject_id VARCHAR(64) NOT NULL,
    observation VARCHAR(2000) NOT NULL,
    action_plan VARCHAR(2000) NOT NULL
);

CREATE INDEX idx_faculty_notes_student ON faculty_notes(student_id);
