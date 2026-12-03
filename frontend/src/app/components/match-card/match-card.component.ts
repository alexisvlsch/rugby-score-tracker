import { Component, Input } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Match } from '../../models/match';
import { MatchStatusPipe } from '../../pipes/match-status.pipe';

/** Reusable card showing one match. Used on the home page and on "my matches". */
@Component({
  selector: 'app-match-card',
  imports: [DatePipe, RouterLink, MatchStatusPipe],
  templateUrl: './match-card.component.html',
})
export class MatchCardComponent {
  @Input({ required: true }) match!: Match;
}
