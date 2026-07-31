import { ChangeDetectorRef, Component } from '@angular/core';
import { DefaultPassword } from '../models/default-password';
import { ActivatedRoute, ActivatedRouteSnapshot, Router } from '@angular/router';
import { UserPasswordService } from '../services/user-password.service';
import { MessageService } from 'primeng/api';
import { noop } from 'rxjs';
import { PasswordPolicySettings } from '../../../../../src/app/parameters/models/password-policy-settings';
import { isNil } from 'lodash';

@Component({
  selector: 'default-password',
  templateUrl: './default-password.component.html',
  styleUrls: ['./default-password.component.css'],
})
export class DefaultPasswordComponent {
  passwordObject: DefaultPassword = new DefaultPassword();
  confirmPwd: string = '';
  isWrongPassword: boolean = false;
  unchangedPassword: boolean = false;
  passwordSettings = new PasswordPolicySettings();
  passwordErrors: String[] = [];
  isCurrentUserPasswordExpired: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private userPasswordService: UserPasswordService,
    private messageService: MessageService,
    private router: Router,
    private changeDetectorRef: ChangeDetectorRef,
  ) {}

  ngOnInit() {
    this.extractUserLogin();
    this.verifyUserPasswordExpiration();
    this.getPasswordSettings();
  }

  setNewPassword() {
    this.passwordErrors = [];
    this.userPasswordService.resetFirstPassword(this.passwordObject).subscribe(
      (res) => {
        if (!isNil(res) && res.length > 0) {
          this.handlePasswordErrors(res);
          return;
        }
        this.messageService.add({
          key: 'notificationKey',
          severity: 'success',
          summary: 'Password changed successfully',
        });
        this.router.navigate(['login']);
      },
      (error) => {
        if (error.status == 400) {
          this.messageService.add({
            key: 'notificationKey',
            severity: 'error',
            summary: 'Edit Password',
            detail: 'Invalid current password',
          });
          this.isWrongPassword = true;
        }
        if (error.status == 404) {
          this.messageService.add({
            key: 'notificationKey',
            severity: 'error',
            summary: 'Edit Password',
            detail: 'User not found',
          });
        }
        if (error.status == 409) {
          this.messageService.add({
            key: 'notificationKey',
            severity: 'error',
            summary: 'Edit Password',
            detail: 'Unchanged password',
          });
          this.unchangedPassword = true;
        }
      },
    );
  }

  validForm() {
    return (
      this.passwordObject.newPassword.length != 0 &&
      this.confirmPwd.length != 0 &&
      this.passwordObject.newPassword == this.confirmPwd &&
      this.passwordObject.currentPassword.length != 0
    );
  }

  onPWChange(value, field) {
    field == 'CP' ? (this.isWrongPassword = false) : noop();
    field == 'NP' ? (this.unchangedPassword = false) : noop();
  }

  getPasswordSettings() {
    this.userPasswordService.getPasswordPolicySettings().subscribe((res) => {
      if (res != null) this.passwordSettings = res;
    });
  }

  handlePasswordErrors(errorsCodes: any[]) {
    this.passwordErrors = [];
    if (errorsCodes.includes('password.length')) {
      this.passwordErrors.push(
        `Password must be between ${this.passwordSettings.minLength} and ${this.passwordSettings.maxLength} characters`,
      );
    }
    if (errorsCodes.includes('password.uppercase')) {
      this.passwordErrors.push('Password must contain at least one uppercase Letter');
    }
    if (errorsCodes.includes('password.lowercase')) {
      this.passwordErrors.push('Password must contain at least one lowercase Letter');
    }
    if (errorsCodes.includes('password.number')) {
      this.passwordErrors.push('Password must contain at least one number');
    }
    if (errorsCodes.includes('password.specialCharacter')) {
      this.passwordErrors.push('Password must contain at least a special character');
    }
    if (errorsCodes.includes('password.passwordReuse')) {
      this.passwordErrors.push(
        `You cannot reuse a password that you used in your last ${this.passwordSettings.lastPasswordsNotReusedCount} passwords`,
      );
    }
    this.changeDetectorRef.detectChanges();
  }

  extractUserLogin() {
    let snapshot: ActivatedRouteSnapshot = this.route.snapshot;
    this.passwordObject.login = snapshot.queryParams['login'];
  }

  verifyUserPasswordExpiration() {
    this.userPasswordService.isUserPasswordExpired(this.passwordObject.login).subscribe((isExpired) => {
      this.isCurrentUserPasswordExpired = isExpired;
    });
  }
}
