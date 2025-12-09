package com.example.premierclone.premierclone.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.premierclone.premierclone.model.Role;
import com.example.premierclone.premierclone.model.User;
import com.example.premierclone.premierclone.payload.AuthResponse;
import com.example.premierclone.premierclone.repository.RoleRepository;
import com.example.premierclone.premierclone.repository.UserRepository;
import com.example.premierclone.premierclone.security.JwtUtil;

@Service
public class AuthService {

    private final OtpService otpService;
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final JwtUtil jwtUtil;

    public AuthService(OtpService otpService, UserRepository userRepo,
                       RoleRepository roleRepo, JwtUtil jwtUtil) {
        this.otpService = otpService;
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.jwtUtil = jwtUtil;
    }

    public void sendOtp(String email) {
        // Ensure user exists (create user with ROLE_USER)
        if (!userRepo.existsByEmail(email)) {
            User user = new User();
            user.setEmail(email);
            Optional<Role> role = roleRepo.findByName("ROLE_USER");
            role.ifPresent(r -> user.getRoles().add(r));
            userRepo.save(user);
        }
        otpService.generateAndSendOtp(email);
    }

    public AuthResponse verifyOtpAndCreateToken(String email, String otp) {
        boolean ok = otpService.verifyOtp(email, otp);
        if (!ok) return null;
        User user = userRepo.findByEmail(email).orElseThrow();
        List<String> roles = user.getRoles().stream().map(Role::getName).collect(Collectors.toList());
        String token = jwtUtil.generateToken(user.getEmail(), roles);
        return new AuthResponse(token);
    }
}
