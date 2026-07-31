import { AIUser } from 'models-lib';
import { GrantTask } from './GrantTask';

export class GrantProcessStep {
  id: number;
  name: string;
  processStepStateEnum: string;
  comment: string;
  reasonOfRejection: string;
  rejectedBy: AIUser;
  tasks: GrantTask[];
}
