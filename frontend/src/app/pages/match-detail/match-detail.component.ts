import { Component, Input, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { MatchService } from '../../services/match.service';
import { AuthService } from '../../services/auth.service';
import { errorMessage } from '../../services/error-message';
import { Match } from '../../models/match';
import { MatchStatusPipe } from '../../pipes/match-status.pipe';

@Component({
  selector: 'app-match-detail',
  imports: [DatePipe, RouterLink, MatchStatusPipe],
  templateUrl: './match-detail.component.html',
})
export class MatchDetailComponent implements OnInit {
  /** Filled from the URL /matches/:id (withComponentInputBinding in app.config.ts). */
  @Input() id!: string;

  match = signal<Match | null>(null);
  error = signal<string | null>(null);

  constructor(private matchService: MatchService, protected auth: AuthService, private router: Router) {}

  ngOnInit(): void {
    this.matchService.getMatch(Number(this.id)).subscribe({
      next: match => this.match.set(match),
      error: err => this.error.set(errorMessage(err)),
    });
  }

  delete(match: Match): void {
    if (confirm(`Delete ${match.homeTeam} vs ${match.awayTeam}?`)) {
      this.matchService.delete(match.id).subscribe(() => this.router.navigate(['/matches']));
    }
  }
}
