import { isNil } from 'lodash';

export class AnnualTimeSheet {
  id: number;
  year: number;
  collaborator: any;
  workLoadDistribution: any[] = [];

  constructor(date?: Date, workLoadCategories?: any[]) {
    if (!isNil(date) && !isNil(workLoadCategories)) {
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
    this.year = mts.year;
    this.collaborator = mts.collaborator;
    this.workLoadDistribution = mts.workLoadDistributionDto;
  }
}
