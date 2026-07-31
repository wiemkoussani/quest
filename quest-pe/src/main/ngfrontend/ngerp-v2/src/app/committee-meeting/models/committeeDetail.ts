import { Parameter } from 'models-lib';
import { CommitteeParticipant } from './committee-participant';

export class CommitteeDetail {
  id: number;
  type: any;
  committeeType: any;
  agenda: string;
  date: Date;
  location: any;
  participants: any[];
  committeeParticipants: CommitteeParticipant[];
  documents: any[];
  company: any;
  fund: any;
  committeeLocation: Parameter;
  //agenda
  committeeTopics: any[] = [];
  teamsLink: string;
  deal: any;
  constructor() {
    this.documents = [];
  }
}
