package com.example.premierclone.premierclone.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.premierclone.premierclone.payload.MatchResultRequest;
import com.example.premierclone.premierclone.service.MatchService;

@RestController
@RequestMapping("/admin/matches")
public class AdminMatchController {

    private final MatchService matchService;

    public AdminMatchController(MatchService matchService) { this.matchService = matchService; }

    @PostMapping("/{matchId}/result-detailed")
    public ResponseEntity<?> submitMatchResult(@PathVariable Long matchId, @RequestBody MatchResultRequest req) {
        try {
            // performedBy can be derived from JWT subject — omitted for brevity
            matchService.processDetailedResult(matchId, req, null);
            return ResponseEntity.ok("Match updated and stats recalculated successfully.");
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body("Failed: " + ex.getMessage());
        }
    }
}
