import { TeamMember } from 'models-lib';
import { TransitionItem } from '../../workflow/models/transition-item';
export class ProcessCheckList extends TransitionItem {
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
