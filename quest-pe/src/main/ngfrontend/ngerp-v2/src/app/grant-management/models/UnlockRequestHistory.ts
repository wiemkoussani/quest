import { GrantProcessStep } from './GrantProcessStep';

export class UnlockRequestHistory {
  id: number;
  status: string;
  launchDate: number;
  validationOrRejectionDate: number;
  requestedStatus: string;
  steps: GrantProcessStep;
  relatedGrantBenefitName: string;
}
