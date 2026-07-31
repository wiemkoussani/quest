import { TeamMember } from 'models-lib';
import { MenuItem } from 'primeng/api';
import { ProcessArtifact } from './process-artifact';
import { ObsoleleArtifact } from './obsolele-artifact';
import { ObsoleteStep } from './obsolete-step';
import { TransitionItem } from '../../workflow/models/transition-item';
import { ProcessFieldsForm } from './process-fields-form';
import { ProcessCheckList } from './process-check-list';

export class ProcessStep {
  id: number;
  label: string;
  rank: number;
  description?: string;
  hasArtifacts?: boolean = false;
  type: string;
  validators?: TeamMember[];
  requiredValidations?: number;
  artifacts?: ProcessArtifact[];
  obsoleteArtifacts?: ObsoleleArtifact[];
  obsoleteSteps?: ObsoleteStep[];
  nextStepsRanks: number[];
  processMandatoryFieldsDefinition: ProcessFieldsForm;
  processChecklistDefinitionDto: ProcessCheckList;

  constructor() {
    this.id = null;
    this.rank = null;
    this.label = '';
    this.description = '';
    this.hasArtifacts = false;
    this.type = 'NaN';
    this.validators = [];
    this.requiredValidations = 0;
    this.artifacts = [];
    this.obsoleteArtifacts = [];
    this.obsoleteSteps = [];
    this.nextStepsRanks = [];
    this.processMandatoryFieldsDefinition = new ProcessFieldsForm();
    this.processChecklistDefinitionDto = new ProcessCheckList();
  }
}
