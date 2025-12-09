package com.example.premierclone.premierclone.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.premierclone.premierclone.payload.AuthResponse;
//import com.example.premierclone.payload.*;
import com.example.premierclone.premierclone.payload.SendOtpRequest;
import com.example.premierclone.premierclone.payload.VerifyOtpRequest;
import com.example.premierclone.premierclone.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody SendOtpRequest req) {
        if (req.getEmail() == null || req.getEmail().isEmpty()) return ResponseEntity.badRequest().body("Email required");
        authService.sendOtp(req.getEmail());
        return ResponseEntity.ok().body("OTP sent to email if account exists/created.");
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest req) {
        if (req.getEmail() == null || req.getOtp() == null) return ResponseEntity.badRequest().body("Email and OTP required");
        AuthResponse resp = authService.verifyOtpAndCreateToken(req.getEmail(), req.getOtp());
        if (resp == null) return ResponseEntity.status(401).body("Invalid OTP");
        return ResponseEntity.ok(resp);
    }
}
