package com.greendrop.wallet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@Validated
public class WalletController {

    private final JdbcTemplate jdbcTemplate;

    public WalletController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        Integer balance = jdbcTemplate.queryForObject("SELECT points FROM users WHERE id=?", Integer.class, userId);
        return ResponseEntity.ok(Map.of("balance", balance));
    }

    public record RedeemRequest(@NotNull @Min(1) Integer points) {}

    @PostMapping("/redeem")
    public ResponseEntity<?> redeem(HttpServletRequest request, @RequestBody RedeemRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        Integer balance = jdbcTemplate.queryForObject("SELECT points FROM users WHERE id=?", Integer.class, userId);
        if (balance == null || balance < req.points()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Insufficient points"));
        }
        jdbcTemplate.update("UPDATE users SET points = points - ? WHERE id = ?", req.points(), userId);
        jdbcTemplate.update("INSERT INTO transactions(user_id, type, points, details) VALUES (?, ?, ?, ?)",
                userId, "REDEEM", -req.points(), "redeemed");
        Integer newBalance = jdbcTemplate.queryForObject("SELECT points FROM users WHERE id=?", Integer.class, userId);
        return ResponseEntity.ok(Map.of("redeemed", req.points(), "newBalance", newBalance));
    }
}
