package com.example.premierclone.premierclone.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.premierclone.premierclone.model.Player;

public interface PlayerRepository extends JpaRepository<Player, Long> {
}
