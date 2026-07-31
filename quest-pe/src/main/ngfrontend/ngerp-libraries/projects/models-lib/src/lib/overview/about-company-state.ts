export class AboutCompanyState {
  submitted: boolean;
  showWebsiteSection: boolean;
  validCountriesPer: boolean;
  validSectorsPer: boolean;
  isDuplicateName: boolean;
  isDuplicatedCompanyName: boolean;
  isDuplicatedShortName: boolean;

  constructor() {
    this.submitted = false;
    this.showWebsiteSection = false;
    this.validCountriesPer = true;
    this.validSectorsPer = true;
    this.isDuplicateName = false;
  }
}
