import { MeetingCategory } from './meeting-category';
import { isNil } from 'lodash';

export class Meeting {
  id: number;
  meetingDate: Date;
  subject: Text;
  type: any;
  attachments: any[];
  category: MeetingCategory;
  participants: any[];
  sendInvitation: boolean;

  constructor() {
    this.category = new MeetingCategory();
    this.attachments = [];
    this.participants = [];
    this.sendInvitation = false;
  }

  convertToMeeting(data: any) {
    this.id = data.id;
    this.meetingDate = data.meetingDate;
    this.subject = data.subject;
    this.type = data.type;
    this.attachments = data.attachments;
    this.participants = isNil(data.participants) ? [] : data.participants;
    this.sendInvitation = isNil(data.sendInvitation) ? false : data.sendInvitation;
  }
}
