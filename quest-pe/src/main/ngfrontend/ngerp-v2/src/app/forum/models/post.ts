import { AIUser, Document } from 'models-lib';
import { Comment } from './comment';
import { PostVisibility } from './postVisibility.enum';
export class Post {
  id: number;
  title: string;
  dateTimeCreation: Date;
  author: AIUser;
  content: string;
  lastComment: Comment;
  document: Document;
  fileType: string;
  tags: any[] = [];
  currentUserFollowing: boolean;
  visibility: PostVisibility = PostVisibility.PRIVATE;
  dealName: string;
  dealId: number;
  fund;
}
