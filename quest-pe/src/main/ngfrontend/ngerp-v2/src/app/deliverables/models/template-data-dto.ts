import { ScenarioPeriod } from './scenario-period';

export class TemplateDataDto {
  id: number;
  submission: string;
  schema: string;
  templateName: string;
  templateInstanceId: number;
  scenarioPeriod: ScenarioPeriod;

  constructor() {}
}
