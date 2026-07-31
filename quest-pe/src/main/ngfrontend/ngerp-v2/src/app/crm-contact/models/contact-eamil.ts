import { Document, AIUser } from 'models-lib';

export class ContactEmail {
  attachment: Document[];
  body: string;
  contact: any;
  id: number;
  mails: string[];
  sender: AIUser;
  subject: string;

  constructor() {
    this.attachment = [];
    this.mails = [];
  }
}
