import { AIUserDto, Parameter } from 'models-lib';
import { PresenceFormTopic } from './presence-form-topic';
export class PresenceForm {
  id: number;
  nonPermanentMember: AIUserDto;
  privateEquityTitle: String;
  topic: string;
  signature: string;
  exCommiteeTitle: Parameter;
  topics: PresenceFormTopic[] = [];

  constructor() {}
}
