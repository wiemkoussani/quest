import { ScenarioPeriod } from 'src/app/utils/models/scenario-period';

export class DeliverableTask {
  id: number;
  name: string;
  catalog: string;
  period: string;
  creationDate: Date;
  validationType: string;
  archived: Boolean;
  scenarioPeriod: ScenarioPeriod;
  companyValidator: any;

  constructor() {}
}
