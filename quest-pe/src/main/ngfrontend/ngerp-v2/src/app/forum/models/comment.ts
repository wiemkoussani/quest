import { AIUser, MessageDocument } from 'models-lib';
import { CommentReaction } from './CommentReaction';

export class Comment {
  id: number;
  content: string;
  dateTimeCreation: number;
  author: AIUser;
  selectedMentionUser: AIUser[] = [];
  fileType: string;
  documents: MessageDocument[] = [];
  reactions: CommentReaction[] = [];
  replies: Comment[] = [];
}
