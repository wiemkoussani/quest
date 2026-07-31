import { DAYS_OF_THE_WEEK, MONTHS } from './time-sheet.config';
import { isNil } from 'lodash';

export class MonthlyTimeSheet {
  id: number;
  month: string;
  year: number;
  collaborator: any;
  workLoadDistribution: any[] = [];

  constructor(date?: Date, workLoadCategories?: any[]) {
    if (!isNil(date) && !isNil(workLoadCategories)) {
      this.month = MONTHS[date.getMonth()];
      this.year = date.getFullYear();
      workLoadCategories
        .filter((cat) => cat.active == true)
        .map((cat) =>
          this.workLoadDistribution.push({
            category: cat,
            volume: 0,
          }),
        );
    }
  }

  convert(mts) {
    this.id = mts.id;
    this.month = mts.month;
    this.year = mts.year;
    this.collaborator = mts.collaborator;
    this.workLoadDistribution = mts.workLoadDistributionDto;
  }
}
