package com.greendrop;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class GreenDropApplication {

    public static void main(String[] args) {
        SpringApplication.run(GreenDropApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(JdbcTemplate jdbcTemplate) {
        return args -> {
            jdbcTemplate.update(
                "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "email TEXT NOT NULL UNIQUE, " +
                "password_hash TEXT NOT NULL, " +
                "points INTEGER NOT NULL DEFAULT 0, " +
                "created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
            jdbcTemplate.update("CREATE INDEX IF NOT EXISTS idx_users_email ON users(email)");
        };
    }
}
