import { Template } from './template';
import { UserProfile } from '../../profile/models/user';
import { Company } from '../../profile/models/company';
import { ScenarioPeriod } from './scenario-period';
import { AfricinvestEntity } from 'models-lib';

export class DeliverableTask {
  id: number;
  name: string;
  scenarioPeriods: ScenarioPeriod[];
  periodically: boolean;
  disabled: boolean;
  periodicity: string;
  templateList: Template[];
  beforeValidators: UserProfile[];
  afterValidators: UserProfile[];
  sentToUsers: UserProfile[];
  sentToCompanies: Company[];
  includedCompanies: AfricinvestEntity[];
  excludedCompanies: AfricinvestEntity[];
  includedUsers: AfricinvestEntity[];
  excludedUsers: AfricinvestEntity[];
  includedUsersAfterSending: AfricinvestEntity[];
  includedUsersBeforeSending: AfricinvestEntity[];
  templateSelectionStrategy: 'Manually' | 'AutoSelect' = 'Manually';
  preSendingResponsiblesChecked: boolean = false;
  validationResponsiblesChecked: boolean = true;

  categoryList: any[];
  periodic: boolean; //used in front-end only

  constructor() {
    this.periodically = true;
    this.disabled = false;
    this.beforeValidators = [];
    this.afterValidators = [];
    this.sentToUsers = [];
    this.sentToCompanies = [];
    this.periodic = false;
    this.scenarioPeriods = [];
    this.templateList = [];
    this.categoryList = [];
    this.includedCompanies = [];
    this.includedUsers = [];
  }
}
