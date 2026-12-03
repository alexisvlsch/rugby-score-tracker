import { ChangeDetectorRef, Component, Input, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatchService } from '../../services/match.service';
import { TeamService } from '../../services/team.service';
import { CompetitionService } from '../../services/competition.service';
import { errorMessage } from '../../services/error-message';
import { MatchRequest } from '../../models/match';
import { Team } from '../../models/team';
import { Competition } from '../../models/competition';

/**
 * ADMIN form, used for both routes:
 *  /admin/matches/new      -> create a match
 *  /admin/matches/:id/edit -> edit a match / enter its score
 */
@Component({
  selector: 'app-match-form',
  imports: [FormsModule, RouterLink],
  templateUrl: './match-form.component.html',
})
export class MatchFormComponent implements OnInit {
  /** Filled from the URL when editing, undefined when creating. */
  @Input() id?: string;

  teams = signal<Team[]>([]);
  competitions = signal<Competition[]>([]);
  error = signal<string | null>(null);

  // the object bound to the form fields with [(ngModel)]
  match: MatchRequest = {
    competitionId: 1, round: 1, kickoff: '', homeTeamId: null, awayTeamId: null,
    homeScore: null, awayScore: null, homeTries: null, awayTries: null, status: 'SCHEDULED',
  };

  constructor(private matchService: MatchService,
              private teamService: TeamService,
              private competitionService: CompetitionService,
              private router: Router,
              private cdr: ChangeDetectorRef) {}

  get isEdit(): boolean {
    return this.id !== undefined;
  }

  ngOnInit(): void {
    this.teamService.getTeams().subscribe(teams => this.teams.set(teams));
    this.competitionService.getCompetitions().subscribe(c => this.competitions.set(c));

    if (this.isEdit) {
      this.matchService.getMatch(Number(this.id)).subscribe(m => {
        this.match = {
          competitionId: m.competitionId, round: m.round,
          kickoff: m.kickoff.substring(0, 16),   // "2026-09-05T21:05:00" -> "2026-09-05T21:05" for the input
          homeTeamId: m.homeTeamId, awayTeamId: m.awayTeamId,
          homeScore: m.homeScore, awayScore: m.awayScore,
          homeTries: m.homeTries, awayTries: m.awayTries, status: m.status,
        };
        // "match" is a plain object, not a signal: tell Angular to refresh the form
        this.cdr.markForCheck();
      });
    }
  }

  onSubmit(): void {
    this.error.set(null);
    // same rule as the backend, checked here for an immediate message
    if (this.match.homeTeamId === this.match.awayTeamId) {
      this.error.set('Home team and away team must be different');
      return;
    }
    const request = this.isEdit
      ? this.matchService.update(Number(this.id), this.match)
      : this.matchService.create(this.match);

    request.subscribe({
      next: saved => this.router.navigate(['/matches', saved.id]),
      error: err => this.error.set(errorMessage(err)),   // e.g. 400 from the backend validation
    });
  }
}
