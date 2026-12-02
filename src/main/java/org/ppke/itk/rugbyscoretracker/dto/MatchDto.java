package org.ppke.itk.rugbyscoretracker.dto;

import org.ppke.itk.rugbyscoretracker.domain.Match;
import org.ppke.itk.rugbyscoretracker.domain.MatchStatus;

import java.time.LocalDateTime;

/**
 * What the API sends back for a match.
 * We never return the JPA entity itself: the DTO decides exactly which fields are public
 * and avoids lazy-loading problems once the transaction is closed.
 */
public record MatchDto(
        Long id,
        Long competitionId,
        String competition,
        Integer round,
        LocalDateTime kickoff,
        Long homeTeamId,
        String homeTeam,
        Long awayTeamId,
        String awayTeam,
        Integer homeScore,
        Integer awayScore,
        Integer homeTries,
        Integer awayTries,
        MatchStatus status) {

    /** Builds the DTO from the entity. Must be called inside a transaction (lazy relations). */
    public static MatchDto from(Match m) {
        return new MatchDto(
                m.getId(),
                m.getCompetition().getId(),
                m.getCompetition().getName() + " " + m.getCompetition().getSeason(),
                m.getRound(),
                m.getKickoff(),
                m.getHomeTeam().getId(),
                m.getHomeTeam().getName(),
                m.getAwayTeam().getId(),
                m.getAwayTeam().getName(),
                m.getHomeScore(),
                m.getAwayScore(),
                m.getHomeTries(),
                m.getAwayTries(),
                m.getStatus());
    }
}
