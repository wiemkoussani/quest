import { CommitteeParticipant } from './committee-participant';

export class CommitteeParameters {
  locations: any[];
  participants: any[];
  companies: any[];
  commiteeTypes: any[];
  committeeLocations: any[];
  lastCommitteeMembershipConfigUsers: CommitteeParticipant[];

  committeeDecisions: any[];
  mainReasons: any[];

  constructor() {
    this.locations = [];
    this.participants = [];
    this.companies = [];
    this.commiteeTypes = [];
    this.committeeLocations = [];
    this.lastCommitteeMembershipConfigUsers = [];
    this.committeeDecisions = [];
    this.mainReasons = [];
  }
}
