import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../api';
import { Match, MatchRequest } from '../models/match';
import { Page } from '../models/page';

@Injectable({ providedIn: 'root' })
export class MatchService {
  private readonly url = `${API_URL}/matches`;

  constructor(private http: HttpClient) {}

  /** GET /api/matches?page=0&limit=10&sort=kickoff,desc&round=1 */
  getMatches(page: number, limit: number, sort: string, round?: number | null): Observable<Page<Match>> {
    let params = new HttpParams().set('page', page).set('limit', limit).set('sort', sort);
    if (round) {
      params = params.set('round', round);
    }
    return this.http.get<Page<Match>>(this.url, { params });
  }

  getMatch(id: number): Observable<Match> {
    return this.http.get<Match>(`${this.url}/${id}`);
  }

  create(match: MatchRequest): Observable<Match> {
    return this.http.post<Match>(this.url, match);
  }

  update(id: number, match: MatchRequest): Observable<Match> {
    return this.http.put<Match>(`${this.url}/${id}`, match);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
