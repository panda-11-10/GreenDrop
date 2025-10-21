package com.greendrop.db;

import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SchemaInitializer {

    private final JdbcTemplate jdbcTemplate;

    public SchemaInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initialize() {
        jdbcTemplate.update("CREATE TABLE IF NOT EXISTS users (\n" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                "  email TEXT UNIQUE NOT NULL,\n" +
                "  password_hash TEXT NOT NULL,\n" +
                "  display_name TEXT,\n" +
                "  points INTEGER NOT NULL DEFAULT 0\n" +
                ")");

        jdbcTemplate.update("CREATE TABLE IF NOT EXISTS transactions (\n" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                "  user_id INTEGER NOT NULL,\n" +
                "  type TEXT NOT NULL,\n" +
                "  points INTEGER NOT NULL,\n" +
                "  details TEXT,\n" +
                "  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,\n" +
                "  FOREIGN KEY(user_id) REFERENCES users(id)\n" +
                ")");
    }
}
