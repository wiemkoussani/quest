import { PresenceForm } from './presence-form';
import { CommitteeTopic } from './committee-topic';

export class PresenceFormTopic {
  id: number;
  signature: boolean;
  approved: boolean;
  committeeTopic: CommitteeTopic;
  presenceForm: PresenceForm;
  deleted: boolean;

  constructor() {
    this.signature = false;
    this.approved = false;
  }
}
