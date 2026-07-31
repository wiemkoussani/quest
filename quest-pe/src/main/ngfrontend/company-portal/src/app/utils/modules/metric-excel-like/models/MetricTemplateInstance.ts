import { ScenarioPeriod } from './scenario-period';

export class MetricTemplateInstance {
  id: number;

  category: string;

  company: any;

  period: ScenarioPeriod = new ScenarioPeriod();

  templateInstanceId: number;

  templateInstanceData: string;

  templateDto: any;

  document: any;

  convertFormToMetric(formValue) {
    this.category = formValue.category;
    this.company = formValue.company;
    this.templateDto = formValue.templateDto;
    this.templateInstanceId = formValue.templateInstanceId;
    this.templateInstanceData = formValue.templateInstanceData;
    this.templateDto = formValue.templateDto;
  }

  constructor() {
    this.document = [];
  }
}
