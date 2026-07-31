import { MessageReaction } from './MessageReaction';
import { MessageDocument } from './MessageDocument';

export class Message {
  id: number;

  content: string;

  sendingTime: Date | number;

  sender: any;

  isRead: boolean;

  conversation: number;

  documents: MessageDocument[] = [];

  deleted: boolean;

  mentions: any[];

  reactions: MessageReaction[] = [];

  type: any;

  message: Message;

  membersUpdates: any[] = [];

  embeddedHtmlUrl: string;

  edited: boolean;

  editeDate: Date;

  forwarded: boolean;

  forwardedFrom: string;

  fowardedFromDate: Date;
}
