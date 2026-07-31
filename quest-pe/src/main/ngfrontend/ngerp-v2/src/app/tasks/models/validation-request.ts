import { TaskType } from './TaskType.enum';

export class ValidationRequest {
  applicant: any;
  currentStatus: string;
  checkList: any;
  dealName: string;
  date: number;
  id: number;
  requestedStatus: string;
  _type: TaskType;
  archived: Boolean;
  constructor() {
    this._type = TaskType.VALIDATION_REQUEST;
  }
}
