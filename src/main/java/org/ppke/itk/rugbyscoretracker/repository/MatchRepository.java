package org.ppke.itk.rugbyscoretracker.repository;

import org.ppke.itk.rugbyscoretracker.domain.Match;
import org.ppke.itk.rugbyscoretracker.domain.MatchStatus;
import org.ppke.itk.rugbyscoretracker.domain.Team;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

    /**
     * GET /api/matches: both filters are optional, paging and sorting come from Pageable (?page, ?limit, ?sort).
     * The entity graph loads competition and both teams in the same SQL query (avoids one extra query per match).
     */
    @EntityGraph(attributePaths = {"competition", "homeTeam", "awayTeam"})
    @Query("""
            select m from Match m
            where (:competitionId is null or m.competition.id = :competitionId)
              and (:round is null or m.round = :round)
            """)
    Page<Match> search(@Param("competitionId") Long competitionId,
                       @Param("round") Integer round,
                       Pageable pageable);

    /** Input of StandingsService. */
    List<Match> findByCompetitionIdAndStatus(Long competitionId, MatchStatus status);

    /** "My matches": every match of the user's favourite teams, newest first. */
    @Query("""
            select m from Match m
            where m.homeTeam in :teams or m.awayTeam in :teams
            order by m.kickoff desc
            """)
    List<Match> findByAnyTeam(@Param("teams") Collection<Team> teams);
}
