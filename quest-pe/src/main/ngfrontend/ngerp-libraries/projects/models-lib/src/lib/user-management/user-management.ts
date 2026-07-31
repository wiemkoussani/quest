import { AccountStatusEnum } from './account-status-enum';
import { PasswordStatusEnum } from './password-status-enum';
import { Role } from './role';
import { Company } from './company';

import { Document } from '../documents/document';
import { AIUser } from '../utils/ai-user';
import { CustomWorkflow } from '../utils/custom-workflow';

export class UserManagement {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  login: string;
  locked: boolean;
  backOffice: boolean;
  disabled: boolean;
  enabled: boolean = true;
  fullName: string;
  roles: Role[];
  checkedRoles: boolean[] = [];
  company: Company[] = [];
  position: any;
  office: any;
  superAdmin: boolean;
  language: any;
  createdOn: Date;
  lastLoginDate: Date;
  passwordStatus: PasswordStatusEnum;
  accountStatus: AccountStatusEnum;
  temporaryAccessStartDate: Date;
  temporaryAccessEndDate: Date;
  temporaryAccess: boolean;
  name: string;
  imageDto: Document;
  customWorkflow: CustomWorkflow;
  lockScreenEnabled: boolean = false;
  lockScreenInactivityDuration: number;
  userSubSidiary: any[] = [];
  // oktaUserActive:boolean = false;

  convertUserListDTO(entity): UserManagement {
    let user: UserManagement = new UserManagement();
    user.id = entity.id;
    user.firstName = entity.firstName;
    user.lastName = entity.lastName;
    user.email = entity.email;
    user.disabled = entity.disabled;
    user.locked = entity.locked;
    user.login = entity.login;
    user.fullName = `${entity.firstName} ${entity.lastName}`;
    user.roles = entity.roles;
    user.enabled = entity.enabled;
    user.backOffice = entity.backOffice;
    user.company = entity.company;
    user.position = entity.position;
    user.office = entity.office;
    user.superAdmin = entity.superAdmin;
    user.createdOn = entity.createdOn;
    if (entity.lastLoginDate != null) {
      user.lastLoginDate = entity.lastLoginDate;
    }
    if (entity.accountStatus != null) {
      switch (entity.accountStatus) {
        case 'ACCOUNT_CREATED':
          user.accountStatus = AccountStatusEnum.ACCOUNT_CREATED;
          break;
        case 'ACCOUNT_ACTIVATED':
          user.accountStatus = AccountStatusEnum.ACCOUNT_ACTIVATED;
          break;
        case 'ACCOUNT_LOCKED':
          user.accountStatus = AccountStatusEnum.ACCOUNT_LOCKED;
      }
    }
    if (entity.passwordStatus != null) {
      switch (entity.passwordStatus) {
        case 'DEFAULT_PASSWORD_GENERATED':
          user.passwordStatus = PasswordStatusEnum.DEFAULT_PASSWORD_GENERATED;
          break;
        case 'DEFAULT_PASSWORD_CHANGED':
          user.passwordStatus = PasswordStatusEnum.DEFAULT_PASSWORD_CHANGED;
          break;
        case 'PASSWORD_RESET':
          user.passwordStatus = PasswordStatusEnum.PASSWORD_RESET;
      }
    }
    user.language = entity.language;
    user.imageDto = entity.imageDto;
    user.customWorkflow = entity.customWorkflow;
    user.temporaryAccess = entity.temporaryAccess;
    user.temporaryAccessStartDate = entity.temporaryAccessStartDate;
    user.temporaryAccessEndDate = entity.temporaryAccessEndDate;
    user.userSubSidiary = entity.userSubSidiary;
    // user.oktaUserActive = entity.oktaUserActive;
    return user;
  }

  public static toAIUser(entity: UserManagement): AIUser {
    let user: AIUser = new AIUser();
    user.backOffice = entity.backOffice;
    user.email = entity.email;
    user.firstName = entity.firstName;
    user.id = entity.id;
    user.lastName = entity.lastName;
    user.login = entity.login;
    user.image = entity.imageDto;
    return user;
  }
  public static toAIUserSummary(entity: UserManagement): AIUser {
    let user: AIUser = new AIUser();
    user.firstName = entity.firstName;
    user.id = entity.id;
    user.lastName = entity.lastName;
    return user;
  }
  convertUserSummaryDTO(entity): UserManagement {
    let user: UserManagement = new UserManagement();
    user.id = entity.id;
    user.firstName = entity.firstName;
    user.lastName = entity.lastName;
    return user;
  }
  constructor() {}
}
