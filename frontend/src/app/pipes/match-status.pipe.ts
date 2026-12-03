import { Pipe, PipeTransform } from '@angular/core';
import { MatchStatus } from '../models/match';

/** {{ match.status | matchStatus }} -> "Upcoming" or "Full time" */
@Pipe({ name: 'matchStatus' })
export class MatchStatusPipe implements PipeTransform {
  transform(status: MatchStatus): string {
    return status === 'FINISHED' ? 'Full time' : 'Upcoming';
  }
}
