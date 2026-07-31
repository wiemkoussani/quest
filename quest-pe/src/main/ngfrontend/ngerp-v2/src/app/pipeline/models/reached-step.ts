import { ReachedArtifact } from './reached-artifact';
import { Item } from '../../utils/components/process-items/ordered-items.component';

export class ReachedStep extends Item {
  stepId: number = null;
  rank: number;
  label: string;
  stepName: string;
  status: string;
  reachedArtifactList: ReachedArtifact[];
  validators: any[];
  comment: string;
  companyDetails: any;
  dealDetails: any;
  assigneeName?: string;
  validatorName?: string;
  submissionDate?: Date;
  validationDate?: Date;
  constructor(
    stepId?: number,
    rank?: number,
    label?: string,
    stepName?: string,
    status?: string,
    reachedArtifactList?: ReachedArtifact[],
    validators?: any[],
    comment?: string,
  ) {
    super();
    this.stepId = stepId;
    this.rank = rank;
    this.label = label;
    this.stepName = stepName;
    this.status = status;
    this.reachedArtifactList = reachedArtifactList;
    this.validators = validators;
    this.comment = comment;
  }
}
