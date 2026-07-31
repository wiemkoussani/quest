import { MetricTemplateInstance } from './MetricTemplateInstance';
import { TemplateDataDto } from './template-data-dto';
import { AIUser } from 'models-lib';

export interface Review {
  id?: number;
  metricTemplateInstance?: MetricTemplateInstance | any;
  templateData?: TemplateDataDto;
  description?: string;
  date?: Date;
  reviewer?: AIUser;
}
