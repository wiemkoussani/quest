import { MetricsTypeEnum } from './Enumerations/metric.type.enum';
import { MetricDefinition } from './metric-definition';

export class MetricValue {
  label: string;
  value: any;
  key: string;
  format: MetricsTypeEnum;
  suggestions: string[];
  templateDataId: number;
  index: number;
  labelHistory: string;
  unit: any;
  currencyUnit: boolean;
  mutable: boolean;
  template: string;
  hasFormula: boolean;
  formulaMembersKeys: string[];
  group: string;
  required: boolean;
  definitions: MetricDefinition[];
  crossFormulaDependenciesInfo: any[];
  mutated: boolean;
  date: Date;
  metricTemplateInstanceId: number;
  reviewId: number;
  withUnit: boolean;
  percentage: boolean;
  companyId?: number;
  templateId?: number;
  category?: string;
  identifier?: string;
  constructor() {}
}
