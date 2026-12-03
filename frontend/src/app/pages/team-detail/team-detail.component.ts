import { Component, computed, Input, OnDestroy, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TeamService } from '../../services/team.service';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';
import { errorMessage } from '../../services/error-message';
import { Team } from '../../models/team';
import { Player } from '../../models/player';

/** Team page: logo, information, follow button and roster. */
@Component({
  selector: 'app-team-detail',
  imports: [RouterLink],
  templateUrl: './team-detail.component.html',
})
export class TeamDetailComponent implements OnInit, OnDestroy {
  @Input() id!: string;

  team = signal<Team | null>(null);
  players = signal<Player[]>([]);
  logoUrl = signal<string | null>(null);
  error = signal<string | null>(null);

  /** Recomputed automatically each time the user's favourites change. */
  isFavorite = computed(() =>
    this.auth.user()?.favoriteTeams.some(t => t.id === Number(this.id)) ?? false);

  constructor(private teamService: TeamService,
              private userService: UserService,
              protected auth: AuthService) {}

  ngOnInit(): void {
    const teamId = Number(this.id);
    this.teamService.getTeam(teamId).subscribe({
      next: team => this.team.set(team),
      error: err => this.error.set(errorMessage(err)),
    });
    this.teamService.getPlayers(teamId).subscribe(players => this.players.set(players));
    // the logo is a PNG protected by Basic Auth: load it as a Blob and give the <img> a local URL
    this.teamService.getLogo(teamId).subscribe(blob => this.logoUrl.set(URL.createObjectURL(blob)));
  }

  ngOnDestroy(): void {
    const url = this.logoUrl();
    if (url) {
      URL.revokeObjectURL(url);   // free the memory used by the image
    }
  }

  toggleFavorite(): void {
    const teamId = Number(this.id);
    const request = this.isFavorite() ? this.userService.unfollow(teamId) : this.userService.follow(teamId);
    request.subscribe({ error: err => this.error.set(errorMessage(err)) });
  }
}
