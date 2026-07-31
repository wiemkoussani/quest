import { TeamMember } from 'models-lib';

export class ProcessArtifact {
  id: number;
  label: string;
  description: string;
  required: boolean;
  uploaders: TeamMember[];
  validators: TeamMember[];
  requiredValidations?: number;
  amendable?: boolean;
  superAdminsIncludedAsValidators: boolean;
  constructor() {
    this.id = null;
    this.label = '';
    this.description = '';
    this.required = true;
    this.uploaders = [];
    this.validators = [];
    this.requiredValidations = 0;
    this.superAdminsIncludedAsValidators = true;
  }
}
