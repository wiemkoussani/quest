import { ReportSignature } from './report-signature';
import { ReportContact } from './report-contact';

export class NoticeReportConfig {
  id: number;
  opening: string;
  representation: string;
  signatures: ReportSignature[];
  contacts: ReportContact[];
  fund: any;

  constructor() {
    this.opening = '';
    this.representation = '';
    this.signatures = [];
    this.contacts = [];
  }
}
