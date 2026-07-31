export class ImpactDataFilter {
  locations: any[];
  fund: any[];
  companies: any[];
  filterYearFrom: { label: number; value: number };
  filterYearTo: { label: number; value: number };
  firstYear: number;
  lastYear: number;

  constructor() {
    this.locations = [];
    this.companies = [];
    this.fund = [];
  }
}
