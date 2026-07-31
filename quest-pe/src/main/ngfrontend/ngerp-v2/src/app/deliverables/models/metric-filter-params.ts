import { Template } from './template';
import { Parameter } from 'models-lib';
import { SelectItem } from 'primeng/api';
import { PeriodTypeEnum } from './Enumerations/period-type.enum';
import { DealMetricInfo } from '../../pipeline/models/DealMetricInfo';

export class MetricFilterParams {
  templates: Template[];
  scenarios: Parameter[];
  years: SelectItem[];
  periodicity: SelectItem[];
  templateItems: SelectItem[];
  scenarioItems: SelectItem[];
  entreeDates: SelectItem[];
  templatesDetails: any[];
  dealMetricInfo: DealMetricInfo;

  constructor() {
    this.templates = [];
    this.scenarios = [];
    this.years = [];
    this.periodicity = [];
    this.templateItems = [];
    this.scenarioItems = [];
    this.entreeDates = [{ label: 'Select from Calendar', value: 'Select from Calendar' }];
    this.dealMetricInfo = new DealMetricInfo();
    Object.keys(PeriodTypeEnum).map((key) => {
      let label = key.toLowerCase().replace('_', ' ');
      this.periodicity.push({ label: `${label[0].toUpperCase()}${label.substring(1)}`, value: PeriodTypeEnum[key] });
    });
    let year = new Date().getFullYear();
    for (let i = 0; i < 10; i++) {
      this.years.push({ label: year.toString(), value: year });
      year--;
    }
  }
}
