import { isNil } from 'lodash';
import { WorkflowDefinition } from '../../config-history/models/workflow-definition';

export class DealSnapshot {
  id: number;
  status: string;
  companyName: string;
  countryHQ: string;
  currency: string;
  fundInvestmentSize: number;
  sector: string;
  businessDescription: string;
  companyDescription: string;
  soughtTransaction: string;
  dealName: string;
  confidential: boolean;
  workflowDefinition: any;
  currentStatus: string;
  investmentType: any;
  fundName: String;
  sectors: [];
  companyLogoId: number;
  companyId: number;
  constructor() {}

  convertToSnapshot(data: any) {
    this.id = data.id;
    this.companyName = !isNil(data.companyName) ? data.companyName.name : '';
    this.countryHQ = !isNil(data.countryHQ) ? data.countryHQ.name : '';
    this.currency = !isNil(data.currency) ? data.currency.name : null;
    this.fundInvestmentSize = data.fundInvestmentSize;
    this.businessDescription = data.businessDescription;
    this.soughtTransaction = data.soughtTransaction;
    this.sector = !isNil(data.sector) ? data.sector.value : null;
    this.dealName = data.dealName;
    this.confidential = data.confidential;
    this.workflowDefinition = data.workflowDefinition;
    this.currentStatus = data.currentStatus;
    this.investmentType = data.investmentType;
    let list = data.dealName.split('_');
    this.fundName = list[1];
    if (list[2] != null) {
      this.fundName += `_${list[2]}`;
    }
    this.companyDescription = data.companyDescription;
    this.sectors = data.sectors;
    this.companyLogoId = !isNil(data.companyName) ? data.companyName.companyLogoId : null;
    this.companyId = !isNil(data.companyName) ? data.companyName.id : null;
  }
}
