import { PasswordStatusEnum, AccountStatusEnum } from 'models-lib';
export class Investor {
  id: number;
  firstName: String;
  lastName: String;
  userName: String;
  investor: any;
  email: String;
  login: String;
  name: string;
  creationDate: Date;
  temporaryAccessStartDate: Date;
  temporaryAccessEndDate: Date;
  accountStatus: AccountStatusEnum;
  passwordStatus: PasswordStatusEnum;
  temporaryAccess: boolean;
  enabled: boolean;
  investors: any[] = [];
  lastLoginDate: Date;

  convertInvestor(entity): Investor {
    let investor: Investor = new Investor();
    investor.id = entity.id;
    investor.firstName = entity.firstName;
    investor.name = `${entity.firstName} ${entity.lastName}`;
    investor.lastName = entity.lastName;
    investor.userName = entity.userName;
    // investor.investor = entity.investor.shortName;
    investor.investors = entity.investors;
    investor.email = entity.email;
    investor.login = entity.login;
    investor.accountStatus = entity.accountStatus;
    investor.passwordStatus = entity.passwordStatus;
    investor.temporaryAccessStartDate = entity.temporaryAccessStartDate;
    investor.temporaryAccessEndDate = entity.temporaryAccessEndDate;
    investor.creationDate = entity.creationDate;
    investor.enabled = entity.enabled;
    if (entity.lastLoginDate != null) {
      investor.lastLoginDate = entity.lastLoginDate;
    }
    investor.temporaryAccess = entity.temporaryAccess;
    if (entity.accountStatus != null) {
      switch (entity.accountStatus) {
        case 'ACCOUNT_CREATED':
          investor.accountStatus = AccountStatusEnum.ACCOUNT_CREATED;
          break;
        case 'ACCOUNT_ACTIVATED':
          investor.accountStatus = AccountStatusEnum.ACCOUNT_ACTIVATED;
          break;
        case 'ACCOUNT_LOCKED':
          investor.accountStatus = AccountStatusEnum.ACCOUNT_LOCKED;
      }
    }
    if (entity.passwordStatus != null) {
      switch (entity.passwordStatus) {
        case 'DEFAULT_PASSWORD_GENERATED':
          investor.passwordStatus = PasswordStatusEnum.DEFAULT_PASSWORD_GENERATED;
          break;
        case 'DEFAULT_PASSWORD_CHANGED':
          investor.passwordStatus = PasswordStatusEnum.DEFAULT_PASSWORD_CHANGED;
          break;
        case 'PASSWORD_RESET':
          investor.passwordStatus = PasswordStatusEnum.PASSWORD_RESET;
      }
    }
    return investor;
  }
  constructor() {}
}
