import { computed, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { catchError, Observable, of, tap, throwError } from 'rxjs';
import { API_URL } from '../api';
import { User } from '../models/user';

/**
 * Login state of the application.
 * HTTP Basic: we keep "username:password" encoded in Base64 and the interceptor
 * adds it to every request. sessionStorage keeps it when the page is reloaded
 * and forgets it when the browser tab is closed.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly TOKEN_KEY = 'rugby-basic-auth';

  /** The logged-in user (null when nobody is logged in). */
  readonly user = signal<User | null>(null);
  readonly isLoggedIn = computed(() => this.user() !== null);
  readonly isAdmin = computed(() => this.user()?.role === 'ADMIN');

  constructor(private http: HttpClient, private router: Router) {}

  get token(): string | null {
    return sessionStorage.getItem(this.TOKEN_KEY);
  }

  /** Stores the credentials, then asks the backend who we are: a 401 means wrong credentials. */
  login(username: string, password: string): Observable<User> {
    sessionStorage.setItem(this.TOKEN_KEY, btoa(`${username}:${password}`));
    return this.http.get<User>(`${API_URL}/auth/me`).pipe(
      tap(user => this.user.set(user)),
      catchError(err => {
        this.logout(false);
        return throwError(() => err);
      })
    );
  }

  register(username: string, password: string): Observable<User> {
    return this.http.post<User>(`${API_URL}/auth/register`, { username, password });
  }

  logout(redirect = true): void {
    sessionStorage.removeItem(this.TOKEN_KEY);
    this.user.set(null);
    if (redirect) {
      this.router.navigate(['/login']);
    }
  }

  /** Called once at start-up (app.config.ts): if credentials are stored, reload the user. */
  restoreSession(): Observable<unknown> {
    if (!this.token) {
      return of(null);
    }
    return this.http.get<User>(`${API_URL}/auth/me`).pipe(
      tap(user => this.user.set(user)),
      catchError(() => {
        this.logout(false);
        return of(null);
      })
    );
  }
}
