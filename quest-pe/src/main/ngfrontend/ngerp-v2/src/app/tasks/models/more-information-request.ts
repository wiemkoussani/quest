import { ValidationRequest } from './validation-request';
import { TaskType } from './TaskType.enum';

export class MoreInformationRequest {
  answer: string;
  applicant: any;
  date: number;
  id: number;
  resquestText: string;
  validationRequestDto: ValidationRequest;
  _type: TaskType;
  archived: Boolean;

  constructor() {
    this._type = this.answer == null ? TaskType.INFORMATON_REQUEST : TaskType.ANSWERED_INFORMATION_REQUEST;
  }
}
