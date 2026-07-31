import { Ranking } from './ranking.enum';

export class InstrumentTerm {
  id: number;
  instrumentClass: string;
  ranking: Ranking;
  nominalValue: string;
  comments: string;
}
