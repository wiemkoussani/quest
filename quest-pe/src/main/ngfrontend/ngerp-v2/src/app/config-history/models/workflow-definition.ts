import { TransitionSnapshot } from '../../workflow/models/transitionSnapshot';
import { StatusGroup } from '../../workflow/models/status-group';
import { CustomWorkflow } from 'models-lib';

export class WorkflowDefinition {
  id: number;
  transitionSnapshot: TransitionSnapshot;
  workflowModification: WorkflowDefinition;
  teamDefinition: any = null;
  statusGroup: StatusGroup;
  customWorkflow: CustomWorkflow;
  obsolete: boolean;
  constructor() {
    this.statusGroup = new StatusGroup();
    this.transitionSnapshot = new TransitionSnapshot();
    this.customWorkflow = new CustomWorkflow();
  }
}
