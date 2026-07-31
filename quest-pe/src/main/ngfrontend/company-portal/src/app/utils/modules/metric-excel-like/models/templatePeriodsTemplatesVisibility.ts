import { TemplatePeriod } from './template-period';

export class TemplatePeriodsTemplatesVisibility {
  templatePeriods: TemplatePeriod[];
  forcedVisibilityRule: boolean;

  constructor() {
    this.templatePeriods = [];
    this.forcedVisibilityRule = false;
  }
}
