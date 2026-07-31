export class DealOverviewState {
  submitted: boolean;
  showWebsiteSection: boolean;
  invalidCountriesPer: boolean;
  invalidSectorsPer: boolean;
  isDuplicateName: boolean;
  isDuplicateShortName: boolean;
  hasAtLeastOneInstrumentFcy: boolean;
  indicatorSubmitted: boolean;

  constructor() {
    this.submitted = false;
    this.showWebsiteSection = false;
    this.invalidCountriesPer = false;
    this.invalidSectorsPer = false;
    this.isDuplicateName = false;
    this.hasAtLeastOneInstrumentFcy = false;
    this.indicatorSubmitted = false;
  }
}
