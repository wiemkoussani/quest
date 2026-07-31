export class PositionCalculationFilter {
  dealId: number;
  date: Date;
  instrumentIds: any[];
  instrumentTypes: any[];

  constructor() {
    this.instrumentIds = [];
    this.instrumentTypes = [];
  }
}
