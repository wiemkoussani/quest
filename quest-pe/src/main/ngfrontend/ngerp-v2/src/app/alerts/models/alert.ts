import { Parameter, FundName } from 'models-lib';
import { CompanyName } from '../../esg/models/company-name';

export class Alert {
  id: number;
  company: CompanyName;
  description: Text;
  fund: FundName;
  reminderBefore: number;
  startDate: Date;
  endDate: Date;
  type: Parameter;
  reminderDateChanged: boolean;
  relatedTo: any[];
  assignees: any[];
  permissionLevel: number;

  constructor() {
    this.reminderDateChanged = true;
    this.relatedTo = [];
    this.assignees = [];
  }
}
