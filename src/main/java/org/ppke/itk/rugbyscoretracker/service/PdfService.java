package org.ppke.itk.rugbyscoretracker.service;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ppke.itk.rugbyscoretracker.domain.Competition;
import org.ppke.itk.rugbyscoretracker.dto.StandingRow;
import org.ppke.itk.rugbyscoretracker.exception.NotFoundException;
import org.ppke.itk.rugbyscoretracker.repository.CompetitionRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Builds the standings table as a PDF (library: OpenPDF).
 * Layout: header with the competition logo, coloured table (qualification / relegation zones),
 * legend, and a footer with the page number.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PdfService {

    // colours of the document
    private static final Color NAVY = new Color(31, 58, 95);
    private static final Color LIGHT_ROW = new Color(244, 246, 249);
    private static final Color BORDER = new Color(221, 227, 234);
    private static final Color GREY_TEXT = new Color(100, 116, 139);
    private static final Color SEMI_FINAL = new Color(21, 128, 61);     // ranks 1-2
    private static final Color PLAY_OFF = new Color(134, 239, 172);     // ranks 3-6
    private static final Color ACCESS_MATCH = new Color(251, 146, 60);  // second to last
    private static final Color RELEGATED = new Color(220, 38, 38);      // last

    // fonts (Helvetica handles French accents such as "Bègles")
    private static final Font TITLE = new Font(Font.HELVETICA, 20, Font.BOLD, NAVY);
    private static final Font SUBTITLE = new Font(Font.HELVETICA, 10, Font.NORMAL, GREY_TEXT);
    private static final Font HEADER = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
    private static final Font CELL = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
    private static final Font CELL_BOLD = new Font(Font.HELVETICA, 10, Font.BOLD, Color.BLACK);
    private static final Font POINTS = new Font(Font.HELVETICA, 11, Font.BOLD, NAVY);
    private static final Font SMALL = new Font(Font.HELVETICA, 8, Font.NORMAL, GREY_TEXT);

    private static final String[] HEADERS = {"#", "TEAM", "P", "W", "D", "L", "PF", "PA", "DIFF", "BP", "PTS"};
    private static final float[] WIDTHS = {0.8f, 6, 0.9f, 0.9f, 0.9f, 0.9f, 1.2f, 1.2f, 1.3f, 1, 1.3f};

    private final StandingsService standingsService;
    private final CompetitionRepository competitionRepository;
    private final TeamService teamService;

    public byte[] standingsPdf(Long competitionId) {
        Competition competition = competitionRepository.findById(competitionId)
                .orElseThrow(() -> new NotFoundException("Competition " + competitionId + " not found"));
        List<StandingRow> rows = standingsService.compute(competitionId);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 40, 50);
        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            writer.setPageEvent(new Footer());
            document.open();

            document.add(header(competition, rows));
            document.add(table(rows));
            document.add(legend());
        } catch (Exception e) {
            throw new IllegalStateException("Could not generate the standings PDF", e);
        } finally {
            document.close();
        }

        log.info("Standings PDF generated for competition {}", competitionId);
        return out.toByteArray();
    }

    // ---------------------------------------------------------------- parts of the page

    /** Logo on the left, title and subtitle on the right. */
    private PdfPTable header(Competition competition, List<StandingRow> rows) throws Exception {
        PdfPTable header = new PdfPTable(2);
        header.setWidthPercentage(100);
        header.setWidths(new float[]{1, 5});
        header.setSpacingAfter(18);

        Image logo = Image.getInstance(competitionLogo(competition.getId()));
        logo.scaleToFit(64, 64);
        PdfPCell logoCell = new PdfPCell(logo);
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        header.addCell(logoCell);

        int matchesPlayed = rows.stream().mapToInt(StandingRow::played).sum() / 2;
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.BOTTOM);
        titleCell.setBorderColor(NAVY);
        titleCell.setBorderWidth(2);
        titleCell.setPaddingBottom(10);
        titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        titleCell.addElement(new Paragraph(competition.getName() + " " + competition.getSeason(), TITLE));
        titleCell.addElement(new Paragraph("Standings after " + matchesPlayed + " matches played  ·  generated on " + date, SUBTITLE));
        header.addCell(titleCell);
        return header;
    }

    /** The standings table, with a coloured stripe for the qualification and relegation zones. */
    private PdfPTable table(List<StandingRow> rows) throws Exception {
        PdfPTable table = new PdfPTable(HEADERS.length);
        table.setWidthPercentage(100);
        table.setWidths(WIDTHS);
        table.setHeaderRows(1);

        for (String title : HEADERS) {
            PdfPCell cell = new PdfPCell(new Phrase(title, HEADER));
            cell.setBackgroundColor(NAVY);
            cell.setBorder(Rectangle.NO_BORDER);
            cell.setPadding(7);
            cell.setHorizontalAlignment(title.equals("TEAM") ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        for (StandingRow r : rows) {
            Color background = r.rank() % 2 == 0 ? LIGHT_ROW : Color.WHITE;
            Color zone = zoneColor(r.rank(), rows.size());

            // rank cell: thick coloured line on the left for the zones
            PdfPCell rank = cell(String.valueOf(r.rank()), CELL_BOLD, background, Element.ALIGN_CENTER);
            if (zone != null) {
                rank.setBorder(Rectangle.LEFT | Rectangle.BOTTOM);
                rank.setBorderColorLeft(zone);
                rank.setBorderWidthLeft(5);
            }
            table.addCell(rank);

            table.addCell(teamCell(r, background));
            table.addCell(cell(String.valueOf(r.played()), CELL, background, Element.ALIGN_CENTER));
            table.addCell(cell(String.valueOf(r.won()), CELL, background, Element.ALIGN_CENTER));
            table.addCell(cell(String.valueOf(r.drawn()), CELL, background, Element.ALIGN_CENTER));
            table.addCell(cell(String.valueOf(r.lost()), CELL, background, Element.ALIGN_CENTER));
            table.addCell(cell(String.valueOf(r.pointsFor()), CELL, background, Element.ALIGN_CENTER));
            table.addCell(cell(String.valueOf(r.pointsAgainst()), CELL, background, Element.ALIGN_CENTER));
            String diff = (r.pointsDifference() > 0 ? "+" : "") + r.pointsDifference();
            table.addCell(cell(diff, CELL, background, Element.ALIGN_CENTER));
            table.addCell(cell(String.valueOf(r.bonusPoints()), CELL, background, Element.ALIGN_CENTER));
            table.addCell(cell(String.valueOf(r.points()), POINTS, background, Element.ALIGN_CENTER));
        }
        return table;
    }

    /** Colour key + abbreviations under the table. */
    private PdfPTable legend() throws Exception {
        PdfPTable legend = new PdfPTable(8);
        legend.setWidthPercentage(100);
        legend.setWidths(new float[]{0.25f, 2.2f, 0.25f, 2.2f, 0.25f, 2.2f, 0.25f, 2.2f});
        legend.setSpacingBefore(14);

        addLegendItem(legend, SEMI_FINAL, "1-2: semi-finals");
        addLegendItem(legend, PLAY_OFF, "3-6: play-offs");
        addLegendItem(legend, ACCESS_MATCH, "13: access match");
        addLegendItem(legend, RELEGATED, "14: relegated");

        PdfPCell abbreviations = new PdfPCell(new Phrase(
                "P played · W won · D drawn · L lost · PF points for · PA points against · BP bonus points. "
                        + "Win 4, draw 2, loss 0; +1 for 3 tries more than the opponent; +1 for a loss by 5 points or fewer.",
                SMALL));
        abbreviations.setColspan(8);
        abbreviations.setBorder(Rectangle.NO_BORDER);
        abbreviations.setPaddingTop(8);
        legend.addCell(abbreviations);
        return legend;
    }

    // ---------------------------------------------------------------- helpers

    private PdfPCell cell(String text, Font font, Color background, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(background);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(BORDER);
        cell.setPaddingTop(6);
        cell.setPaddingBottom(7);
        cell.setHorizontalAlignment(alignment);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return cell;
    }

    /** Team cell: small logo (same image as GET /api/teams/{id}/logo) followed by the team name. */
    private PdfPCell teamCell(StandingRow r, Color background) throws Exception {
        Image logo = Image.getInstance(teamService.getLogo(r.teamId()));
        logo.scaleToFit(16, 16);

        Phrase phrase = new Phrase();
        phrase.add(new Chunk(logo, 0, -4, true));      // image inside the line of text, slightly lowered
        phrase.add(new Chunk("   " + r.team(), CELL_BOLD));

        PdfPCell cell = new PdfPCell(phrase);
        cell.setBackgroundColor(background);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(BORDER);
        cell.setPaddingTop(4);
        cell.setPaddingBottom(6);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return cell;
    }

    private void addLegendItem(PdfPTable legend, Color color, String label) {
        PdfPCell square = new PdfPCell(new Phrase(" "));
        square.setBackgroundColor(color);
        square.setBorder(Rectangle.NO_BORDER);
        legend.addCell(square);

        PdfPCell text = new PdfPCell(new Phrase(label, SMALL));
        text.setBorder(Rectangle.NO_BORDER);
        text.setPaddingLeft(5);
        legend.addCell(text);
    }

    /** Top 14 zones: 1-2 semi-finals, 3-6 play-offs, second to last access match, last relegated. */
    private Color zoneColor(int rank, int teams) {
        if (rank <= 2) return SEMI_FINAL;
        if (rank <= 6) return PLAY_OFF;
        if (rank == teams) return RELEGATED;
        if (rank == teams - 1) return ACCESS_MATCH;
        return null;
    }

    /** Same images as GET /api/competitions/{id}/logo. */
    private byte[] competitionLogo(Long competitionId) throws Exception {
        ClassPathResource logo = new ClassPathResource("images/competitions/" + competitionId + ".png");
        if (!logo.exists()) {
            logo = new ClassPathResource("images/default-logo.png");
        }
        return logo.getContentAsByteArray();
    }

    /** Called by OpenPDF at the end of every page: writes the footer. */
    private static class Footer extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            Phrase text = new Phrase("Rugby Score Tracker  ·  page " + writer.getPageNumber(), SMALL);
            float x = (document.left() + document.right()) / 2;
            ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_CENTER, text, x, document.bottom() - 25, 0);
        }
    }
}