package com.greendrop.web;

import com.greendrop.repository.UserRepository;
import com.greendrop.repository.UserRepository.UserRecord;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final UserRepository userRepository;

    public WalletController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public static record BalanceResponse(int points) {}

    @GetMapping("/balance")
    public ResponseEntity<?> balance(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
        int pts = userRepository.getPoints(userId);
        return ResponseEntity.ok(new BalanceResponse(pts));
    }

    public static record RedeemRequest(int amount) {}
    public static record RedeemResponse(boolean success, int newBalance) {}

    @PostMapping("/redeem")
    public ResponseEntity<?> redeem(@RequestBody RedeemRequest req, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
        if (req.amount() <= 0) return ResponseEntity.badRequest().body("Invalid amount");
        boolean ok = userRepository.redeemPoints(userId, req.amount());
        int newBal = userRepository.getPoints(userId);
        if (!ok) return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Insufficient points");
        return ResponseEntity.ok(new RedeemResponse(true, newBal));
    }
}
