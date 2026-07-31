import { Office } from 'models-lib';

export class CompanySummaryFilter {
  countries: any[] = [];
  offices: Office[] = [];
  linkedTo: any[] = [];
  typeList: any[] = [];

  constructor(filterValue) {
    if (filterValue !== null) {
      this.countries = filterValue.locations;
      this.typeList = filterValue.types;
      this.offices = filterValue.offices;
      this.linkedTo = filterValue.linkedTo;
    }
  }
}
