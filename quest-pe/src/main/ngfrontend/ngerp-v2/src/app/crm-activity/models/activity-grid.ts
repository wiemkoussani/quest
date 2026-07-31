import { ContactName, Parameter, AfricinvestEntity, AIUser, FundName } from 'models-lib';

export class ActivityGrid {
  id: number;
  introducedDate: Date;
  type: Parameter;
  externalParticipants: ContactName[];
  externalParticipantsToGrid: string;
  internalParticipants: AIUser[];
  internalParticipantsToGrid: string;
  relatedTo: AfricinvestEntity[];
  relatedToGrid: string;
  introducer: AfricinvestEntity;
  subject: string;
  notes: string;
  fundRaising: boolean;
  documents: Document[];
  fund: FundName;

  constructor() {
    this.relatedToGrid = ' ';
    this.externalParticipants = [];
    this.internalParticipants = [];
    this.relatedTo = [];
    this.documents = [];
  }
}
