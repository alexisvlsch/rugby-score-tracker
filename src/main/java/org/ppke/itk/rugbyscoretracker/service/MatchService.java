package org.ppke.itk.rugbyscoretracker.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ppke.itk.rugbyscoretracker.domain.Competition;
import org.ppke.itk.rugbyscoretracker.domain.Match;
import org.ppke.itk.rugbyscoretracker.domain.MatchStatus;
import org.ppke.itk.rugbyscoretracker.domain.Team;
import org.ppke.itk.rugbyscoretracker.dto.MatchDto;
import org.ppke.itk.rugbyscoretracker.dto.MatchRequest;
import org.ppke.itk.rugbyscoretracker.exception.BadRequestException;
import org.ppke.itk.rugbyscoretracker.exception.NotFoundException;
import org.ppke.itk.rugbyscoretracker.repository.CompetitionRepository;
import org.ppke.itk.rugbyscoretracker.repository.MatchRepository;
import org.ppke.itk.rugbyscoretracker.repository.TeamRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business logic for matches. The controller only deals with HTTP, this class with the rules. */
@Slf4j
@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final CompetitionRepository competitionRepository;

    @Transactional(readOnly = true)
    public Page<MatchDto> search(Long competitionId, Integer round, Pageable pageable) {
        return matchRepository.search(competitionId, round, pageable).map(MatchDto::from);
    }

    @Transactional(readOnly = true)
    public MatchDto findById(Long id) {
        return MatchDto.from(getMatch(id));
    }

    @Transactional
    public MatchDto create(MatchRequest request) {
        Match match = new Match();
        apply(match, request);
        Match saved = matchRepository.save(match);
        log.info("Match {} created: {} vs {}", saved.getId(), saved.getHomeTeam().getName(), saved.getAwayTeam().getName());
        return MatchDto.from(saved);
    }

    @Transactional
    public MatchDto update(Long id, MatchRequest request) {
        Match match = getMatch(id);
        apply(match, request);   // no save() needed: the entity is managed, changes are flushed at commit
        log.info("Match {} updated ({} {}-{} {})", id, match.getHomeTeam().getName(),
                match.getHomeScore(), match.getAwayScore(), match.getAwayTeam().getName());
        return MatchDto.from(match);
    }

    @Transactional
    public void delete(Long id) {
        if (!matchRepository.existsById(id)) {
            throw new NotFoundException("Match " + id + " not found");
        }
        matchRepository.deleteById(id);
        log.info("Match {} deleted", id);
    }

    // ---------------------------------------------------------------- helpers

    private Match getMatch(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Match " + id + " not found"));
    }

    /** Copies the request into the entity after checking the rules that annotations cannot express. */
    private void apply(Match match, MatchRequest r) {
        if (r.homeTeamId().equals(r.awayTeamId())) {
            throw new BadRequestException("Home team and away team must be different");
        }
        if (r.status() == MatchStatus.FINISHED
                && (r.homeScore() == null || r.awayScore() == null || r.homeTries() == null || r.awayTries() == null)) {
            throw new BadRequestException("A FINISHED match needs both scores and both numbers of tries");
        }

        Competition competition = competitionRepository.findById(r.competitionId())
                .orElseThrow(() -> new NotFoundException("Competition " + r.competitionId() + " not found"));
        Team home = getTeam(r.homeTeamId());
        Team away = getTeam(r.awayTeamId());

        match.setCompetition(competition);
        match.setRound(r.round());
        match.setKickoff(r.kickoff());
        match.setHomeTeam(home);
        match.setAwayTeam(away);
        match.setHomeScore(r.homeScore());
        match.setAwayScore(r.awayScore());
        match.setHomeTries(r.homeTries());
        match.setAwayTries(r.awayTries());
        match.setStatus(r.status());
    }

    private Team getTeam(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Team " + id + " not found"));
    }
}
