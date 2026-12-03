import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { API_URL } from '../api';
import { Match } from '../models/match';
import { User } from '../models/user';
import { AuthService } from './auth.service';

/** Favourite teams and "my matches" of the logged-in user. */
@Injectable({ providedIn: 'root' })
export class UserService {
  private readonly url = `${API_URL}/users/me`;

  constructor(private http: HttpClient, private auth: AuthService) {}

  getMyMatches(): Observable<Match[]> {
    return this.http.get<Match[]>(`${this.url}/matches`);
  }

  /** The backend returns the updated user: we store it so the whole app sees the new favourites. */
  follow(teamId: number): Observable<User> {
    return this.http.post<User>(`${this.url}/favorites/${teamId}`, null)
      .pipe(tap(user => this.auth.user.set(user)));
  }

  unfollow(teamId: number): Observable<User> {
    return this.http.delete<User>(`${this.url}/favorites/${teamId}`)
      .pipe(tap(user => this.auth.user.set(user)));
  }
}
