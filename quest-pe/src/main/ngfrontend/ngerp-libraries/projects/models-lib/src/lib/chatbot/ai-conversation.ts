import { AIMessage } from './ai-message';
import { Document } from '../documents/document';
import { ConversationMode} from './conversation-mode';
export class AIConversation {
  id: number;
  name: string;
  startedAt: string;
  modifiedAt: string;
  lastSeenAt: string;
  conversationMode: ConversationMode;
  documentDto: Document;
  messages: AIMessage[];
}
