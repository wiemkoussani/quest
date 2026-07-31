import { UserManagement } from 'models-lib';
export class AccessConfigurationUserVariation {
  addedUsers: UserManagement[];
  deletedUsers: UserManagement[];

  constructor(addedUsers?: UserManagement[], deletedUsers?: UserManagement[]) {
    this.addedUsers = addedUsers || [];
    this.deletedUsers = deletedUsers || [];
  }
}
