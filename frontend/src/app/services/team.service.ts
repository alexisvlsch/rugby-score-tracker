import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../api';
import { Team } from '../models/team';
import { Player } from '../models/player';

@Injectable({ providedIn: 'root' })
export class TeamService {
  private readonly url = `${API_URL}/teams`;

  constructor(private http: HttpClient) {}

  getTeams(): Observable<Team[]> {
    return this.http.get<Team[]>(this.url);
  }

  getTeam(id: number): Observable<Team> {
    return this.http.get<Team>(`${this.url}/${id}`);
  }

  getPlayers(teamId: number): Observable<Player[]> {
    return this.http.get<Player[]>(`${this.url}/${teamId}/players`);
  }

  /** The logo is a PNG, not JSON: we ask HttpClient for a Blob (binary data). */
  getLogo(teamId: number): Observable<Blob> {
    return this.http.get(`${this.url}/${teamId}/logo`, { responseType: 'blob' });
  }
}
