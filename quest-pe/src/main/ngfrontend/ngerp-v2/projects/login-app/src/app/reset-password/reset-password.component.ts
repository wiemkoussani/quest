import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { noop } from 'rxjs';
import { ResetPassword } from '../models/reset-password';
import { ActivatedRoute, Router, ActivatedRouteSnapshot } from '@angular/router';
import { UserPasswordService } from '../services/user-password.service';
import { MessageService } from 'primeng/api';
import { PasswordPolicySettings } from '../../../../../src/app/parameters/models/password-policy-settings';
import { isNil } from 'lodash';

@Component({
  selector: 'app-reset-password',
  templateUrl: './reset-password.component.html',
  styleUrls: ['./reset-password.component.css'],
})
export class ResetPasswordComponent implements OnInit {
  passwordObject: ResetPassword = new ResetPassword();
  confirmPwd: string = '';
  isWrongPassword: boolean = false;
  unchangedPassword: boolean = false;
  passwordSettings = new PasswordPolicySettings();
  passwordErrors: String[] = [];
  isPasswordNotMatched: boolean = false;
  errorsCodes = [];

  constructor(
    private route: ActivatedRoute,
    private userPasswordService: UserPasswordService,
    private messageService: MessageService,
    private router: Router,
    private changeDetectorRef: ChangeDetectorRef,
  ) {}

  ngOnInit() {
    let snapshot: ActivatedRouteSnapshot = this.route.snapshot;
    this.passwordObject.uuid = snapshot.queryParams['id'];
    this.getPasswordSettings();
  }

  setNewPassword() {
    this.userPasswordService.resetPassword(this.passwordObject).subscribe(
      (res) => {
        this.errorsCodes = res;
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
        if (error.status == 404) {
          this.messageService.add({
            key: 'notificationKey',
            severity: 'error',
            summary: 'Edit Password',
            detail: 'User not found',
          });
        }
        if (error.error.name == 'UnchangedPasswordException') {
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

  onPWChange(value, field) {
    this.errorsCodes = [];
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

  checkPasswordMatch() {
    this.errorsCodes = [];
    this.isPasswordNotMatched =
      this.passwordObject.newPassword != this.confirmPwd &&
      this.passwordObject.newPassword.length != 0 &&
      this.confirmPwd.length != 0;
  }
}
