# Rugby Score Tracker - Angular frontend

Angular 22 single-page application for the Rugby Score Tracker API (Spring Boot backend at the root of this repository).

## Run

Prerequisites: Node.js 22+, and the backend running on http://localhost:8080 (see the main README).

```bash
cd frontend
npm install
npx ng serve      # http://localhost:4200
```

Demo accounts: `admin` / `admin123` (ADMIN), `user` / `user123` (USER).

## Structure

```
src/app
├── app.ts / app.html        navigation bar + <router-outlet>
├── app.routes.ts            pages, guards, lazy-loaded admin form
├── app.config.ts            router, HttpClient + interceptor, session restore at start-up
├── api.ts                   backend URL
├── models/                  TypeScript interfaces matching the backend DTOs
├── services/                HTTP services, AuthService, interceptor, guards
├── pipes/                   matchStatus pipe (SCHEDULED -> "Upcoming")
├── components/match-card    reusable match card (@Input)
└── pages/                   one folder per page
```

## How it works

- **Login (HTTP Basic):** `AuthService` stores `username:password` in Base64 in `sessionStorage` and calls `GET /api/auth/me` to check the credentials and get the role.
- **Interceptor:** adds the `Authorization: Basic ...` header to every request; on `401` it logs out and goes to `/login`.
- **Guards:** `authGuard` (logged in) and `adminGuard` (ADMIN only). They only hide pages: the backend checks the roles again.
- **Signals** hold the data shown by each page (`signal`, `computed`), template-driven forms use `[(ngModel)]`.
- **Binary resources:** the standings PDF and the team logo are downloaded with `HttpClient` as a `Blob` (they need the Authorization header).

| Route | Page | Access |
| --- | --- | --- |
| `/login`, `/register` | Login / sign-up | public |
| `/` | Latest matches + top 5 | logged in |
| `/matches` | Paginated, sortable match list (admin: edit / delete) | logged in |
| `/matches/:id` | Match detail | logged in |
| `/standings` | Standings + PDF download | logged in |
| `/teams`, `/teams/:id` | Teams, roster, follow button | logged in |
| `/my-matches` | Matches of my favourite teams | logged in |
| `/admin/matches/new`, `/admin/matches/:id/edit` | Match form (score entry) | ADMIN |
