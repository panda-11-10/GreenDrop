package com.greendrop.auth;

import com.greendrop.security.SessionManager;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {

    private final JdbcTemplate jdbcTemplate;
    private final SessionManager sessionManager;

    public AuthController(JdbcTemplate jdbcTemplate, SessionManager sessionManager) {
        this.jdbcTemplate = jdbcTemplate;
        this.sessionManager = sessionManager;
    }

    static class UserRowMapper implements RowMapper<Map<String, Object>> {
        @Override
        public Map<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {
            Map<String, Object> m = new HashMap<>();
            m.put("id", rs.getLong("id"));
            m.put("email", rs.getString("email"));
            m.put("password_hash", rs.getString("password_hash"));
            m.put("display_name", rs.getString("display_name"));
            m.put("points", rs.getInt("points"));
            return m;
        }
    }

    public record RegisterRequest(@NotBlank @Email String email, @NotBlank String password, String displayName) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        String passwordHash = BCrypt.hashpw(req.password(), BCrypt.gensalt());
        try {
            jdbcTemplate.update("INSERT INTO users(email, password_hash, display_name) VALUES (?, ?, ?)",
                    req.email().toLowerCase(), passwordHash, req.displayName());
        } catch (Exception e) {
            // Likely UNIQUE constraint failure on email for SQLite
            String message = e.getMessage() != null && e.getMessage().toLowerCase().contains("unique")
                    ? "Email already registered" : "Failed to register";
            return ResponseEntity.badRequest().body(Map.of("error", message));
        }
        Map<String, Object> user = jdbcTemplate.queryForObject(
                "SELECT * FROM users WHERE email=?",
                new UserRowMapper(), req.email().toLowerCase());
        String token = sessionManager.createToken((Long) user.get("id"));
        return ResponseEntity.ok(Map.of(
                "token", token,
                "user", Map.of(
                        "id", user.get("id"),
                        "email", user.get("email"),
                        "displayName", user.get("display_name"),
                        "points", user.get("points")
                )
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        Map<String, Object> user;
        try {
            user = jdbcTemplate.queryForObject(
                    "SELECT * FROM users WHERE email=?",
                    new UserRowMapper(), req.email().toLowerCase());
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }
        if (user == null || !BCrypt.checkpw(req.password(), (String) user.get("password_hash"))) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }
        String token = sessionManager.createToken((Long) user.get("id"));
        return ResponseEntity.ok(Map.of(
                "token", token,
                "user", Map.of(
                        "id", user.get("id"),
                        "email", user.get("email"),
                        "displayName", user.get("display_name"),
                        "points", user.get("points")
                )
        ));
    }
}
