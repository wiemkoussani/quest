import { CompanyKeyDateParameter } from 'models-lib';
import { OtherParameter } from 'src/app/parameters/models/other-parameter';

export class OverviewParameters {
  monitoringCategories: any[];
  financialSectors: any[];
  africinvestSectors: any[];
  OfficesInCharge: any[];
  countryHQ: any[];
  eandsCategories: any[];
  legalForms: any[];
  currencies: any[];
  investmentEntities: any[];
  sourceTypes: any[];
  users: any[];
  subStatus: any[];
  hotDeal: any[];
  dealQualities: any[];
  operationTypes: any[];
  spvs: any[];
  businessModelType: any[];
  icApprovalInstrumentTypes: any[];
  companyKeyDate: CompanyKeyDateParameter[];
  committeeMembers: any[];
  companyProfileParams: OtherParameter[];
  dealInfoParams: OtherParameter[];
  committeeMember: any[];
  investmentRange: any[];
  cashInOutParams: any[];

  sectors: any[];
  investmentTypes: any[];
  investmentTypesEkuity: any[];
  defaultCurrency: any;
  constructor() {
    this.monitoringCategories = [];
    this.financialSectors = [];
    this.africinvestSectors = [];
    this.OfficesInCharge = [];
    this.countryHQ = [];
    this.eandsCategories = [];
    this.legalForms = [];
    this.investmentEntities = [];
    this.currencies = [];
    this.sourceTypes = [];
    this.users = [];
    this.subStatus = [];
    this.hotDeal = [];
    this.dealQualities = [];
    this.operationTypes = [];
    this.spvs = [];
    this.businessModelType = [];
    this.icApprovalInstrumentTypes = [];
    this.sectors = [];
    this.investmentTypes = [];
    this.investmentTypesEkuity = [];
    this.companyKeyDate = [];
    this.committeeMembers = [];
    this.companyProfileParams = [];
    this.dealInfoParams = [];
    this.cashInOutParams = [];
    this.committeeMember = [];
    this.investmentRange = [];
  }
}
