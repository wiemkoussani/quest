import { AIUser, AfricinvestEntity } from 'models-lib';
import { MessageReceiver } from './message-receiver';

export class ChatMessage {
  attachment: Document[];
  body: string;
  contact: any;
  id: number;
  sender: AIUser;
  subject: string;
  receivers: MessageReceiver[];
  relatedTo: AfricinvestEntity[];

  constructor() {
    this.receivers = [];
    this.relatedTo = [];
    this.attachment = [];
  }
}
