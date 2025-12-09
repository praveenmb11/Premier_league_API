package com.example.premierclone.premierclone.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.premierclone.premierclone.model.MatchEvent;

public interface MatchEventRepository extends JpaRepository<MatchEvent, Long> {
}
