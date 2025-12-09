package com.example.premierclone.premierclone.model;

import jakarta.persistence.*;

@Entity
@Table(name = "player_stats", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"player_id", "season"})
})
public class PlayerStats {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name="player_id")
    private Player player;

    private String season; // e.g., 2025-2026

    private Integer matchesPlayed = 0;
    private Integer goals = 0;
    private Integer assists = 0;
    private Integer yellowCards = 0;
    private Integer redCards = 0;
    private Integer minutesPlayed = 0;
    private Integer saves = 0;

    public PlayerStats() {}

    // getters and setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }

    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }

    public Integer getMatchesPlayed() { return matchesPlayed; }
    public void setMatchesPlayed(Integer matchesPlayed) { this.matchesPlayed = matchesPlayed; }

    public Integer getGoals() { return goals; }
    public void setGoals(Integer goals) { this.goals = goals; }

    public Integer getAssists() { return assists; }
    public void setAssists(Integer assists) { this.assists = assists; }

    public Integer getYellowCards() { return yellowCards; }
    public void setYellowCards(Integer yellowCards) { this.yellowCards = yellowCards; }

    public Integer getRedCards() { return redCards; }
    public void setRedCards(Integer redCards) { this.redCards = redCards; }

    public Integer getMinutesPlayed() { return minutesPlayed; }
    public void setMinutesPlayed(Integer minutesPlayed) { this.minutesPlayed = minutesPlayed; }

    public Integer getSaves() { return saves; }
    public void setSaves(Integer saves) { this.saves = saves; }
}
