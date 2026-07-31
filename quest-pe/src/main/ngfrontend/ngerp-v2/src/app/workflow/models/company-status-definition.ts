import { CompanyStatusConfig, CompanyDynamicStatusEnum } from 'models-lib';

export class CompanyStatusDefinition {
  id: number;
  creationDate: Date;
  companyStatusConfigList: CompanyStatusConfig[] = [];
  defaultStatus: any;
  constructor() {
    this.id = null;
    this.creationDate = null;
  }
}
