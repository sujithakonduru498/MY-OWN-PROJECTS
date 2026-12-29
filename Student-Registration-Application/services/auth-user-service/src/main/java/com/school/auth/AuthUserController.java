package com.school.auth;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/v1")
public class AuthUserController {
    private final UserDao userDao;
    private final GuardianStudentLinkDao guardianStudentLinkDao;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthUserController(UserDao userDao, GuardianStudentLinkDao guardianStudentLinkDao,
                              JwtService jwtService) {
        this.userDao = userDao;
        this.guardianStudentLinkDao = guardianStudentLinkDao;
        this.jwtService = jwtService;
    }

    public record LoginRequest(String email, String password) {}
    public record LoginResponse(String accessToken, long expiresInSeconds, String userId,
                                String email, List<String> roles) {}
    public record GuardianLinkRequest(String guardianUserId, String studentId,
                                      String relationship, String status) {}

    @PostMapping("/auth/login")
    @Transactional(readOnly = true)
    public LoginResponse login(@RequestBody LoginRequest request) {
        User user = userDao.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!"ACTIVE".equals(user.getStatus())
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        List<String> roles = user.getRoles().stream().map(Role::getCode).toList();
        return new LoginResponse(
                jwtService.createToken(user.getId(), user.getEmail(), user.getSchoolId(), roles),
                30 * 60, user.getId(), user.getEmail(), roles);
    }

    @PostMapping("/relationships/guardians")
    @Transactional
    public ResponseEntity<Void> addGuardianLink(
            @RequestHeader("X-User-Roles") String roles,
            @RequestBody GuardianLinkRequest request) {
        requireAdmin(roles);
        Instant now = Instant.now();
        GuardianStudentLink link = new GuardianStudentLink(
                UUID.randomUUID().toString(), request.guardianUserId(), request.studentId(),
                request.relationship(), request.status(),
                "ACTIVE".equals(request.status()) ? now : null, now);
        guardianStudentLinkDao.save(link);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/relationships/guardians")
    @Transactional(readOnly = true)
    public List<GuardianView> guardianLinks(
            @RequestHeader("X-User-Roles") String roles) {
        requireAdmin(roles);
        return guardianStudentLinkDao.findAll().stream()
                .map(link -> new GuardianView(link.getId(), link.getGuardianUserId(),
                        link.getStudentId(), link.getRelationship(), link.getStatus()))
                .toList();
    }

    @PutMapping("/relationships/guardians/{id}")
    @Transactional
    public GuardianView updateGuardianLink(
            @RequestHeader("X-User-Roles") String roles,
            @PathVariable String id,
            @RequestBody GuardianLinkRequest request) {
        requireAdmin(roles);
        GuardianStudentLink link = guardianStudentLinkDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Relationship not found"));
        link.setRelationship(request.relationship());
        link.setStatus(request.status());
        link = guardianStudentLinkDao.save(link);
        return new GuardianView(link.getId(), link.getGuardianUserId(), link.getStudentId(),
                link.getRelationship(), link.getStatus());
    }

    @DeleteMapping("/relationships/guardians/{id}")
    @Transactional
    public ResponseEntity<Void> deleteGuardianLink(
            @RequestHeader("X-User-Roles") String roles,
            @PathVariable String id) {
        requireAdmin(roles);
        guardianStudentLinkDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Relationship not found"));
        guardianStudentLinkDao.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void requireAdmin(String roles) {
        if (roles == null || !List.of(roles.split(",")).contains("ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator role required");
        }
    }

    public record GuardianView(String id, String guardianUserId, String studentId,
                               String relationship, String status) {}
}
