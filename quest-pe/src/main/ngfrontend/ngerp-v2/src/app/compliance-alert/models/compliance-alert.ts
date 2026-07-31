import { ComplianceEntityField, Rule } from 'models-lib';

export class ComplianceAlert {
  constructor() {
    this.active = true;
    this.description = '';
    this.monitoringTargetingType = 'EXCLUDE';
    this.checkFrequencyUnit = 'MINUTE';
    this.reminderFrequencyUnit = 'MINUTE';
    this.alertSeverity = 'MINOR';
    this.notificationStartTime = 0;
    this.notificationEndTime = 0;
  }
  id: number;
  name: string;
  description: string;
  active: boolean;

  monitoringTargetingType: string;
  monitoringTargets: any[];

  alertSeverity: string;
  rule: Rule;

  assignees: any[];
  alertRoles: ComplianceEntityField[];
  notificationChannels: string[];
  notificationStartTime: number;
  notificationEndTime: number;
  checkFrequency: number;
  checkFrequencyUnit: String;
  reminderFrequency: number;
  reminderFrequencyUnit: String;
}
