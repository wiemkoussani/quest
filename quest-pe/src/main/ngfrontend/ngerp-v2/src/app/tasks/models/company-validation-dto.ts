import { CompanyName } from 'src/app/esg/models/company-name';

export class CompanyValidationDto extends CompanyName {
  validated: boolean;

  constructor() {
    super();
    this.validated = true;
  }
}
