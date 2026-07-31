import { ScenarioPeriod } from 'src/app/deliverables/models/scenario-period';

export class DeliverableTask {
  id: number;
  name: string;
  catalog: string;
  period: string;
  sentDate: Date;
  validationType: string;
  archived: Boolean;
  scenarioPeriod: ScenarioPeriod;
  companyValidator: any;
  taskInstanceValidationRequestId: number;
  constructor() {}
}
