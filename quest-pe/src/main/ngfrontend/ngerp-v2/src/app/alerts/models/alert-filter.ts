export class AlertFilter {
  endDate: Date;
  startDate: Date;
  types: any[];
  dealId: number;
  relatedTo: any[];

  constructor() {
    this.types = [];
    this.relatedTo = [];
  }
}
