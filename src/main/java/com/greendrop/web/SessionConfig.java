package com.greendrop.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;

import com.greendrop.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

@Configuration
public class SessionConfig {

    public static final String SESSION_COOKIE = "GD_SESSION";

    @Bean
    public OncePerRequestFilter sessionFilter(UserRepository userRepository) {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                    throws ServletException, IOException {
                Long userId = null;
                Cookie[] cookies = request.getCookies();
                if (cookies != null) {
                    Optional<Cookie> cookie = Arrays.stream(cookies)
                        .filter(c -> SESSION_COOKIE.equals(c.getName()))
                        .findFirst();
                    if (cookie.isPresent()) {
                        try {
                            userId = Long.parseLong(cookie.get().getValue());
                        } catch (NumberFormatException ignored) {}
                    }
                }
                if (userId != null) {
                    request.setAttribute("currentUserId", userId);
                }
                filterChain.doFilter(request, response);
            }
        };
    }
}
