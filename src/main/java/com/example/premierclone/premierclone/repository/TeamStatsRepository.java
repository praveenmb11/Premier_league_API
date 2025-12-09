package com.example.premierclone.premierclone.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.premierclone.premierclone.model.Team;
import com.example.premierclone.premierclone.model.TeamStats;

public interface TeamStatsRepository extends JpaRepository<TeamStats, Long> {
    Optional<TeamStats> findByTeamAndSeason(Team team, String season);
}
