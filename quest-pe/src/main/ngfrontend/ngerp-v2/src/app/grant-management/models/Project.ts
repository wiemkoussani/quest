import { Parameter, CompanyDetails } from 'models-lib';
import { Contact } from '../../contacts/models/contact';

export class Project {
  id: number;
  declarationDepositCertificateNumber: string;
  sector: Parameter;
  activity: Parameter;
  natureOfInvestment: Parameter;
  governorate: any;
  delegation: any;
  approvedInvestmentCost: number;
  occupationsNumber: number;
  grantAmount: number;
  activityStartDate: number;
  investmentProcessProgressPercentage: number;
  investmentProcessProgressPercentageCalculated: number;
  company: CompanyDetails;
  promoter: Contact;
}
