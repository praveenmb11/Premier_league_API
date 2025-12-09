package com.example.premierclone.premierclone.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.premierclone.premierclone.model.Player;
import com.example.premierclone.premierclone.model.PlayerStats;

public interface PlayerStatsRepository extends JpaRepository<PlayerStats, Long> {
    Optional<PlayerStats> findByPlayerAndSeason(Player player, String season);
}
