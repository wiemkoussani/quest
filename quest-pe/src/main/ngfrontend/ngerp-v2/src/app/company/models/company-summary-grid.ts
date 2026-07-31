import { Address, UserManagement, AfricinvestEntity, Parameter } from 'models-lib';

export class CompanySummaryGrid {
  id: number;
  category: string;
  name: string;
  shortName: string;
  fullAddress: Address = new Address();
  companyType: Parameter;
  relatedInvestor: AfricinvestEntity;
  companyOwners: UserManagement[];
}
