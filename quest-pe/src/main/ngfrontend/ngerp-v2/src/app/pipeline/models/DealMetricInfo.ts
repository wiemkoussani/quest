export class DealMetricInfo {
  isFCY: boolean;

  isSecondFCY: boolean;

  dealCurrency: any;

  firstFundCurrency: any;

  secondFundCurrency: any;

  companyClosingDate: any;

  companyClosingDateDisabled: any;

  companyCurrency: any;

  constructor() {
    this.isFCY = false;
    this.companyClosingDateDisabled = this.companyClosingDateDisabled ?? false;
  }
}
