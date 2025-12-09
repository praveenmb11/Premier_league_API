package com.example.premierclone.premierclone.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.premierclone.premierclone.model.Match;
import com.example.premierclone.premierclone.model.MatchEvent;
import com.example.premierclone.premierclone.model.MatchStatus;
import com.example.premierclone.premierclone.model.Player;
import com.example.premierclone.premierclone.model.PlayerStats;
import com.example.premierclone.premierclone.model.Team;
import com.example.premierclone.premierclone.model.TeamStats;
import com.example.premierclone.premierclone.payload.MatchEventDTO;
import com.example.premierclone.premierclone.payload.MatchResultRequest;
import com.example.premierclone.premierclone.repository.MatchEventRepository;
import com.example.premierclone.premierclone.repository.MatchRepository;
import com.example.premierclone.premierclone.repository.PlayerRepository;
import com.example.premierclone.premierclone.repository.PlayerStatsRepository;
import com.example.premierclone.premierclone.repository.TeamRepository;
import com.example.premierclone.premierclone.repository.TeamStatsRepository;
import com.example.premierclone.premierclone.model.EventType;

//import ch.qos.logback.core.spi.ConfigurationEvent.EventType;

@Service
public class MatchService {

    private final MatchRepository matchRepo;
    private final MatchEventRepository eventRepo;
    private final PlayerRepository playerRepo;
    private final TeamRepository teamRepo;
    private final PlayerStatsRepository playerStatsRepo;
    private final TeamStatsRepository teamStatsRepo;

    public MatchService(MatchRepository matchRepo,
                        MatchEventRepository eventRepo,
                        PlayerRepository playerRepo,
                        TeamRepository teamRepo,
                        PlayerStatsRepository playerStatsRepo,
                        TeamStatsRepository teamStatsRepo) {
        this.matchRepo = matchRepo;
        this.eventRepo = eventRepo;
        this.playerRepo = playerRepo;
        this.teamRepo = teamRepo;
        this.playerStatsRepo = playerStatsRepo;
        this.teamStatsRepo = teamStatsRepo;
    }

    @Transactional
    public void processDetailedResult(Long matchId, MatchResultRequest req, Long performedByUserId) {
        Match match = matchRepo.findById(matchId).orElseThrow(() -> new IllegalArgumentException("Match not found"));
        if (match.getStatus() == MatchStatus.FINISHED) {
            throw new IllegalArgumentException("Match already finished");
        }

        // Validate teams exist
        Team home = match.getHomeTeam();
        Team away = match.getAwayTeam();
        if (home == null || away == null) throw new IllegalArgumentException("Match teams missing");

        // Validate events players belong to the teams
        List<MatchEventDTO> events = req.getEvents();
        if (events != null) {
            for (MatchEventDTO e : events) {
                if (e.getPlayerId() != null) {
                    Player p = playerRepo.findById(e.getPlayerId()).orElseThrow(() -> new IllegalArgumentException("Player not found: " + e.getPlayerId()));
                    Long playerTeamId = p.getTeam() == null ? null : p.getTeam().getId();
                    if (!playerTeamId.equals(e.getTeamId())) {
                        throw new IllegalArgumentException("Player " + p.getId() + " does not belong to team " + e.getTeamId());
                    }
                }
                if (e.getRelatedPlayerId() != null) {
                    Player rp = playerRepo.findById(e.getRelatedPlayerId()).orElseThrow(() -> new IllegalArgumentException("Related player not found: " + e.getRelatedPlayerId()));
                    Long relatedTeamId = rp.getTeam() == null ? null : rp.getTeam().getId();
                    if (!relatedTeamId.equals(e.getTeamId())) {
                        // allow related player to be from same team (assist) else reject
                        throw new IllegalArgumentException("Related player " + rp.getId() + " not in team " + e.getTeamId());
                    }
                }
            }
        }

        // Save events
        if (events != null) {
            for (MatchEventDTO dto : events) {
                MatchEvent me = new MatchEvent();
                me.setMatch(match);
                me.setEventType(EventType.valueOf(dto.getEventType()));
                me.setMinute(dto.getMinute());
                Team t = teamRepo.findById(dto.getTeamId()).orElseThrow();
                me.setTeam(t);
                if (dto.getPlayerId() != null) me.setPlayer(playerRepo.findById(dto.getPlayerId()).orElseThrow());
                if (dto.getRelatedPlayerId() != null) me.setRelatedPlayer(playerRepo.findById(dto.getRelatedPlayerId()).orElseThrow());
                me.setMeta(dto.getMeta());
                eventRepo.save(me);
            }
        }

        // Update match scores
        if (req.getHomeGoals() != null) match.setHomeScore(req.getHomeGoals());
        if (req.getAwayGoals() != null) match.setAwayScore(req.getAwayGoals());
        match.setStatus(MatchStatus.FINISHED);
        match.setLastUpdatedAt(java.time.LocalDateTime.now());
        matchRepo.save(match);

        // Recalculate stats for the season
        String season = req.getSeason() == null ? "default" : req.getSeason();
        recalculateStatsForMatch(match, events, season);
    }

