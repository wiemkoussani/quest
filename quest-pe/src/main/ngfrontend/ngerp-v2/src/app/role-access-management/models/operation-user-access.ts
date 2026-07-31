import { Role, UserManagement } from 'models-lib';
// import { OperationTypeEnum } from "./operation-type-enum";

export class OperationUserAccess {
  id: number;
  authorizedRoles: Role[];
  whiteListUsers: UserManagement[];
  blackListUsers: UserManagement[];
  authorizedUsers: UserManagement[];
  operation: any;

  constructor() {
    this.authorizedRoles = [];
    this.whiteListUsers = [];
    this.blackListUsers = [];
    this.authorizedUsers = [];
  }
}
