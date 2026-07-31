import { Deal } from 'src/app/pipeline/models/Deal';
import { DealNameDto } from 'src/app/pipeline/models/deal-name-dto';
import { PerformanceSimulationHistory } from './performance-simulation-history';

export class PortfolioHistory {
  id: number;
  deal: DealNameDto;
  forcedIndicators: boolean;
  simulationsHistory: PerformanceSimulationHistory[] = [];
}
