export class FundMeeting {
  id: number;
  meetingDate: Date;
  description: String = '';
  fund: any[];
  type: any;
  documents: Document[];
  relatedTo: any[];
  participants: any[];
  sendInvitation;
  constructor() {
    this.documents = [];
    this.relatedTo = [];
    this.participants = [];
    this.sendInvitation = false;
  }
}
