package com.greendrop.web;

import com.greendrop.repository.UserRepository;
import com.greendrop.repository.UserRepository.UserRecord;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    private final UserRepository userRepository;

    public LeaderboardController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public static record Leader(long userId, String email, int points){}

    @GetMapping
    public List<Leader> top() {
        return userRepository.topUsersByPoints(10).stream()
            .map(u -> new Leader(u.id, u.email, u.points))
            .toList();
    }
}
