import { Parameter } from './parameter';

export class Incident {
  actionsTaken: string;
  contextualInfos: string;
  cause: string;
  date: number;
  time: Date;
  id: number;
  personEnvolved: String;
  severity: Parameter;
  type: Parameter;
  workRelated: boolean;

  constructor() {
    this.actionsTaken = '';
    this.cause = '';
    this.contextualInfos = '';
    this.personEnvolved = '';
  }
}
