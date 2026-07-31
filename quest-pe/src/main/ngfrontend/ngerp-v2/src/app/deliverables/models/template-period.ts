import { Template } from './template';
import { Parameter } from 'models-lib';

export class TemplatePeriod {
  template: Template;
  period: string;
  scenario: Parameter;
  category: Parameter;
}
