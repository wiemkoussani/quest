import { ScenarioPeriod } from 'src/app/utils/models/scenario-period';

export class TemplateDataDto {
  id: number;
  submission: string;
  schema: string;
  templateName: string;
  templateInstanceId: number;
  scenarioPeriod: ScenarioPeriod;

  constructor() {}
}
