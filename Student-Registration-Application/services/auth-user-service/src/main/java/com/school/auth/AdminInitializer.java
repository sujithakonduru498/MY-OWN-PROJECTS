package com.school.auth;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminInitializer implements ApplicationRunner {
    private final JdbcTemplate jdbcTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final String email;
    private final String password;

    public AdminInitializer(
            JdbcTemplate jdbcTemplate,
            @Value("${app.identity.initial-admin-email}") String email,
            @Value("${app.identity.initial-admin-password}") String password) {
        this.jdbcTemplate = jdbcTemplate;
        this.email = email;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, email);
        if (count == null || count == 0) {
            String id = UUID.randomUUID().toString();
            jdbcTemplate.update(
                    "INSERT INTO users (id, email, password_hash, display_name, status, school_id) VALUES (?, ?, ?, ?, ?, ?)",
                    id, email, passwordEncoder.encode(password), "Initial Administrator", "ACTIVE", "DEFAULT-SCHOOL");
            jdbcTemplate.update(
                    "INSERT INTO user_roles (user_id, role_id) "
                            + "SELECT ?, id FROM roles WHERE code = 'ADMIN'",
                    id);
        }
    }
}
