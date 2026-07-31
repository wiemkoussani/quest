import { AIUserDto } from 'models-lib';
import { Task } from 'src/app/tasks/models/task';
import { DocumentValidation } from './DocumentValidation';

export class GrantTask extends Task {
  concernedUser: AIUserDto;
  documentValidation: DocumentValidation[];
  role: string;
  validation: boolean;
}
