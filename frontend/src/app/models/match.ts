export type MatchStatus = 'SCHEDULED' | 'FINISHED';

/** A match as returned by the API (MatchDto in Spring). */
export interface Match {
  id: number;
  competitionId: number;
  competition: string;
  round: number;
  kickoff: string;
  homeTeamId: number;
  homeTeam: string;
  awayTeamId: number;
  awayTeam: string;
  homeScore: number | null;
  awayScore: number | null;
  homeTries: number | null;
  awayTries: number | null;
  status: MatchStatus;
}

/** Body sent to POST / PUT /api/matches (MatchRequest in Spring). */
export interface MatchRequest {
  competitionId: number | null;
  round: number | null;
  kickoff: string;
  homeTeamId: number | null;
  awayTeamId: number | null;
  homeScore: number | null;
  awayScore: number | null;
  homeTries: number | null;
  awayTries: number | null;
  status: MatchStatus;
}
