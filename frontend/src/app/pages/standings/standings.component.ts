import { Component, OnDestroy, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CompetitionService } from '../../services/competition.service';
import { errorMessage } from '../../services/error-message';
import { Competition, StandingRow } from '../../models/competition';

@Component({
  selector: 'app-standings',
  imports: [RouterLink],
  templateUrl: './standings.component.html',
})
export class StandingsComponent implements OnInit, OnDestroy {
  competition = signal<Competition | null>(null);
  rows = signal<StandingRow[]>([]);
  logoUrl = signal<string | null>(null);
  error = signal<string | null>(null);

  constructor(private competitionService: CompetitionService) {}

  ngOnInit(): void {
    // only one competition for now (Top 14): take the first one
    this.competitionService.getCompetitions().subscribe(list => {
      if (list.length > 0) {
        this.competition.set(list[0]);
        this.competitionService.getLogo(list[0].id)
          .subscribe(blob => this.logoUrl.set(URL.createObjectURL(blob)));
        this.competitionService.getStandings(list[0].id).subscribe({
          next: rows => this.rows.set(rows),
          error: err => this.error.set(errorMessage(err)),
        });
      }
    });
  }

  ngOnDestroy(): void {
    const url = this.logoUrl();
    if (url) {
      URL.revokeObjectURL(url);
    }
  }

  /**
   * The PDF needs the Authorization header, so a simple <a href> is not enough:
   * we download it with HttpClient (as a Blob), then make the browser save it.
   */
  downloadPdf(): void {
    const competition = this.competition();
    if (!competition) {
      return;
    }
    this.competitionService.getStandingsPdf(competition.id).subscribe(blob => {
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = 'standings.pdf';
      link.click();
      URL.revokeObjectURL(url);
    });
  }
}
