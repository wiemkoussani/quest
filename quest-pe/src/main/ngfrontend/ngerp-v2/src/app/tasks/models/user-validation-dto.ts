import { UserManagement } from 'models-lib';
export class UserValidationDto extends UserManagement {
  validated: boolean;

  constructor() {
    super();
    this.validated = true;
  }
}
