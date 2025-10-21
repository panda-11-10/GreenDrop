package com.greendrop.leaderboard;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    private final JdbcTemplate jdbcTemplate;

    public LeaderboardController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> topUsers() {
        return jdbcTemplate.query("SELECT id, display_name, email, points FROM users ORDER BY points DESC LIMIT 10",
                (rs, i) -> Map.of(
                        "id", rs.getLong("id"),
                        "displayName", rs.getString("display_name"),
                        "email", rs.getString("email"),
                        "points", rs.getInt("points")
                ));
    }
}
