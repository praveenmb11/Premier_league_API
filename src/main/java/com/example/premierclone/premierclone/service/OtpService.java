package com.example.premierclone.premierclone.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.premierclone.premierclone.model.OtpCode;
import com.example.premierclone.premierclone.repository.OtpRepository;

@Service
public class OtpService {

    private final OtpRepository otpRepo;
    private final EmailService emailService;
    private final int expiryMinutes;
    private final int otpLength;

    public OtpService(OtpRepository otpRepo, EmailService emailService,
                      @Value("${otp.expiration-minutes}") int expiryMinutes,
                      @Value("${otp.max-size}") int otpLength) {
        this.otpRepo = otpRepo;
        this.emailService = emailService;
        this.expiryMinutes = expiryMinutes;
        this.otpLength = otpLength;
    }

    public String generateAndSendOtp(String email) {
        String otp = generateNumericOtp(otpLength);
        OtpCode code = new OtpCode();
        code.setEmail(email);
        code.setCode(otp);
        code.setExpiresAt(LocalDateTime.now().plusMinutes(expiryMinutes));
        code.setUsed(false);
        otpRepo.save(code);

        emailService.sendOtpEmail(email, otp);
        return otp;
    }

    private String generateNumericOtp(int length) {
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(rnd.nextInt(10));
        }
        return sb.toString();
    }

    public boolean verifyOtp(String email, String otp) {
        Optional<OtpCode> opt = otpRepo.findTopByEmailAndUsedFalseOrderByCreatedAtDesc(email);
        if (opt.isEmpty()) return false;
        OtpCode code = opt.get();
        if (code.isUsed()) return false;
        if (code.getExpiresAt().isBefore(LocalDateTime.now())) return false;
        if (!code.getCode().equals(otp)) return false;
        code.setUsed(true);
        otpRepo.save(code);
        return true;
    }
}
