import { DealDetails } from '../pipeline/deal-details';
import { CompanyDetails } from '../pipeline/companyDetails';

export class TaskFormFields {
  dealDetails: DealDetails;
  companyDetails: CompanyDetails;
  constructor() {
    this.dealDetails = new DealDetails();
    this.companyDetails = new CompanyDetails();
  }
}
