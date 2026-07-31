import { AlertStateEnum } from './alert-state.enum';
import { AlertStatusEnum } from './alert-status.enum';
import { GenericAlertTypeEnum } from './generic-alert-type.enum';
import { SpecificAlertTypeEnum } from './specific-alert-type.enum';

export class AlertNotification {
  id: number;
  subject: string;
  description: string;
  creationDate: Date;
  dueDate: Date;
  alertType: SpecificAlertTypeEnum;
  status: AlertStatusEnum;
  state: AlertStateEnum;
  genericType: GenericAlertTypeEnum;

  constructor() {}
}
