import { CompanyName } from 'src/app/esg/models/company-name';

export class CompanyCustomIndicator {
  id: number;
  creationDate: Date;
  label: string;
  value: number;
  company: CompanyName;
  section: string;

  constructor() {}
}
