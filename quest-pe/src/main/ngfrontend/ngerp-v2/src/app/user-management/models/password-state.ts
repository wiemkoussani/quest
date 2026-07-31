export class PasswordState {
  incorrectCurrentPassword: boolean;
  unchangedPassword: boolean;
  shortPassword: boolean;
  requireUpperCase: boolean;
  requireLowerCase: boolean;
  requireNumbers: boolean;
  requireSpecialCharacters: boolean;
  passwordReuse: boolean;

  constructor() {
    this.incorrectCurrentPassword = false;
    this.unchangedPassword = false;
    this.shortPassword = false;
    this.requireUpperCase = false;
    this.requireLowerCase = false;
    this.requireNumbers = false;
    this.requireSpecialCharacters = false;
    this.passwordReuse = false;
  }
}
