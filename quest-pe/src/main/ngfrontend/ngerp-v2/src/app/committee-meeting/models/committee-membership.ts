import { AIUserDto, Parameter } from 'models-lib';

export class CommitteeMembership {
  id: number;
  membershipId: number;
  user: AIUserDto;
  permanent: boolean;
  voting: boolean;
  votingDisabled: boolean;
  exCommitteeTitle: Parameter;
  committeeType: Parameter;

  constructor() {
    this.user = new AIUserDto();
  }
}
