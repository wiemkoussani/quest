import { Address } from '../crm-contact/Address';
import { Investor } from '../investors/Investor';
import { UserManagement } from '../user-management/user-management';
import { AfricinvestEntity } from '../utils/africinvest-entity';
import { Parameter } from '../utils/parameter';
import { SubmittedForm } from '../custom-form/SubmittedForm';

export class CompanySummary {
  id: number;
  category: string;
  name: string;
  shortName: string;
  fullAddress: Address = new Address();
  website: string;
  companyType: Parameter;
  relatedDeal: any;
  relatedInvestor: Investor;
  companyOwners: UserManagement[];
  phone: string;
  tags: any[] = [];
  contacts: AfricinvestEntity[] = [];
  submittedForm: SubmittedForm;
  office: any;
  uniqueIdentifier: string;
}
