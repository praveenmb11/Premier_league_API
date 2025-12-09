package com.example.premierclone.premierclone.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.premierclone.premierclone.model.Match;

public interface MatchRepository extends JpaRepository<Match, Long> {
}
