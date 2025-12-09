package com.example.premierclone.premierclone.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.premierclone.premierclone.model.Player;
import com.example.premierclone.premierclone.model.Team;
import com.example.premierclone.premierclone.payload.ImageResponse;
import com.example.premierclone.premierclone.service.ImageService;

@RestController
public class ImageController {

    private final ImageService imageService;

    public ImageController(ImageService imageService) { this.imageService = imageService; }

    @PostMapping("/admin/teams/{teamId}/image")
    public ResponseEntity<?> uploadTeamImage(@PathVariable Long teamId, @RequestParam("file") MultipartFile file) {
        try {
            imageService.uploadTeamImage(teamId, file);
            return ResponseEntity.ok(new ImageResponse("Team image uploaded"));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(new ImageResponse("Upload failed: " + ex.getMessage()));
        }
    }

    @DeleteMapping("/admin/teams/{teamId}/image")
    public ResponseEntity<?> deleteTeamImage(@PathVariable Long teamId) {
        try {
            imageService.deleteTeamImage(teamId);
            return ResponseEntity.ok(new ImageResponse("Team image deleted"));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(new ImageResponse("Delete failed: " + ex.getMessage()));
        }
    }

    @GetMapping("/teams/{teamId}/image")
    public ResponseEntity<?> getTeamImage(@PathVariable Long teamId) {
        try {
            Team t = imageService.getTeamImage(teamId);
            if (t.getImageData() == null) return ResponseEntity.notFound().build();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, t.getImageContentType())
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(t.getImageSize() == null ? t.getImageData().length : t.getImageSize()))
                    .cacheControl(org.springframework.http.CacheControl.noCache())
                    .body(t.getImageData());
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body("Error: " + ex.getMessage());
        }
    }

    @PostMapping("/admin/players/{playerId}/image")
    public ResponseEntity<?> uploadPlayerImage(@PathVariable Long playerId, @RequestParam("file") MultipartFile file) {
        try {
            imageService.uploadPlayerImage(playerId, file);
            return ResponseEntity.ok(new ImageResponse("Player image uploaded"));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(new ImageResponse("Upload failed: " + ex.getMessage()));
        }
    }

    @DeleteMapping("/admin/players/{playerId}/image")
    public ResponseEntity<?> deletePlayerImage(@PathVariable Long playerId) {
        try {
            imageService.deletePlayerImage(playerId);
            return ResponseEntity.ok(new ImageResponse("Player image deleted"));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(new ImageResponse("Delete failed: " + ex.getMessage()));
        }
    }

    @GetMapping("/players/{playerId}/image")
    public ResponseEntity<?> getPlayerImage(@PathVariable Long playerId) {
        try {
            Player p = imageService.getPlayerImage(playerId);
            if (p.getImageData() == null) return ResponseEntity.notFound().build();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, p.getImageContentType())
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(p.getImageSize() == null ? p.getImageData().length : p.getImageSize()))
                    .cacheControl(org.springframework.http.CacheControl.noCache())
                    .body(p.getImageData());
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body("Error: " + ex.getMessage());
        }
    }
}
