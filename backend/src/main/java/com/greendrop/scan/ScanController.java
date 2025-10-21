package com.greendrop.scan;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestPart;

import java.util.Map;

@RestController
@RequestMapping("/api/scan")
public class ScanController {

    private final JdbcTemplate jdbcTemplate;

    public ScanController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostMapping(path = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(HttpServletRequest request,
                                    @RequestPart("image") MultipartFile image) throws Exception {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        String filename = image.getOriginalFilename() != null ? image.getOriginalFilename().toLowerCase() : "";
        long size = image.getSize();

        String material = filename.contains("metal") || filename.endsWith(".png") ? "metal" : "plastic";
        String sizeClass = size < 200_000 || filename.contains("small") ? "small" : (size < 1_000_000 || filename.contains("medium")) ? "medium" : "large";

        int points = switch (material + ":" + sizeClass) {
            case "plastic:small" -> 5;
            case "plastic:medium" -> 10;
            case "plastic:large" -> 15;
            case "metal:small" -> 8;
            case "metal:medium" -> 16;
            case "metal:large" -> 25;
            default -> 5;
        };

        jdbcTemplate.update("UPDATE users SET points = points + ? WHERE id = ?", points, userId);
        jdbcTemplate.update("INSERT INTO transactions(user_id, type, points, details) VALUES (?, ?, ?, ?)",
                userId, "EARN", points, material + "/" + sizeClass);

        Integer newBalance = jdbcTemplate.queryForObject("SELECT points FROM users WHERE id=?", Integer.class, userId);

        return ResponseEntity.ok(Map.of(
                "material", material,
                "size", sizeClass,
                "pointsAwarded", points,
                "newBalance", newBalance
        ));
    }
}
