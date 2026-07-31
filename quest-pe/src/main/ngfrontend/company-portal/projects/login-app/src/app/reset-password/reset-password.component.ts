import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, ActivatedRouteSnapshot, Router } from '@angular/router';
import { UserPasswordService } from '../services/user-password.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ResetPassword } from '../models/reset-password';

@Component({
  selector: 'app-reset-password',
  templateUrl: './reset-password.component.html',
  styleUrls: ['./reset-password.component.css'],
})
export class ResetPasswordComponent implements OnInit {
  passwordObject: ResetPassword = new ResetPassword();
  confirmPwd = '';
  isWrongPassword = false;
  isValid = true;
  constructor(
    private route: ActivatedRoute,
    private userPasswordService: UserPasswordService,
    private globalMessageService: GlobalMessageService,
    private router: Router,
  ) {}

  ngOnInit() {
    const snapshot: ActivatedRouteSnapshot = this.route.snapshot;
    this.passwordObject.uuid = snapshot.queryParams['id'];
    console.log(this.passwordObject);
    this.checkTokenValidation();
  }

  checkTokenValidation() {
    this.userPasswordService.checkCPTokenValidation(this.passwordObject.uuid).subscribe((res) => {
      console.log('result of check token validation ==>', res);
      // res?noop:this.router.navigate(['not-found']);
    });
  }

  getParameterByName(name, url?): string {
    if (!url) {
      url = window.location.href;
    }
    name = name.replace(/[\[\]]/g, '\\$&');
    const regex = new RegExp(`[?&]${name}(=([^&#]*)|&|#|$)`),
      results = regex.exec(url);
    if (!results) {
      return null;
    }
    if (!results[2]) {
      return '';
    }
    return decodeURIComponent(results[2].replace(/\+/g, ' '));
  }

  setNewPassword() {
    console.log(this.passwordObject);
    this.userPasswordService.resetPassword(this.passwordObject).subscribe(
      (res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Password changed successfully',
        );

        this.router.navigate(['login']);
      },
      (error) => {
        this.isWrongPassword = true;
      },
    );
  }

  validForm() {
    return (
      this.passwordObject.newPassword.length != 0 &&
      this.confirmPwd.length != 0 &&
      this.passwordObject.newPassword == this.confirmPwd &&
      this.passwordObject.newPassword.length >= 8 &&
      this.confirmPwd.length >= 8
    );
  }
}
