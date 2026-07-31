import { Role } from 'models-lib';
import { OperationUserAccess } from './operation-user-access';

export class DynamicConfiguration {
  id: number;
  selectedRoles: Role[];
  configurationByOperation: OperationUserAccess[];
  generatedRole: Role;
  confidential: boolean;

  constructor() {
    this.selectedRoles = [];
    this.configurationByOperation = [];
  }
}
