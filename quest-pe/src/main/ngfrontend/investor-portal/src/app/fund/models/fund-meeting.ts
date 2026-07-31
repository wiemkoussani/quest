export class FundMeeting {
  id: number;
  meetingDate: Date;
  description: String = '';
  fund: any[];
  type: any;
  documents: Document[];
  relatedTo: any[];

  constructor() {
    this.documents = [];
    this.relatedTo = [];
  }
}
