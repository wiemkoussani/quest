import { Document } from '../documents/document';
import { MessageSeen } from './MessageSeen';

export class Conversation {
  id: number;

  name: string;

  members: any[] = [];

  messages: number[] = [];

  dateOfLastMessage: Date;

  currentMemberLeftGroup: boolean;

  currentMemberAdmin: boolean;

  group: boolean;

  countMessages: number;

  image: Document;

  conversationMuted: boolean;

  membersSeenList: MessageSeen[];

  leftMembers: any[] = [];

  lastMessage: any;

  chatBot: boolean;
}
