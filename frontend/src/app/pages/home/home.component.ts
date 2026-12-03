import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatchService } from '../../services/match.service';
import { CompetitionService } from '../../services/competition.service';
import { AuthService } from '../../services/auth.service';
import { Match } from '../../models/match';
import { StandingRow } from '../../models/competition';
import { MatchCardComponent } from '../../components/match-card/match-card.component';

/** Home page: the 6 most recent matches and the top 5 of the standings. */
@Component({
  selector: 'app-home',
  imports: [RouterLink, MatchCardComponent],
  templateUrl: './home.component.html',
})
export class HomeComponent implements OnInit {
  matches = signal<Match[]>([]);
  top5 = signal<StandingRow[]>([]);

  constructor(private matchService: MatchService,
              private competitionService: CompetitionService,
              protected auth: AuthService) {}

  ngOnInit(): void {
    this.matchService.getMatches(0, 6, 'kickoff,desc')
      .subscribe(page => this.matches.set(page.content));
    this.competitionService.getStandings(1)
      .subscribe(rows => this.top5.set(rows.slice(0, 5)));
  }
}
