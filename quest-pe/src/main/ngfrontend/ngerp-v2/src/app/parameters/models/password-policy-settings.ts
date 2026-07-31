export class PasswordPolicySettings {
  id: number;

  minLength: number;

  maxLength: number;

  requireUppercase: boolean;

  requireLowercase: boolean;

  requireNumbers: boolean;

  requireSpecialCharacters: boolean;

  preventOldPasswordsReuse: boolean;

  enablePasswordExpiration: boolean;

  expirationDays: number;

  lastPasswordsNotReusedCount: number;

  enableAccountLocking: boolean;

  failedLoginAttempts: number;

  lockoutDurationMinutes: number;

  passwordChangeOnFirstUse: boolean;

  enableTwoFA: boolean;
}
