import { Parameter } from 'models-lib';

export class ActionPlanCategoryParameterDto extends Parameter {
  actionPlanCategoryEnum: string;

  constructor() {
    super();
    this.active = true;
  }
}
