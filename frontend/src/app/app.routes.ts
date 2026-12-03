import { Routes } from '@angular/router';
import { adminGuard, authGuard } from './services/auth.guards';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
import { HomeComponent } from './pages/home/home.component';
import { MatchListComponent } from './pages/match-list/match-list.component';
import { MatchDetailComponent } from './pages/match-detail/match-detail.component';
import { StandingsComponent } from './pages/standings/standings.component';
import { TeamListComponent } from './pages/team-list/team-list.component';
import { TeamDetailComponent } from './pages/team-detail/team-detail.component';
import { MyMatchesComponent } from './pages/my-matches/my-matches.component';

export const routes: Routes = [
  // public
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  // logged-in users (USER or ADMIN)
  { path: '', component: HomeComponent, canActivate: [authGuard] },
  { path: 'matches', component: MatchListComponent, canActivate: [authGuard] },
  { path: 'matches/:id', component: MatchDetailComponent, canActivate: [authGuard] },
  { path: 'standings', component: StandingsComponent, canActivate: [authGuard] },
  { path: 'teams', component: TeamListComponent, canActivate: [authGuard] },
  { path: 'teams/:id', component: TeamDetailComponent, canActivate: [authGuard] },
  { path: 'my-matches', component: MyMatchesComponent, canActivate: [authGuard] },

  // ADMIN only, lazy-loaded: the form's code is downloaded only when an admin opens it
  {
    path: 'admin/matches/new',
    canActivate: [authGuard, adminGuard],
    loadComponent: () => import('./pages/match-form/match-form.component').then(m => m.MatchFormComponent),
  },
  {
    path: 'admin/matches/:id/edit',
    canActivate: [authGuard, adminGuard],
    loadComponent: () => import('./pages/match-form/match-form.component').then(m => m.MatchFormComponent),
  },

  // unknown URL -> home
  { path: '**', redirectTo: '' },
];
