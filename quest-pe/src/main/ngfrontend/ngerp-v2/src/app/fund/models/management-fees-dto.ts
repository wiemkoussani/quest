import { ManagementFeesStatsByYearDto } from './management-fees-stats-per-year-dto';

export class ManagementFeesDto {
  investor: any;
  commitmentPercentage: number;
  totalCommitment: number;
  statsByYear: ManagementFeesStatsByYearDto[];

  constructor() {
    this.statsByYear = [];
  }
}
