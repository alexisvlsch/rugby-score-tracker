import { Component, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatchService } from '../../services/match.service';
import { AuthService } from '../../services/auth.service';
import { errorMessage } from '../../services/error-message';
import { Match } from '../../models/match';
import { Page } from '../../models/page';
import { MatchStatusPipe } from '../../pipes/match-status.pipe';

/** Paginated list of matches: uses the page, limit, sort and round parameters of the API. */
@Component({
  selector: 'app-match-list',
  imports: [DatePipe, FormsModule, RouterLink, MatchStatusPipe],
  templateUrl: './match-list.component.html',
})
export class MatchListComponent implements OnInit {
  page = signal<Page<Match> | null>(null);
  error = signal<string | null>(null);

  // filters bound to the form with ngModel
  pageNumber = 0;
  limit = 5;
  sort = 'kickoff,desc';
  round: number | null = null;

  constructor(private matchService: MatchService, protected auth: AuthService) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.matchService.getMatches(this.pageNumber, this.limit, this.sort, this.round).subscribe({
      next: page => this.page.set(page),
      error: err => this.error.set(errorMessage(err)),
    });
  }

  /** A filter changed: go back to the first page. */
  applyFilters(): void {
    this.pageNumber = 0;
    this.load();
  }

  goToPage(n: number): void {
    this.pageNumber = n;
    this.load();
  }

  delete(match: Match): void {
    if (!confirm(`Delete ${match.homeTeam} vs ${match.awayTeam}?`)) {
      return;
    }
    this.matchService.delete(match.id).subscribe({
      next: () => this.load(),
      error: err => this.error.set(errorMessage(err)),
    });
  }
}
