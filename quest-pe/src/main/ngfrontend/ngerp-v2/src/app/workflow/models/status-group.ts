import { Status } from 'models-lib';

export class StatusGroup {
  id: number;
  creationDate: Date;
  status: Status[];
  constructor() {
    this.id = null;
    this.status = [];
  }
}
