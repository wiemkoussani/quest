export class InvestorVehicleFilter {
  types: any[] = [];
  locations: any[] = [];
  parentInvestors: any[] = [];
  ruleId: number;
  applyAccessRights: boolean;

  constructor(filterValue) {
    if (filterValue) {
      this.types = filterValue.types;
      this.locations = filterValue.locations;
      this.parentInvestors = filterValue.parentInvestors;
      this.ruleId = filterValue.ruleId;
      this.applyAccessRights = filterValue.applyAccessRights;
    }
  }
}
