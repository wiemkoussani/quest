import { CommitteeMembership } from './committee-membership';
import { CommitteeMember } from 'src/app/pipeline/models/committee-member';
import { AfricinvestEntity } from 'models-lib';

export class GovernanceView {
  boardOfDirectors: CommitteeMembership[];
  remunerationCommitteeMembers: CommitteeMembership[];
  auditCommitteeMembers: CommitteeMembership[];
  strategicCommitteeMembers: CommitteeMembership[];
  /*** @deprecated This property is deprecated. Use [auditorsList] instead.*/
  auditors: any;
  auditorsList: AfricinvestEntity[];
  legalForm: any;
  committeeMemberDtos: CommitteeMember[] = [];

  constructor() {
    this.boardOfDirectors = [];
    this.remunerationCommitteeMembers = [];
    this.auditCommitteeMembers = [];
    this.strategicCommitteeMembers = [];
    this.auditorsList = [];
  }
}
