import { ContactName } from '../crm-contact/contact-name';
import { Parameter } from '../utils/parameter';
import { AfricinvestEntity } from '../utils/africinvest-entity';
import { AIUser } from '../utils/ai-user';
import { FundName } from '../fund/fund-name';
import { ExternalEvent } from '../external-event/ExternalEvent';
import { MissionLabel } from '../mission-request/MissionLabel';

export class Activity {
  id: number;
  introducedDate: Date;
  type: Parameter;
  externalParticipants: ContactName[];
  externalParticipantsToGrid: string;
  internalParticipants: AIUser[];
  internalParticipantsNames: string[] = [];
  relatedTo: AfricinvestEntity[];
  relatedToGrid: string;
  introducer: AfricinvestEntity;
  subject: string;
  notes: string;
  fundRaising: boolean;
  documents: any[];
  fund: FundName;
  sendInvitation: boolean;
  externalEvent: ExternalEvent;
  permissionLevel: number = 0;
  missionId: number;
  multipleDays: boolean;
  introducedTime : Date;
  concludedDate : Date;
  concludedTime : Date;
  physicalActivity: boolean;
  typeRelatedLink:string;
  relatedToExternalCalendar:boolean;
  externalCalendar:any;
  constructor() {
    this.externalParticipants = [];
    this.internalParticipants = [];
    this.relatedTo = [];
    this.documents = [];
    this.introducedDate = new Date();
    this.sendInvitation = false;
    this.multipleDays = false;
    this.introducedTime = null;
    this.concludedDate = null;
    this.concludedTime = null;
    this.physicalActivity = false;
    this.relatedToExternalCalendar = false;
  }
}
