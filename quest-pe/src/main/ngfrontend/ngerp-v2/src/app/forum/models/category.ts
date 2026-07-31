import { Post } from './post';
export class Category {
  id: number;
  name: string;
  commentCount: number;
  posts: Post[] = [];
}
