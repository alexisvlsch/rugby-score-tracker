package org.ppke.itk.rugbyscoretracker.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ppke.itk.rugbyscoretracker.domain.Competition;
import org.ppke.itk.rugbyscoretracker.dto.StandingRow;
import org.ppke.itk.rugbyscoretracker.exception.NotFoundException;
import org.ppke.itk.rugbyscoretracker.repository.CompetitionRepository;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

/** Builds the standings table as a PDF file (library: OpenPDF). */
@Slf4j
@Service
@RequiredArgsConstructor
public class PdfService {

    private static final String[] HEADERS = {"#", "Team", "P", "W", "D", "L", "PF", "PA", "Diff", "BP", "Pts"};

    private final StandingsService standingsService;
    private final CompetitionRepository competitionRepository;

    public byte[] standingsPdf(Long competitionId) {
        Competition competition = competitionRepository.findById(competitionId)
                .orElseThrow(() -> new NotFoundException("Competition " + competitionId + " not found"));
        List<StandingRow> rows = standingsService.compute(competitionId);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Paragraph title = new Paragraph(competition.getName() + " " + competition.getSeason() + " - Standings", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            Paragraph date = new Paragraph("Generated on " + LocalDate.now(), FontFactory.getFont(FontFactory.HELVETICA, 9));
            date.setAlignment(Element.ALIGN_CENTER);
            date.setSpacingAfter(15);
            document.add(date);

            // table
            PdfPTable table = new PdfPTable(HEADERS.length);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1, 6, 1, 1, 1, 1, 1.5f, 1.5f, 1.5f, 1, 1.5f});
            table.setHeaderRows(1);   // header repeated if the table goes over two pages

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            for (String header : HEADERS) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                cell.setGrayFill(0.85f);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            for (StandingRow r : rows) {
                addCell(table, String.valueOf(r.rank()), cellFont, Element.ALIGN_CENTER);
                addCell(table, r.team(), cellFont, Element.ALIGN_LEFT);
                addCell(table, String.valueOf(r.played()), cellFont, Element.ALIGN_CENTER);
                addCell(table, String.valueOf(r.won()), cellFont, Element.ALIGN_CENTER);
                addCell(table, String.valueOf(r.drawn()), cellFont, Element.ALIGN_CENTER);
                addCell(table, String.valueOf(r.lost()), cellFont, Element.ALIGN_CENTER);
                addCell(table, String.valueOf(r.pointsFor()), cellFont, Element.ALIGN_CENTER);
                addCell(table, String.valueOf(r.pointsAgainst()), cellFont, Element.ALIGN_CENTER);
                addCell(table, String.valueOf(r.pointsDifference()), cellFont, Element.ALIGN_CENTER);
                addCell(table, String.valueOf(r.bonusPoints()), cellFont, Element.ALIGN_CENTER);
                addCell(table, String.valueOf(r.points()), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10), Element.ALIGN_CENTER);
            }
            document.add(table);
        } catch (Exception e) {
            throw new IllegalStateException("Could not generate the standings PDF", e);
        } finally {
            document.close();
        }

        log.info("Standings PDF generated for competition {}", competitionId);
        return out.toByteArray();
    }

    private void addCell(PdfPTable table, String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(alignment);
        table.addCell(cell);
    }
}
