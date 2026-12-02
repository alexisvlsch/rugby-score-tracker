package org.ppke.itk.rugbyscoretracker.dto;

/** One line of the standings table. */
public record StandingRow(
        int rank,
        Long teamId,
        String team,
        int played,
        int won,
        int drawn,
        int lost,
        int pointsFor,
        int pointsAgainst,
        int pointsDifference,
        int bonusPoints,
        int points) {
}
