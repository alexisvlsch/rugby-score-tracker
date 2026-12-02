package org.ppke.itk.rugbyscoretracker.controller;

import lombok.RequiredArgsConstructor;
import org.ppke.itk.rugbyscoretracker.dto.CompetitionDto;
import org.ppke.itk.rugbyscoretracker.dto.StandingRow;
import org.ppke.itk.rugbyscoretracker.repository.CompetitionRepository;
import org.ppke.itk.rugbyscoretracker.service.PdfService;
import org.ppke.itk.rugbyscoretracker.service.StandingsService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Competitions and their standings (JSON or PDF). Read-only: USER or ADMIN. */
@RestController
@RequestMapping("/api/competitions")
@RequiredArgsConstructor
public class CompetitionController {

    private final CompetitionRepository competitionRepository;
    private final StandingsService standingsService;
    private final PdfService pdfService;

    @GetMapping
    public List<CompetitionDto> list() {
        return competitionRepository.findAll().stream().map(CompetitionDto::from).toList();
    }

    /** GET /api/competitions/1/standings */
    @GetMapping("/{id}/standings")
    public List<StandingRow> standings(@PathVariable Long id) {
        return standingsService.compute(id);
    }

    /** GET /api/competitions/1/standings.pdf: the browser downloads "standings.pdf". */
    @GetMapping(value = "/{id}/standings.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> standingsPdf(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"standings.pdf\"")
                .body(pdfService.standingsPdf(id));
    }
}
