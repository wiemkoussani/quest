import { Template } from './template';
import { Parameter } from 'src/app/utils/models/parameter';
import { SelectItem } from 'primeng/api';
import { PeriodTypeEnum } from './Enumerations/period-type.enum';

export class MetricFilterParams {
  templates: Template[];
  scenarios: Parameter[];
  years: SelectItem[];
  periodicity: SelectItem[];
  templateItems: SelectItem[];
  scenarioItems: SelectItem[];

  constructor() {
    this.templates = [];
    this.scenarios = [];
    this.years = [];
    this.periodicity = [];
    this.templateItems = [];
    this.scenarioItems = [];
    Object.keys(PeriodTypeEnum).map((key) => {
      let label = key.toLowerCase().replace('_', ' ');
      this.periodicity.push({ label: `${label[0].toUpperCase()}${label.substring(1)}`, value: PeriodTypeEnum[key] });
    });
    for (let i = 2020; i > 2010; i--) {
      this.years.push({ label: i.toString(), value: i });
    }
  }
}
