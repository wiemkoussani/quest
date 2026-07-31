export class ChecklistParameters {
  activity: any[];
  companyName: string;
  country: any;
  dropboxLink: string;
  constructor() {
    this.activity = [];
    this.country = { name: '' };
  }
}
