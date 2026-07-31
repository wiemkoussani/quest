import { ScenarioPeriod } from './scenario-period';

export class MetricTemplateInstance {
  id: number;

  category: string;

  company: any;

  period: ScenarioPeriod = new ScenarioPeriod();

  templateInstanceId: number;

  templateData: string;

  templateDto: any;

  document: any;

  convertFormToMetric(formValue) {
    this.category = formValue.category;
    this.company = formValue.company;
    this.templateDto = formValue.templateDto;
    this.templateInstanceId = formValue.templateInstanceId;
    this.templateData = formValue.templateInstanceData;
    this.templateDto = formValue.templateDto;
  }

  constructor() {
    this.document = [];
  }
}
