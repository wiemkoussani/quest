import { TitleCasePipe } from '@angular/common';

export class Period {
  private titleCasePipe: TitleCasePipe = new TitleCasePipe();
  periodOrDate: string;

  scenario: any;

  periodType: string;

  value: string;

  exactDate: any;

  year: number;

  identifier: String;

  constructor() {}

  convertEnumToTitleCase() {
    this.titleCasePipe.transform(this.periodOrDate.replace('_', ' '));
    this.titleCasePipe.transform(this.periodType.replace('_', ' '));
  }
}
