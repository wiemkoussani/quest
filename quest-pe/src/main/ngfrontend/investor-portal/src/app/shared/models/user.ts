import { Role } from './role';

export class User {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  login: string;
  locked: boolean;
  disabled: boolean;
  fullName: string;
  roles: Role[];

  constructor() {
    this.fullName = '';
  }

  convertToUser(data) {
    this.id = data.id;
    this.firstName = data.firstName;
    this.lastName = data.lastName;
    this.email = data.email;
    this.login = data.login;
    this.roles = data.roles;
    this.fullName = `${data.firstName} ${data.lastName}`;
  }
}
