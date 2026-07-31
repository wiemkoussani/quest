import { Parameter } from 'models-lib';
import { FtiGrant } from './FtiGrant';

export class NationalInterestProject extends FtiGrant {
  category: Parameter;
  decreeReferences: string;
}
