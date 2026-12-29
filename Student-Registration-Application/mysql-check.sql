USE school_identity;

SELECT DATABASE();
SHOW TABLES;

SELECT installed_rank, version, description, success
FROM flyway_schema_history
ORDER BY installed_rank;

SELECT code
FROM roles
ORDER BY code;

SELECT email, status, school_id
FROM users;

SELECT SCHEMA_NAME
FROM information_schema.SCHEMATA
WHERE SCHEMA_NAME LIKE 'school\_%'
ORDER BY SCHEMA_NAME;

SELECT TABLE_SCHEMA, TABLE_NAME
FROM information_schema.TABLES
WHERE TABLE_SCHEMA IN (
    'school_identity',
    'school_admissions',
    'school_assessment',
    'school_placement',
    'school_transport',
    'school_academic',
    'school_progress'
)
ORDER BY TABLE_SCHEMA, TABLE_NAME;

CREATE DATABASE IF NOT EXISTS school_admissions CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_assessment CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_placement CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_transport CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_academic CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS school_progress CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON school_admissions.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_assessment.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_placement.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_transport.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_academic.* TO 'school'@'localhost';
GRANT ALL PRIVILEGES ON school_progress.* TO 'school'@'localhost';
FLUSH PRIVILEGES;