package org.ppke.itk.rugbyscoretracker.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ppke.itk.rugbyscoretracker.domain.BonusRule;
import org.ppke.itk.rugbyscoretracker.domain.Competition;
import org.ppke.itk.rugbyscoretracker.domain.Match;
import org.ppke.itk.rugbyscoretracker.domain.MatchStatus;
import org.ppke.itk.rugbyscoretracker.domain.Team;
import org.ppke.itk.rugbyscoretracker.dto.StandingRow;
import org.ppke.itk.rugbyscoretracker.repository.CompetitionRepository;
import org.ppke.itk.rugbyscoretracker.repository.MatchRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/**
 * TEST 1 - unit test of the business rule (no Spring, no database).
 * The repositories are replaced by Mockito mocks that return the data we choose.
 */
@ExtendWith(MockitoExtension.class)
class StandingsServiceTest {

    @Mock
    private CompetitionRepository competitionRepository;

    @Mock
    private MatchRepository matchRepository;

    @InjectMocks
    private StandingsService standingsService;

    // ------------------------------------------------ points of one match (static method)

    @Test
    void lnrWinWithoutBonusGivesFourPoints() {
        // Toulouse 27-22 La Rochelle, 3 tries to 2: only 1 try more -> no offensive bonus
        assertEquals(4, StandingsService.matchPoints(27, 22, 3, 2, BonusRule.LNR));
    }

    @Test
    void lnrLossByFivePointsGivesDefensiveBonus() {
        // La Rochelle loses 22-27: lost by 5 -> 1 point
        assertEquals(1, StandingsService.matchPoints(22, 27, 2, 3, BonusRule.LNR));
    }

    @Test
    void lnrWinWithThreeTriesMoreGivesFivePoints() {
        // UBB 38-10 Toulon, 5 tries to 1
        assertEquals(5, StandingsService.matchPoints(38, 10, 5, 1, BonusRule.LNR));
    }

    @Test
    void drawGivesTwoPoints() {
        assertEquals(2, StandingsService.matchPoints(20, 20, 2, 2, BonusRule.LNR));
    }

    @Test
    void worldRugbyRulesAreDifferent() {
        // lost by 7: defensive bonus in World Rugby, not in LNR
        assertEquals(1, StandingsService.matchPoints(13, 20, 1, 2, BonusRule.WORLD_RUGBY));
        assertEquals(0, StandingsService.matchPoints(13, 20, 1, 2, BonusRule.LNR));
        // 4 tries in a loss by 10: offensive bonus in World Rugby only
        assertEquals(1, StandingsService.matchPoints(24, 34, 4, 5, BonusRule.WORLD_RUGBY));
    }

    // ------------------------------------------------ full table (with Mockito)

    @Test
    void computeSortsTeamsByPoints() {
        Team toulouse = team(13L, "Stade Toulousain");
        Team rochelle = team(5L, "Stade Rochelais");
        Competition top14 = new Competition();
        top14.setId(1L);
        top14.setBonusRule(BonusRule.LNR);
        top14.getTeams().add(toulouse);
        top14.getTeams().add(rochelle);

        Match match = new Match();
        match.setHomeTeam(rochelle);
        match.setAwayTeam(toulouse);
        match.setHomeScore(22);
        match.setAwayScore(27);
        match.setHomeTries(2);
        match.setAwayTries(3);
        match.setStatus(MatchStatus.FINISHED);

        when(competitionRepository.findById(1L)).thenReturn(Optional.of(top14));
        when(matchRepository.findByCompetitionIdAndStatus(1L, MatchStatus.FINISHED)).thenReturn(List.of(match));

        List<StandingRow> table = standingsService.compute(1L);

        assertEquals(2, table.size());
        assertEquals("Stade Toulousain", table.get(0).team());   // winner first
        assertEquals(4, table.get(0).points());
        assertEquals("Stade Rochelais", table.get(1).team());
        assertEquals(1, table.get(1).points());                   // defensive bonus
        assertEquals(1, table.get(1).bonusPoints());
    }

    private Team team(Long id, String name) {
        Team team = new Team();
        team.setId(id);
        team.setName(name);
        return team;
    }
}
