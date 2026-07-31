import { CompanyStatusConfig, TeamGroup } from 'models-lib';

export class DealCompanyParameters {
  financialSectorTypes: any[] = [];
  offices: any[] = [];
  AISectors: any[] = [];
  investmentTypes: any[];
  convertedInvestmentTypes: any[];
  investmentEntities: any[] = [];
  currencies: any[] = [];
  sourceTypes: any[] = [];
  countries: any[] = [];
  countryHQ: any[] = [];
  selectedInvestmentEntity: any;
  selectedCoInvestmentEntity: any[] = [];
  selectedSecondInvestmentEntity: any;
  teamGroupList: TeamGroup[] = [];
  companyStatuses: CompanyStatusConfig[] = [];
  sectors: any[] = [];

  constructor() {}
}
