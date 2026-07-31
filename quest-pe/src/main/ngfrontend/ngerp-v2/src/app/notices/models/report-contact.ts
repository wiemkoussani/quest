import { ContactInfo } from 'models-lib';

export class ReportContact {
  fullName: string;
  emails: String;
  phoneNumbers: String;
  emailsInfo: ContactInfo[];
  phoneNumbersInfo: ContactInfo[];
  constructor() {
    this.emailsInfo = [];
    this.phoneNumbersInfo = [];
  }
}
