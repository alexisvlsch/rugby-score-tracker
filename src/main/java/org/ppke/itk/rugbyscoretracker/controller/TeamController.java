package org.ppke.itk.rugbyscoretracker.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ppke.itk.rugbyscoretracker.dto.PlayerDto;
import org.ppke.itk.rugbyscoretracker.dto.TeamDto;
import org.ppke.itk.rugbyscoretracker.dto.TeamRequest;
import org.ppke.itk.rugbyscoretracker.service.TeamService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Teams (CRUD) + roster + logo.
 * GET = USER or ADMIN, POST/PUT/DELETE = ADMIN (see SecurityConfig).
 */
@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    @GetMapping
    public List<TeamDto> list() {
        return teamService.findAll();
    }

    @GetMapping("/{id}")
    public TeamDto get(@PathVariable Long id) {
        return teamService.findById(id);
    }

    @PostMapping
    public ResponseEntity<TeamDto> create(@Valid @RequestBody TeamRequest request) {
        TeamDto created = teamService.create(request);
        return ResponseEntity.created(URI.create("/api/teams/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public TeamDto update(@PathVariable Long id, @Valid @RequestBody TeamRequest request) {
        return teamService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        teamService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/teams/13/players: the team's roster, sorted by position then last name. */
    @GetMapping("/{id}/players")
    public List<PlayerDto> players(@PathVariable Long id) {
        return teamService.findPlayers(id);
    }

    /** GET /api/teams/13/logo: a PNG image, not JSON (non-JSON resource of the project). */
    @GetMapping(value = "/{id}/logo", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] logo(@PathVariable Long id) {
        return teamService.getLogo(id);
    }
}
