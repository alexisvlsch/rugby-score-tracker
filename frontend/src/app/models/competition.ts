export interface Competition {
  id: number;
  name: string;
  season: string;
  bonusRule: 'LNR' | 'WORLD_RUGBY';
}

export interface StandingRow {
  rank: number;
  teamId: number;
  team: string;
  played: number;
  won: number;
  drawn: number;
  lost: number;
  pointsFor: number;
  pointsAgainst: number;
  pointsDifference: number;
  bonusPoints: number;
  points: number;
}
