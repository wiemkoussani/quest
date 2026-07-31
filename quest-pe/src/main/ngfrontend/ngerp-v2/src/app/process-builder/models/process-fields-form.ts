import { TeamMember } from 'models-lib';
import { TransitionItem } from 'src/app/workflow/models/transition-item';

export class ProcessFieldsForm extends TransitionItem {
  id: number;
  label: string;
  description: string;
  required: boolean;
  assignees: TeamMember[];
  validators: TeamMember[];
  requiredValidations?: number;
  amendable?: boolean;

  constructor() {
    super();
    this.id = null;
    this.label = '';
    this.description = '';
    this.required = true;
    this.assignees = [];
    this.validators = [];
    this.requiredValidations = 0;
  }
}
