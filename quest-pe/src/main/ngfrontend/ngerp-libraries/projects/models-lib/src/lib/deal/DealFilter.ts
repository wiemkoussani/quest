export class DealFilter {
  dealTemperature: any[] = [];
  funds: any[] = [];
  africinvestSector: any[] = [];
  locations: any[] = [];
  officeInCharge: any[] = [];
  sector: any[] = [];
  status: any[] = [];
  ruleId: number;
  applyAccessRights: boolean;

  constructor() {}

  convertFormToFilter(formValue: any) {
    this.ruleId = formValue.ruleId;
    this.applyAccessRights = formValue.applyAccessRights;

    formValue.sector.map((sector) => {
      this.sector.push(sector.id);
    });
    formValue.locations.map((country) => {
      this.locations.push(country.id);
    });
    formValue.funds.map((fund) => {
      this.funds.push(fund.id);
    });
    formValue.status.map((ds) => {
      this.status.push(ds.label);
    });
    formValue.officeInCharge.map((o) => {
      this.officeInCharge.push(o.id);
    });
    formValue.dealTemperature.map((dt) => {
      this.dealTemperature.push(dt.id);
    });
    formValue.africinvestSector.map((sector) => this.africinvestSector.push(sector.id));
  }
}
