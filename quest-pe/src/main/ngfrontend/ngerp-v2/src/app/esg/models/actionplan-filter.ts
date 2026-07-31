import { isNil } from 'lodash';

export class ActionPlanFilter {
  companies: number[];
  completionIndicatorList: number[];
  countries: number[];
  funds: number[];
  severityList: number[];
  dealId: number;
  planCategoryEnumType: string[];
  actionPlanCategories: number[];
  readOnly: boolean;
  revisionId: number;
  companyId: number;

  constructor() {
    this.companies = [];
    this.completionIndicatorList = [];
    this.funds = [];
    this.severityList = [];
    this.countries = [];
    this.planCategoryEnumType = [];
    this.actionPlanCategories = [];
  }

  convertFormToFilter(formValue) {
    if (!isNil(formValue.companies)) {
      formValue.companies.map((country) => {
        this.companies.push(country.id);
      });
    }
    if (!isNil(formValue.funds)) {
      formValue.funds.map((fund) => {
        this.funds.push(fund.id);
      });
    }
    if (!isNil(formValue.severity)) {
      this.severityList.push(formValue.severity.id);
    }
    if (!isNil(formValue.completionIndicator)) {
      this.completionIndicatorList.push(formValue.completionIndicator.id);
    }
    if (!isNil(formValue.actionPlanCategories)) {
      this.actionPlanCategories.push(formValue.actionPlanCategories.id);
    }
    if (!isNil(formValue.countries)) {
      formValue.countries.map((country) => {
        this.countries.push(country.id);
      });
    }
  }
}
