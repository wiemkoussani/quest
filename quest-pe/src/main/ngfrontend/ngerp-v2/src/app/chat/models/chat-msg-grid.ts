import { AIUser, AfricinvestEntity } from 'models-lib';
import { MessageReceiver } from './message-receiver';

export class ChatMessageGrid {
  attachment: Document[];
  body: string;
  creationDate: Date;
  id: number;
  sender: AIUser;
  subject: string;
  receivers: AIUser[];
  relatedTo: AfricinvestEntity[];
  relatedToName: string = '';

  constructor() {
    this.receivers = [];
    this.relatedTo = [];
    this.attachment = [];
  }

  convert(data: any) {
    this.attachment = data.attachment;
    this.body = data.body;
    this.creationDate = data.creationDate;
    this.id = data.id;
    this.sender = data.sender;
    this.subject = data.subject;
    this.receivers = data.receivers;
    this.relatedTo = data.relatedTo;
    data.relatedTo.map((elt) => {
      if (data.relatedTo.indexOf(elt) == 0) {
        this.relatedToName += elt.name;
      } else {
        this.relatedToName += `,${elt.name}`;
      }
    });
  }
}
