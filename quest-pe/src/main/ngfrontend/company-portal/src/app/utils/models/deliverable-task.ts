import { ScenarioPeriod } from './scenario-period';

export class DeliverableTask {
  id: number;
  name: string;
  category: string;
  period: string;
  immediately: Boolean;
  disabled: Boolean;
  scenarioPeriod: ScenarioPeriod;
  template: any;
  beforeValidators: any[];
  afterValidators: any[];
  sentToUsers: any[];
  sentToCompanies: any[];
  includedCompanies: any[];
  excludedCompanies: any[];
  includedUsers: any[];
  excludedUsers: any[];
  periodic: boolean; //used in front-end only

  constructor() {
    this.immediately = false;
    this.disabled = false;
    this.beforeValidators = [];
    this.afterValidators = [];
    this.sentToUsers = [];
    this.sentToCompanies = [];
    this.periodic = false;
  }
}
