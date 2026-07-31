import { Role, User } from 'models-lib';

export class Parameters {
  roles: Role[];
  users: User[];
  blackListUsers: User[];
  whiteListUsers: User[];

  constructor() {
    this.roles = [];
    this.users = [];
    this.blackListUsers = [];
    this.whiteListUsers = [];
  }
}
