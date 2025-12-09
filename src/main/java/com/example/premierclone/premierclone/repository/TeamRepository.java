package com.example.premierclone.premierclone.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.premierclone.premierclone.model.Team;

public interface TeamRepository extends JpaRepository<Team, Long> {
}
