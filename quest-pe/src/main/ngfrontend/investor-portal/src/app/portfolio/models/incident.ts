export class Incident {
  id: number;
  date: Date;
  type: string;
  personEnvolved: string;
  contextualInfo: string;
  workRelated: boolean;
  cause: string;
  actionsTaken: string;

  constructor() {}

  convert(data: any) {
    this.id = data.id;
    this.date = data.date;
    if (data.type != null) {
      this.type = data.type.value;
    }
    this.personEnvolved = data.personEnvolved;
    this.contextualInfo = data.contextualInfos;
    this.workRelated = data.workRelated;
    this.cause = data.cause;
    this.actionsTaken = data.actionsTaken;
  }
}
