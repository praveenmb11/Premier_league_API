package com.example.premierclone.premierclone.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "match_event", indexes = {
        @Index(columnList = "match_id")
})
public class MatchEvent {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="match_id")
    private Match match;

    @Enumerated(EnumType.STRING)
    private EventType eventType; // GOAL, ASSIST, YELLOW_CARD, RED_CARD, SUB_IN, SUB_OUT, OWN_GOAL, PENALTY_GOAL

    private Integer minute;

    @ManyToOne
    @JoinColumn(name="team_id")
    private Team team;

    @ManyToOne
    @JoinColumn(name="player_id")
    private Player player;

    // e.g., assist provider or substituted player
    @ManyToOne
    @JoinColumn(name="related_player_id")
    private Player relatedPlayer;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String meta; // optional JSON metadata

    private LocalDateTime createdAt = LocalDateTime.now();

    public MatchEvent() {}

    // getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Match getMatch() { return match; }
    public void setMatch(Match match) { this.match = match; }

    public EventType getEventType() { return eventType; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }

    public Integer getMinute() { return minute; }
    public void setMinute(Integer minute) { this.minute = minute; }

    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }

    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }

    public Player getRelatedPlayer() { return relatedPlayer; }
    public void setRelatedPlayer(Player relatedPlayer) { this.relatedPlayer = relatedPlayer; }

    public String getMeta() { return meta; }
    public void setMeta(String meta) { this.meta = meta; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
