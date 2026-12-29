CREATE TABLE users (
    id CHAR(36) PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL,
    school_id VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE roles (
    id CHAR(36) PRIMARY KEY,
    code VARCHAR(64) NOT NULL UNIQUE
);

CREATE TABLE permissions (
    id CHAR(36) PRIMARY KEY,
    code VARCHAR(128) NOT NULL UNIQUE
);

CREATE TABLE user_roles (
    user_id CHAR(36) NOT NULL,
    role_id CHAR(36) NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE role_permissions (
    role_id CHAR(36) NOT NULL,
    permission_id CHAR(36) NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id),
    FOREIGN KEY (permission_id) REFERENCES permissions(id)
);

CREATE TABLE guardian_student_links (
    id CHAR(36) PRIMARY KEY,
    guardian_user_id CHAR(36) NOT NULL,
    student_id CHAR(36) NOT NULL,
    relationship VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL,
    verified_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (guardian_user_id) REFERENCES users(id),
    UNIQUE KEY uq_guardian_student (guardian_user_id, student_id)
);

CREATE TABLE staff_section_assignments (
    id CHAR(36) PRIMARY KEY,
    staff_user_id CHAR(36) NOT NULL,
    section_id VARCHAR(64) NOT NULL,
    academic_year VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (staff_user_id) REFERENCES users(id),
    UNIQUE KEY uq_staff_section_year (staff_user_id, section_id, academic_year)
);

INSERT INTO roles (id, code) VALUES
    ('00000000-0000-0000-0000-000000000001', 'ADMIN'),
    ('00000000-0000-0000-0000-000000000002', 'STUDENT'),
    ('00000000-0000-0000-0000-000000000003', 'PARENT'),
    ('00000000-0000-0000-0000-000000000004', 'TEACHER'),
    ('00000000-0000-0000-0000-000000000005', 'ACCOUNTS');

INSERT INTO permissions (id, code) VALUES
    ('10000000-0000-0000-0000-000000000001', 'identity.relationship.manage'),
    ('10000000-0000-0000-0000-000000000002', 'student.view'),
    ('10000000-0000-0000-0000-000000000003', 'marks.manage'),
    ('10000000-0000-0000-0000-000000000004', 'fee.manage');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p WHERE r.code = 'ADMIN';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN ('student.view')
WHERE r.code IN ('STUDENT', 'PARENT', 'TEACHER');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code = 'marks.manage'
WHERE r.code = 'TEACHER';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code = 'fee.manage'
WHERE r.code = 'ACCOUNTS';
