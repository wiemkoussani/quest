export class CompanyProfileState {
  submitted: boolean;
  showWebsiteSection: boolean;
  validCountriesPer: boolean;
  validSectorsPer: boolean;
  isDuplicateName: boolean;
  isDuplicateShortName: boolean;

  constructor() {
    this.submitted = false;
    this.showWebsiteSection = false;
    this.validCountriesPer = true;
    this.validSectorsPer = true;
    this.isDuplicateName = false;
  }
}
