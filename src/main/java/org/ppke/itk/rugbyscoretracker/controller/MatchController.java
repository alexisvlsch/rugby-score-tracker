package org.ppke.itk.rugbyscoretracker.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ppke.itk.rugbyscoretracker.dto.MatchDto;
import org.ppke.itk.rugbyscoretracker.dto.MatchRequest;
import org.ppke.itk.rugbyscoretracker.dto.PageResponse;
import org.ppke.itk.rugbyscoretracker.service.MatchService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/**
 * Full CRUD on matches + paginated list.
 * Who may call what is decided in SecurityConfig: GET = USER or ADMIN, POST/PUT/DELETE = ADMIN.
 */
@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    /**
     * GET /api/matches?competitionId=1&round=1&page=0&limit=10&sort=kickoff,desc
     * Every parameter is optional. "limit" is the page size (renamed in application.yaml).
     */
    @GetMapping
    public PageResponse<MatchDto> list(
            @RequestParam(required = false) Long competitionId,
            @RequestParam(required = false) Integer round,
            @ParameterObject @PageableDefault(size = 10, sort = "kickoff", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(matchService.search(competitionId, round, pageable));
    }

    @GetMapping("/{id}")
    public MatchDto get(@PathVariable Long id) {
        return matchService.findById(id);
    }

    /** 201 Created + Location header pointing to the new match. */
    @PostMapping
    public ResponseEntity<MatchDto> create(@Valid @RequestBody MatchRequest request) {
        MatchDto created = matchService.create(request);
        return ResponseEntity.created(URI.create("/api/matches/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public MatchDto update(@PathVariable Long id, @Valid @RequestBody MatchRequest request) {
        return matchService.update(id, request);
    }

    /** 204 No Content. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        matchService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
