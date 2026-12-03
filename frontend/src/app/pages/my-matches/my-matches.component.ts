import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';
import { Match } from '../../models/match';
import { MatchCardComponent } from '../../components/match-card/match-card.component';

@Component({
  selector: 'app-my-matches',
  imports: [RouterLink, MatchCardComponent],
  templateUrl: './my-matches.component.html',
})
export class MyMatchesComponent implements OnInit {
  matches = signal<Match[]>([]);

  constructor(private userService: UserService, protected auth: AuthService) {}

  ngOnInit(): void {
    this.userService.getMyMatches().subscribe(matches => this.matches.set(matches));
  }
}
