package com.greendrop.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    public static class UserRecord {
        public long id;
        public String email;
        public String passwordHash;
        public int points;
    }

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<UserRecord> USER_MAPPER = new RowMapper<UserRecord>() {
        @Override
        public UserRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
            UserRecord u = new UserRecord();
            u.id = rs.getLong("id");
            u.email = rs.getString("email");
            u.passwordHash = rs.getString("password_hash");
            u.points = rs.getInt("points");
            return u;
        }
    };

    public long createUser(String email, String passwordHash) throws DuplicateKeyException {
        jdbcTemplate.update("INSERT INTO users (email, password_hash) VALUES (?, ?)", email, passwordHash);
        Long id = jdbcTemplate.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, email);
        return id == null ? -1L : id;
    }

    public Optional<UserRecord> findByEmail(String email) {
        List<UserRecord> list = jdbcTemplate.query("SELECT id, email, password_hash, points FROM users WHERE email = ?", USER_MAPPER, email);
        if (list.isEmpty()) return Optional.empty();
        return Optional.of(list.get(0));
    }

    public Optional<UserRecord> findById(long id) {
        List<UserRecord> list = jdbcTemplate.query("SELECT id, email, password_hash, points FROM users WHERE id = ?", USER_MAPPER, id);
        if (list.isEmpty()) return Optional.empty();
        return Optional.of(list.get(0));
    }

    public int getPoints(long userId) {
        Integer pts = jdbcTemplate.queryForObject("SELECT points FROM users WHERE id = ?", Integer.class, userId);
        return pts == null ? 0 : pts;
    }

    public int addPoints(long userId, int delta) {
        jdbcTemplate.update("UPDATE users SET points = points + ? WHERE id = ?", delta, userId);
        return getPoints(userId);
    }

    public boolean redeemPoints(long userId, int amount) {
        // Atomic check and update
        int updated = jdbcTemplate.update("UPDATE users SET points = points - ? WHERE id = ? AND points >= ?", amount, userId, amount);
        return updated > 0;
    }

    public List<UserRecord> topUsersByPoints(int limit) {
        return jdbcTemplate.query("SELECT id, email, password_hash, points FROM users ORDER BY points DESC, id ASC LIMIT ?", USER_MAPPER, limit);
    }
}
