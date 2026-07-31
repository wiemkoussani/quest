import { Parameter } from 'models-lib';
import { CommitteeParameters } from './committee-parameters';
import { CommitteeParticipant } from './committee-participant';

export class Committee {
  id: number;
  type: any;
  committeeType: any;
  date: Date;
  location: any;
  participants: any[];
  committeeParticipants: CommitteeParticipant[];
  documents: any[];
  deal: any;
  deals: any[] = [];
  fund: any;
  company: any;
  committeeLocation: Parameter;
  teamsLink: string;
  permissionLevel: number;

  constructor() {
    this.documents = [];
    this.committeeParticipants = [];
  }
}
