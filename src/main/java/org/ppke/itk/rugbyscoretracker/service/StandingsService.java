package org.ppke.itk.rugbyscoretracker.service;

import lombok.RequiredArgsConstructor;
import org.ppke.itk.rugbyscoretracker.domain.BonusRule;
import org.ppke.itk.rugbyscoretracker.domain.Competition;
import org.ppke.itk.rugbyscoretracker.domain.Match;
import org.ppke.itk.rugbyscoretracker.domain.MatchStatus;
import org.ppke.itk.rugbyscoretracker.domain.Team;
import org.ppke.itk.rugbyscoretracker.dto.StandingRow;
import org.ppke.itk.rugbyscoretracker.exception.NotFoundException;
import org.ppke.itk.rugbyscoretracker.repository.CompetitionRepository;
import org.ppke.itk.rugbyscoretracker.repository.MatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Computes the standings of a competition from its FINISHED matches.
 * Nothing is stored: the table is recalculated on every request, so it is always up to date.
 */
@Service
@RequiredArgsConstructor
public class StandingsService {

    private final CompetitionRepository competitionRepository;
    private final MatchRepository matchRepository;

    @Transactional(readOnly = true)
    public List<StandingRow> compute(Long competitionId) {
        Competition competition = competitionRepository.findById(competitionId)
                .orElseThrow(() -> new NotFoundException("Competition " + competitionId + " not found"));

        // 1. one empty line per team of the competition
        Map<Long, TeamStats> stats = new HashMap<>();
        for (Team team : competition.getTeams()) {
            stats.put(team.getId(), new TeamStats(team));
        }

        // 2. each finished match updates the two teams
        List<Match> matches = matchRepository.findByCompetitionIdAndStatus(competitionId, MatchStatus.FINISHED);
        for (Match m : matches) {
            stats.get(m.getHomeTeam().getId())
                    .addMatch(m.getHomeScore(), m.getAwayScore(), m.getHomeTries(), m.getAwayTries(), competition.getBonusRule());
            stats.get(m.getAwayTeam().getId())
                    .addMatch(m.getAwayScore(), m.getHomeScore(), m.getAwayTries(), m.getHomeTries(), competition.getBonusRule());
        }

        // 3. sort: points, then points difference, then name
        List<TeamStats> sorted = new ArrayList<>(stats.values());
        sorted.sort(Comparator.comparingInt(TeamStats::points).reversed()
                .thenComparing(Comparator.comparingInt(TeamStats::difference).reversed())
                .thenComparing(s -> s.team.getName()));

        // 4. build the rows with their rank
        List<StandingRow> rows = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            rows.add(sorted.get(i).toRow(i + 1));
        }
        return rows;
    }

    /**
     * Points won by ONE team in ONE match (the core rule of the project, unit-tested).
     * Base: win 4, draw 2, loss 0.
     * LNR (Top 14): +1 if 3 tries more than the opponent, +1 if lost by 5 points or fewer.
     * WORLD_RUGBY:  +1 if 4 tries or more,                 +1 if lost by 7 points or fewer.
     */
    public static int matchPoints(int scored, int conceded, int tries, int opponentTries, BonusRule rule) {
        return basePoints(scored, conceded) + bonusPoints(scored, conceded, tries, opponentTries, rule);
    }

    static int basePoints(int scored, int conceded) {
        if (scored > conceded) return 4;
        if (scored == conceded) return 2;
        return 0;
    }

    static int bonusPoints(int scored, int conceded, int tries, int opponentTries, BonusRule rule) {
        int bonus = 0;
        boolean lost = scored < conceded;
        if (rule == BonusRule.LNR) {
            if (tries - opponentTries >= 3) bonus++;
            if (lost && conceded - scored <= 5) bonus++;
        } else { // WORLD_RUGBY
            if (tries >= 4) bonus++;
            if (lost && conceded - scored <= 7) bonus++;
        }
        return bonus;
    }

    /** Running totals of one team while we go through the matches. */
    private static class TeamStats {
        private final Team team;
        private int played, won, drawn, lost, pointsFor, pointsAgainst, bonus, points;

        TeamStats(Team team) {
            this.team = team;
        }

        void addMatch(int scored, int conceded, int tries, int opponentTries, BonusRule rule) {
            played++;
            pointsFor += scored;
            pointsAgainst += conceded;
            if (scored > conceded) won++;
            else if (scored == conceded) drawn++;
            else lost++;
            bonus += bonusPoints(scored, conceded, tries, opponentTries, rule);
            points += matchPoints(scored, conceded, tries, opponentTries, rule);
        }

        int points() {
            return points;
        }

        int difference() {
            return pointsFor - pointsAgainst;
        }

        StandingRow toRow(int rank) {
            return new StandingRow(rank, team.getId(), team.getName(), played, won, drawn, lost,
                    pointsFor, pointsAgainst, difference(), bonus, points);
        }
    }
}
