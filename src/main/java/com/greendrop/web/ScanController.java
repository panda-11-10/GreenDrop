package com.greendrop.web;

import com.greendrop.repository.UserRepository;
import com.greendrop.service.ScanService;
import com.greendrop.service.ScanService.ScanResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/scan")
public class ScanController {

    private final ScanService scanService;
    private final UserRepository userRepository;

    public ScanController(ScanService scanService, UserRepository userRepository) {
        this.scanService = scanService;
        this.userRepository = userRepository;
    }

    public static record ScanResponse(String size, String material, int points, int newBalance) {}

    @PostMapping
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
        }
        try {
            ScanResult result = scanService.analyzeAndScore(file);
            int balance = userRepository.addPoints(userId, result.points);
            return ResponseEntity.ok(new ScanResponse(result.size.name(), result.material.name(), result.points, balance));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to analyze file");
        }
    }
}
