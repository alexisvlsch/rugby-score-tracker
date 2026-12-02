package org.ppke.itk.rugbyscoretracker.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.ppke.itk.rugbyscoretracker.domain.MatchStatus;

import java.time.LocalDateTime;

/**
 * Body of POST /api/matches and PUT /api/matches/{id} (ADMIN only).
 * The annotations are checked automatically thanks to @Valid in the controller:
 * a wrong value gives 400 Bad Request before the service is even called.
 */
public record MatchRequest(
        @NotNull Long competitionId,
        @NotNull @Min(1) Integer round,
        @NotNull LocalDateTime kickoff,
        @NotNull Long homeTeamId,
        @NotNull Long awayTeamId,
        @Min(0) Integer homeScore,
        @Min(0) Integer awayScore,
        @Min(0) Integer homeTries,
        @Min(0) Integer awayTries,
        @NotNull MatchStatus status) {
}
