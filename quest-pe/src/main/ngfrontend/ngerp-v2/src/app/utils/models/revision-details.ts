import { User } from 'models-lib';
export class RevisionDetails {
  id: number;
  timestamp: number;
  revisionDate: Date;
  user: User;
}
