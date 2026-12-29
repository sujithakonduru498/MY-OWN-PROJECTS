ALTER TABLE guardian_student_links DROP FOREIGN KEY guardian_student_links_ibfk_1;
ALTER TABLE staff_section_assignments DROP FOREIGN KEY staff_section_assignments_ibfk_1;
ALTER TABLE user_roles DROP FOREIGN KEY user_roles_ibfk_1;
ALTER TABLE user_roles DROP FOREIGN KEY user_roles_ibfk_2;
ALTER TABLE role_permissions DROP FOREIGN KEY role_permissions_ibfk_1;
ALTER TABLE role_permissions DROP FOREIGN KEY role_permissions_ibfk_2;

ALTER TABLE users MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE roles MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE permissions MODIFY id VARCHAR(36) NOT NULL;

ALTER TABLE user_roles MODIFY user_id VARCHAR(36) NOT NULL;
ALTER TABLE user_roles MODIFY role_id VARCHAR(36) NOT NULL;
ALTER TABLE role_permissions MODIFY role_id VARCHAR(36) NOT NULL;
ALTER TABLE role_permissions MODIFY permission_id VARCHAR(36) NOT NULL;

ALTER TABLE guardian_student_links MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE guardian_student_links MODIFY guardian_user_id VARCHAR(36) NOT NULL;
ALTER TABLE guardian_student_links MODIFY student_id VARCHAR(36) NOT NULL;

ALTER TABLE staff_section_assignments MODIFY id VARCHAR(36) NOT NULL;
ALTER TABLE staff_section_assignments MODIFY staff_user_id VARCHAR(36) NOT NULL;

ALTER TABLE user_roles
    ADD CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id),
    ADD CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id);

ALTER TABLE role_permissions
    ADD CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES roles(id),
    ADD CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES permissions(id);

ALTER TABLE guardian_student_links
    ADD CONSTRAINT fk_guardian_student_user
        FOREIGN KEY (guardian_user_id) REFERENCES users(id);

ALTER TABLE staff_section_assignments
    ADD CONSTRAINT fk_staff_section_user
        FOREIGN KEY (staff_user_id) REFERENCES users(id);
