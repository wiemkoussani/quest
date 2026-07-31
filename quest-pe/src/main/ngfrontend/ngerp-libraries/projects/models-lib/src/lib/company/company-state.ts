export class CompanyState {
  submitted: boolean;
  showWebsiteSection: boolean;
  isDuplicatedName: boolean;
  isDuplicatedCompanyName: boolean;
  isDuplicatedShortName: boolean;
  displayType: boolean;
  displayProceedToDealBtn: boolean;
  disabledCategory: boolean;

  constructor() {
    this.submitted = false;
    this.showWebsiteSection = false;
    this.isDuplicatedName = false;
    this.isDuplicatedCompanyName = false;
    this.isDuplicatedShortName = false;
  }
}
