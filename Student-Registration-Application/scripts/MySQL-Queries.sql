CREATE DATABASE school_identity
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

  SHOW DATABASES LIKE 'school_identity';

  CREATE USER IF NOT EXISTS 'school'@'localhost' IDENTIFIED BY 'school';

GRANT ALL PRIVILEGES ON school_identity.* TO 'school'@'localhost';
FLUSH PRIVILEGES;

SHOW GRANTS FOR 'school'@'localhost';

SELECT user, host
FROM mysql.user
WHERE user = 'school';

USE school_identity;

SELECT installed_rank, version, description, success
FROM flyway_schema_history
ORDER BY installed_rank;


USE school_identity;

SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'school_identity'
  AND COLUMN_NAME IN (
      'id',
      'user_id',
      'role_id',
      'permission_id',
      'guardian_user_id',
      'staff_user_id',
      'student_id'
  )
ORDER BY TABLE_NAME, COLUMN_NAME;


SELECT code
FROM roles
ORDER BY code;

SELECT id, email, display_name, status, school_id
FROM users;

USE school_identity;

SELECT email, status, school_id
FROM users;

SELECT code
FROM roles
ORDER BY code;

SELECT installed_rank, version, description, success
FROM flyway_schema_history
ORDER BY installed_rank;
