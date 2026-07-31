import { MONTHS } from './time-sheet.config';
import { isNil } from 'lodash';
import { formatDate } from '@angular/common';

export class DailyTimeSheet {
  id: number;
  date: Date;
  month: string;
  year: number;
  dayOfTheWeek: string;
  collaborator: any;
  workLoadDistribution: any[] = [];
  total: number = 0;

  constructor(date?: Date, categories?) {
    if (!isNil(date) && !isNil(categories)) {
      this.date = date;
      this.month = MONTHS[date.getMonth()];
      this.year = date.getFullYear();
      this.dayOfTheWeek = formatDate(date, 'EEEE', 'en-FR');
      // date.toLocaleDateString('us-EN', { weekday: 'long' });
      categories
        .filter((cat) => cat.active == true)
        .map((cat) => this.workLoadDistribution.push({ category: cat, volume: 0 }));
    }
  }

  convert(dts) {
    this.id = dts.id;
    this.date = new Date(dts.date);
    this.month = dts.month;
    this.year = dts.year;
    this.dayOfTheWeek = dts.dayOfTheWeek;
    this.collaborator = dts.collaborator;
    this.workLoadDistribution = dts.workLoadDistributionDto;
  }
}
