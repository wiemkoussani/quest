import { isNil } from 'lodash';
import { noop } from 'rxjs';

export class InvestorFilter {
  categories: any[] = [];
  locations: any[] = [];
  status: any[] = [];
  ruleId: number;
  applyAccessRights: boolean;

  constructor(filterValue) {
    if (!isNil(filterValue)) {
      this.categories = filterValue.categories;
      this.locations = filterValue.locations;
      this.ruleId = filterValue.ruleId;
      this.applyAccessRights = filterValue.applyAccessRights;
      !isNil(filterValue.status)
        ? filterValue.status.map((status) => this.status.push(status.value))
        : noop();
    }
  }
}
