import { Status } from '../status/status';
import { CompanyDynamicStatusEnum } from '../status/company-dynamic-status-enum.enum';
import { CompanyStatusEnum } from '../esg/company-status-enum.enum';

export class CompanyStatusConfig {
  id: number;
  companyStatus: any;
  dealCardinality: any;
  stagedStatuses: Status[];
  statusTypes: CompanyStatusEnum[];
  priority: number;
  constructor() {
    this.id = null;
    this.dealCardinality = null;
    this.stagedStatuses = [];
  }
}
