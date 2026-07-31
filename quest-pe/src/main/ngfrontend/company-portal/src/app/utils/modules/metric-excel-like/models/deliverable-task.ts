import { Template } from './template';

import { ScenarioPeriod } from './scenario-period';

export class DeliverableTask {
  id: number;
  name: string;
  scenarioPeriods: ScenarioPeriod[];
  periodically: boolean;
  disabled: boolean;
  periodicity: string;
  templateList: Template[];
  beforeValidators: any[];
  afterValidators: any[];
  sentToUsers: any[];
  sentToCompanies: any[];
  includedCompanies: any[];
  excludedCompanies: any[];
  includedUsers: any[];
  excludedUsers: any[];
  includedUsersAfterSending: any;
  includedUsersBeforeSending: any;

  categories: any[];
  periodic: boolean; //used in front-end only

  constructor() {
    this.periodically = false;
    this.disabled = false;
    this.beforeValidators = [];
    this.afterValidators = [];
    this.sentToUsers = [];
    this.sentToCompanies = [];
    this.periodic = false;
    this.scenarioPeriods = [];
  }
}
