package com.example.premierclone.premierclone.payload;

import java.util.List;
import java.util.Map;

public class MatchResultRequest {
    private String idempotencyKey;
    private Integer homeGoals;
    private Integer awayGoals;
    private Map<String, Object> matchStats; // arbitrary aggregated stats
    private List<MatchEventDTO> events;
    private String notes;
    private String season;

    // getters & setters
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }

    public Integer getHomeGoals() { return homeGoals; }
    public void setHomeGoals(Integer homeGoals) { this.homeGoals = homeGoals; }

    public Integer getAwayGoals() { return awayGoals; }
    public void setAwayGoals(Integer awayGoals) { this.awayGoals = awayGoals; }

    public Map<String, Object> getMatchStats() { return matchStats; }
    public void setMatchStats(Map<String, Object> matchStats) { this.matchStats = matchStats; }

    public List<MatchEventDTO> getEvents() { return events; }
    public void setEvents(List<MatchEventDTO> events) { this.events = events; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }
}
