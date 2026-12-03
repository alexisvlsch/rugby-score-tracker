package org.ppke.itk.rugbyscoretracker.controller;

import lombok.RequiredArgsConstructor;
import org.ppke.itk.rugbyscoretracker.dto.CompetitionDto;
import org.ppke.itk.rugbyscoretracker.dto.StandingRow;
import org.ppke.itk.rugbyscoretracker.exception.NotFoundException;
import org.ppke.itk.rugbyscoretracker.repository.CompetitionRepository;
import org.ppke.itk.rugbyscoretracker.service.PdfService;
import org.ppke.itk.rugbyscoretracker.service.StandingsService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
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

    /**
     * GET /api/competitions/1/logo: PNG image read from resources/images/competitions/{id}.png
     * (default logo if the file does not exist).
     */
    @GetMapping(value = "/{id}/logo", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] logo(@PathVariable Long id) throws IOException {
        if (!competitionRepository.existsById(id)) {
            throw new NotFoundException("Competition " + id + " not found");
        }
        ClassPathResource logo = new ClassPathResource("images/competitions/" + id + ".png");
        if (!logo.exists()) {
            logo = new ClassPathResource("images/default-logo.png");
        }
        return logo.getContentAsByteArray();
    }
}
