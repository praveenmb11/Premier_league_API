package com.example.premierclone.premierclone.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.premierclone.premierclone.model.Player;
import com.example.premierclone.premierclone.model.Team;
import com.example.premierclone.premierclone.repository.PlayerRepository;
import com.example.premierclone.premierclone.repository.TeamRepository;

@Service
public class ImageService {

    private final TeamRepository teamRepo;
    private final PlayerRepository playerRepo;
    private final long maxBytes;
    private final Set<String> allowedTypes = Set.of("image/png", "image/jpeg", "image/jpg", "image/webp");

    public ImageService(TeamRepository teamRepo, PlayerRepository playerRepo,
                        @Value("${app.image.max-bytes}") long maxBytes) {
        this.teamRepo = teamRepo;
        this.playerRepo = playerRepo;
        this.maxBytes = maxBytes;
    }

    public void uploadTeamImage(Long teamId, MultipartFile file) throws IOException {
        Team t = teamRepo.findById(teamId).orElseThrow(() -> new IllegalArgumentException("Team not found"));
        validateFile(file);
        t.setImageFilename(file.getOriginalFilename());
        t.setImageContentType(file.getContentType());
        t.setImageData(file.getBytes());
        t.setImageSize((int) file.getSize());
        t.setImageUpdatedAt(LocalDateTime.now());
        teamRepo.save(t);
    }

    public void deleteTeamImage(Long teamId) {
        Team t = teamRepo.findById(teamId).orElseThrow(() -> new IllegalArgumentException("Team not found"));
        t.setImageData(null);
        t.setImageFilename(null);
        t.setImageContentType(null);
        t.setImageSize(null);
        t.setImageUpdatedAt(null);
        teamRepo.save(t);
    }

    public Team getTeamImage(Long teamId) {
        return teamRepo.findById(teamId).orElseThrow(() -> new IllegalArgumentException("Team not found"));
    }

    public void uploadPlayerImage(Long playerId, MultipartFile file) throws IOException {
        Player p = playerRepo.findById(playerId).orElseThrow(() -> new IllegalArgumentException("Player not found"));
        validateFile(file);
        p.setImageFilename(file.getOriginalFilename());
        p.setImageContentType(file.getContentType());
        p.setImageData(file.getBytes());
        p.setImageSize((int) file.getSize());
        playerRepo.save(p);
    }

    public void deletePlayerImage(Long playerId) {
        Player p = playerRepo.findById(playerId).orElseThrow(() -> new IllegalArgumentException("Player not found"));
        p.setImageData(null);
        p.setImageFilename(null);
        p.setImageContentType(null);
        p.setImageSize(null);
        playerRepo.save(p);
    }

    public Player getPlayerImage(Long playerId) {
        return playerRepo.findById(playerId).orElseThrow(() -> new IllegalArgumentException("Player not found"));
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Empty file");
        if (file.getSize() > maxBytes) throw new IllegalArgumentException("File too large");
        if (!allowedTypes.contains(file.getContentType())) throw new IllegalArgumentException("Unsupported file type");
    }
}
