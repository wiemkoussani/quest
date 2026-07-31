import { PortfolioFilter } from './portfolio-filter';

export class PortfolioExportParamDto {
  date: Date;
  fcy: number;
  filter: PortfolioFilter;

  constructor() {}
}
