import { MessageSender } from './MessageSender';

export class AIMessage {
  id: number;
  content: string;
  timestamp: string;
  sender: MessageSender;
  conversationId: number;
}
