import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TeamService } from '../../services/team.service';
import { Team } from '../../models/team';

@Component({
  selector: 'app-team-list',
  imports: [RouterLink],
  templateUrl: './team-list.component.html',
})
export class TeamListComponent implements OnInit {
  teams = signal<Team[]>([]);

  constructor(private teamService: TeamService) {}

  ngOnInit(): void {
    this.teamService.getTeams().subscribe(teams => this.teams.set(teams));
  }
}