    private void recalculateStatsForMatch(Match match, List<MatchEventDTO> events, String season) {
        // Simple approach: update team/player stats incrementally based on events
        // Update team stats
        Team home = match.getHomeTeam();
        Team away = match.getAwayTeam();
        updateTeamStatsOnMatchResult(home, away, match, season);

        // Update player stats based on events
        if (events != null) {
            for (MatchEventDTO e : events) {
                EventType et = EventType.valueOf(e.getEventType());
                Player player = e.getPlayerId() == null ? null : playerRepo.findById(e.getPlayerId()).orElse(null);
                Player related = e.getRelatedPlayerId() == null ? null : playerRepo.findById(e.getRelatedPlayerId()).orElse(null);

                if (et == EventType.GOAL || et == EventType.PENALTY_GOAL || et == EventType.OWN_GOAL) {
                    if (player != null) {
                        PlayerStats ps = playerStatsRepo.findByPlayerAndSeason(player, season).orElseGet(() -> {
                            PlayerStats n = new PlayerStats();
                            n.setPlayer(player);
                            n.setSeason(season);
                            return n;
                        });
                        // Own-goal handling: if OWN_GOAL then increment other team's goals only; we keep simple: own goals not counted as player's goals
                        if (et != EventType.OWN_GOAL) {
                            ps.setGoals(ps.getGoals() + 1);
                        }
                        playerStatsRepo.save(ps);
                    }
                    if (related != null) {
                        PlayerStats aps = playerStatsRepo.findByPlayerAndSeason(related, season).orElseGet(() -> {
                            PlayerStats n = new PlayerStats();
                            n.setPlayer(related);
                            n.setSeason(season);
                            return n;
                        });
                        aps.setAssists(aps.getAssists() + 1);
                        playerStatsRepo.save(aps);
                    }
                } else if (et == EventType.YELLOW_CARD) {
                    if (player != null) {
                        PlayerStats ps = playerStatsRepo.findByPlayerAndSeason(player, season).orElseGet(() -> {
                            PlayerStats n = new PlayerStats();
                            n.setPlayer(player);
                            n.setSeason(season);
                            return n;
                        });
                        ps.setYellowCards(ps.getYellowCards() + 1);
                        playerStatsRepo.save(ps);
                    }
                } else if (et == EventType.RED_CARD) {
                    if (player != null) {
                        PlayerStats ps = playerStatsRepo.findByPlayerAndSeason(player, season).orElseGet(() -> {
                            PlayerStats n = new PlayerStats();
                            n.setPlayer(player);
                            n.setSeason(season);
                            return n;
                        });
                        ps.setRedCards(ps.getRedCards() + 1);
                        playerStatsRepo.save(ps);
                    }
                }
                // Substitutions, minutes, saves etc. can be handled similarly if data provided
            }
        }
    }

    private void updateTeamStatsOnMatchResult(Team home, Team away, Match match, String season) {
        TeamStats homeStats = teamStatsRepo.findByTeamAndSeason(home, season).orElseGet(() -> {
            TeamStats t = new TeamStats();
            t.setTeam(home);
            t.setSeason(season);
            return t;
        });
        TeamStats awayStats = teamStatsRepo.findByTeamAndSeason(away, season).orElseGet(() -> {
            TeamStats t = new TeamStats();
            t.setTeam(away);
            t.setSeason(season);
            return t;
        });

        // Update matches played
        homeStats.setMatchesPlayed(homeStats.getMatchesPlayed() + 1);
        awayStats.setMatchesPlayed(awayStats.getMatchesPlayed() + 1);

        int hGoals = match.getHomeScore();
        int aGoals = match.getAwayScore();

        homeStats.setGoalsScored(homeStats.getGoalsScored() + hGoals);
        homeStats.setGoalsConceded(homeStats.getGoalsConceded() + aGoals);
        awayStats.setGoalsScored(awayStats.getGoalsScored() + aGoals);
        awayStats.setGoalsConceded(awayStats.getGoalsConceded() + hGoals);

        // result
        if (hGoals > aGoals) {
            homeStats.setWins(homeStats.getWins() + 1);
            homeStats.setPoints(homeStats.getPoints() + 3);
            awayStats.setLosses(awayStats.getLosses() + 1);
        } else if (hGoals < aGoals) {
            awayStats.setWins(awayStats.getWins() + 1);
            awayStats.setPoints(awayStats.getPoints() + 3);
            homeStats.setLosses(homeStats.getLosses() + 1);
        } else {
            homeStats.setDraws(homeStats.getDraws() + 1);
            awayStats.setDraws(awayStats.getDraws() + 1);
            homeStats.setPoints(homeStats.getPoints() + 1);
            awayStats.setPoints(awayStats.getPoints() + 1);
        }

        homeStats.setGoalDifference(homeStats.getGoalsScored() - homeStats.getGoalsConceded());
        awayStats.setGoalDifference(awayStats.getGoalsScored() - awayStats.getGoalsConceded());

        // clean sheets
        if (aGoals == 0) homeStats.setCleanSheets(homeStats.getCleanSheets() + 1);
        if (hGoals == 0) awayStats.setCleanSheets(awayStats.getCleanSheets() + 1);

        teamStatsRepo.save(homeStats);
        teamStatsRepo.save(awayStats);
    }
}
