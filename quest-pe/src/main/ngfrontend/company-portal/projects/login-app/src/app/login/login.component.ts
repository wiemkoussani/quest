import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, ActivatedRouteSnapshot } from '@angular/router';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { FeatureToggleService } from '../../../../../src/app/utils/services/feature-toggle.service';
import { UserPasswordService } from '../services/user-password.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css', './app.quest-config-login.component.css'],
})
export class LoginComponent implements OnInit {
  loginSectionShown = true;
  resetPwdSectionShown = false;
  email = '';
  resetEmailSubmitted = false;

  constructor(
    private globalMessageService: GlobalMessageService,
    private route: ActivatedRoute,
    public featureToggleService: FeatureToggleService,
    private userPwdService: UserPasswordService,
  ) {}

  ngOnInit() {
    const snapshot: ActivatedRouteSnapshot = this.route.snapshot;
    if (!isNil(snapshot.queryParams['wrongCredentials']) && snapshot.queryParams['wrongCredentials'] == 1) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Invalid username or password',
        'Wrong Credentials',
      );
    }
    if (!isNil(snapshot.queryParams['lockedAccount']) && snapshot.queryParams['lockedAccount'] == 1) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'User account is locked',
        'Locked Account',
      );
    }
  }

  resetPassword() {
    this.resetEmailSubmitted = true;
    if (this.validEmail()) {
      this.userPwdService.verifyEmail(this.email).subscribe((res) => {
        if (res['response'] == true) {
          this.userPwdService.sendResetPasswordUrl(this.email).subscribe(() => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Check your inbox for the reset link',
              'Email Sent',
            );
          });
        } else {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'There is no user related to this email',
            'Email not found',
          );
        }
      });
    }
  }

  validEmail() {
    const re =
      /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
    return this.email.length != 0 ? re.test(String(this.email).toLowerCase()) : false;
  }
}
