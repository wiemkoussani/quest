import { CompanyKeyDateParameter } from '../parameters/company-key-date-parameter';
import { Parameter } from '../utils/parameter';

export class AboutCompanyParameters {
  monitoringCategories: any[];
  financialSectors: any[];
  africinvestSectors: any[];
  OfficesInCharge: any[];
  countryHQ: any[];
  eandsCategories: any[];
  legalForms: any[];
  currencies: any[];
  companyKeyDate: CompanyKeyDateParameter[];
  committeeMembers: Parameter[] = [];
  businessModelType: Parameter[] = [];
  sectors: Parameter[] = [];
  companyTypes: Parameter[] = [];

  constructor() {
    this.monitoringCategories = [];
    this.financialSectors = [];
    this.africinvestSectors = [];
    this.OfficesInCharge = [];
    this.countryHQ = [];
    this.eandsCategories = [];
    this.legalForms = [];
    this.currencies = [];
    this.companyKeyDate = [];
  }
}
