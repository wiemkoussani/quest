import { Template } from './template';
import { Parameter } from 'src/app/utils/models/parameter';

export class TemplatePeriod {
  template: Template;
  period: string;
  scenario: Parameter;
  category: Parameter;
}
