export class PortfolioFilter {
  africinvestSector: any;
  countries: any[];
  endExitDate: Date;
  endInvestDate: Date;
  fund: any[];
  offices: any[];
  sector: any[];
  startExitDate: Date;
  startInvestDate: Date;

  constructor() {
    this.africinvestSector = [];
    this.countries = [];
    this.offices = [];
    this.sector = [];
    this.fund = [];
  }
}
