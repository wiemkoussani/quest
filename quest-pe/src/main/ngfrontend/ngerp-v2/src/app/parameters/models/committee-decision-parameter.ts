import { Parameter } from 'models-lib';

export class CommitteeDecisionParameter extends Parameter {
  rejected: boolean;
  icon: string;

  constructor() {
    super();
    this.active = true;
  }
}
