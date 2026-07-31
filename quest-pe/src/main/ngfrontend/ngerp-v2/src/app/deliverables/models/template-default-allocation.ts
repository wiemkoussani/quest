import { Template } from './template';

export interface TemplateDefaultAllocation {
  id: number;
  category: string;
  defaultStrategy: 'ALL' | 'NONE' | 'CUSTOM';
  customAffectationTemplates: Template[];
}
