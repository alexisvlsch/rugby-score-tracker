package org.ppke.itk.rugbyscoretracker.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ppke.itk.rugbyscoretracker.domain.Team;
import org.ppke.itk.rugbyscoretracker.dto.PlayerDto;
import org.ppke.itk.rugbyscoretracker.dto.TeamDto;
import org.ppke.itk.rugbyscoretracker.dto.TeamRequest;
import org.ppke.itk.rugbyscoretracker.exception.NotFoundException;
import org.ppke.itk.rugbyscoretracker.repository.PlayerRepository;
import org.ppke.itk.rugbyscoretracker.repository.TeamRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;

    @Transactional(readOnly = true)
    public List<TeamDto> findAll() {
        return teamRepository.findAll(Sort.by("name")).stream()
                .map(TeamDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TeamDto findById(Long id) {
        return TeamDto.from(getTeam(id));
    }

    @Transactional
    public TeamDto create(TeamRequest request) {
        Team team = new Team();
        apply(team, request);
        Team saved = teamRepository.save(team);
        log.info("Team {} created: {}", saved.getId(), saved.getName());
        return TeamDto.from(saved);
    }

    @Transactional
    public TeamDto update(Long id, TeamRequest request) {
        Team team = getTeam(id);
        apply(team, request);
        log.info("Team {} updated", id);
        return TeamDto.from(team);
    }

    /**
     * A team that still has matches cannot be deleted: the database refuses it (foreign key)
     * and GlobalExceptionHandler answers 409 Conflict. Its players are deleted with it (ON DELETE CASCADE).
     */
    @Transactional
    public void delete(Long id) {
        Team team = getTeam(id);
        teamRepository.delete(team);
        teamRepository.flush();   // run the DELETE now, so a foreign key error is caught here
        log.info("Team {} deleted", id);
    }

    @Transactional(readOnly = true)
    public List<PlayerDto> findPlayers(Long teamId) {
        getTeam(teamId);   // 404 if the team does not exist
        return playerRepository.findByTeamIdOrderByPositionAscLastNameAsc(teamId).stream()
                .map(PlayerDto::from)
                .toList();
    }

    /**
     * Logo of a team, in this order:
     * 1. the logo stored in the database (team.logo), if any;
     * 2. the file resources/images/logos/{teamId}.png shipped with the app;
     * 3. a default image.
     */
    @Transactional(readOnly = true)
    public byte[] getLogo(Long teamId) {
        Team team = getTeam(teamId);
        if (team.getLogo() != null) {
            return team.getLogo();
        }
        ClassPathResource teamLogo = new ClassPathResource("images/logos/" + teamId + ".png");
        if (teamLogo.exists()) {
            return read(teamLogo);
        }
        return read(new ClassPathResource("images/default-logo.png"));
    }

    private byte[] read(ClassPathResource resource) {
        try {
            return resource.getContentAsByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + resource.getPath(), e);
        }
    }

    // ---------------------------------------------------------------- helpers

    private Team getTeam(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Team " + id + " not found"));
    }

    private void apply(Team team, TeamRequest r) {
        team.setName(r.name());
        team.setShortName(r.shortName());
        team.setCity(r.city());
        team.setStadium(r.stadium());
    }
}