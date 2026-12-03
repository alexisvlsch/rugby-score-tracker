import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../api';
import { Competition, StandingRow } from '../models/competition';

@Injectable({ providedIn: 'root' })
export class CompetitionService {
  private readonly url = `${API_URL}/competitions`;

  constructor(private http: HttpClient) {}

  getCompetitions(): Observable<Competition[]> {
    return this.http.get<Competition[]>(this.url);
  }

  getStandings(competitionId: number): Observable<StandingRow[]> {
    return this.http.get<StandingRow[]>(`${this.url}/${competitionId}/standings`);
  }

  /** The PDF is binary data: we receive it as a Blob. */
  getStandingsPdf(competitionId: number): Observable<Blob> {
    return this.http.get(`${this.url}/${competitionId}/standings.pdf`, { responseType: 'blob' });
  }

  /** Competition logo (PNG) as a Blob. */
  getLogo(competitionId: number): Observable<Blob> {
    return this.http.get(`${this.url}/${competitionId}/logo`, { responseType: 'blob' });
  }
}
