package com.example.aviation.service;

import com.example.aviation.dto.AuthRequest;
import com.example.aviation.dto.AuthResponse;
import com.example.aviation.entity.AppUser;
import com.example.aviation.exception.BadRequestException;
import com.example.aviation.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse login(AuthRequest request) {
        AppUser user = appUserRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadRequestException("Invalid username or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadRequestException("Invalid username or password");
        }

        return new AuthResponse("Login successful", user.getUsername(), user.getRole().name());
    }
}