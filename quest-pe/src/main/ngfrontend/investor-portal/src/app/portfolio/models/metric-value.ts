import { MetricDefinition } from './metric-definition';

enum MetricsTypeEnum {
  DECIMAL = 'DECIMAL',
  DATE = 'DATE',
  SELECTION = 'SELECTION',
  TEXT = 'TEXT',
  YES_NO = 'YES_NO',
}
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

  constructor() {}
}
