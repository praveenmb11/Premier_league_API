package com.example.premierclone.premierclone.payload;

public class MatchEventDTO {
    private String eventType; // GOAL, YELLOW_CARD, SUB_IN, SUB_OUT, etc.
    private Integer minute;
    private Long teamId;
    private Long playerId;
    private Long relatedPlayerId; // assist or substituted player
    private String meta;

    // getters & setters
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public Integer getMinute() { return minute; }
    public void setMinute(Integer minute) { this.minute = minute; }

    public Long getTeamId() { return teamId; }
    public void setTeamId(Long teamId) { this.teamId = teamId; }

    public Long getPlayerId() { return playerId; }
    public void setPlayerId(Long playerId) { this.playerId = playerId; }

    public Long getRelatedPlayerId() { return relatedPlayerId; }
    public void setRelatedPlayerId(Long relatedPlayerId) { this.relatedPlayerId = relatedPlayerId; }

    public String getMeta() { return meta; }
    public void setMeta(String meta) { this.meta = meta; }
}
