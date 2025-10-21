package com.greendrop.service;

import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import com.greendrop.repository.UserRepository;
import com.greendrop.repository.UserRepository.UserRecord;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserRecord register(String email, String password) throws DuplicateKeyException {
        String hash = BCrypt.hashpw(password, BCrypt.gensalt(10));
        long userId = userRepository.createUser(email, hash);
        return userRepository.findById(userId).orElseThrow();
    }

    public Optional<UserRecord> login(String email, String password) {
        Optional<UserRecord> found = userRepository.findByEmail(email);
        if (found.isEmpty()) return Optional.empty();
        UserRecord u = found.get();
        if (!BCrypt.checkpw(password, u.passwordHash)) return Optional.empty();
        return Optional.of(u);
    }
}
