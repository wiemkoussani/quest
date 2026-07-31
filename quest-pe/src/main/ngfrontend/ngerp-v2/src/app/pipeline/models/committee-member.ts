import { Parameter } from 'models-lib';
import { CommitteeMembership } from 'src/app/shareholders-and-governance/models/committee-membership';

export class CommitteeMember {
  id: number;
  committeeMemberShipParam: Parameter;

  committeMemberships: CommitteeMembership[] = [];
  constructor(param: Parameter) {
    this.committeeMemberShipParam = param;
  }
}
