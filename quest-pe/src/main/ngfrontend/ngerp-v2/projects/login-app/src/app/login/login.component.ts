import { Component } from '@angular/core';
import { UserPasswordService } from '../services/user-password.service';
import { ActivatedRoute, ActivatedRouteSnapshot } from '@angular/router';
import { isNil } from 'lodash';
import { FeatureToggleService } from '../../../../../src/app/utils/services/feature-toggle.service';
import { CssService } from 'src/app/utils/services/css.service';
import { MessageService } from 'primeng/api';
import { SessionService } from '../services/session.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css', './app.quest-config-login.component.css'],
  providers: [UserPasswordService],
})
export class LoginComponent {
  loginSectionShown: boolean = true;
  resetPwdSectionShown: boolean = false;
  email: string = '';
  resetEmailSubmitted: boolean = false;
  tokenId: any = '';
  cssLoginConfig: any;
  passwordVisible = false;
  client: string = '';

  keycloakOauthUrl: string = null;

  constructor(
    private userPwdService: UserPasswordService,
    private sessionService: SessionService,
    private messageService: MessageService,
    private route: ActivatedRoute,
    private featureToggleService: FeatureToggleService,
    public cssService: CssService,
  ) {
  }

  ngOnInit() {
    this.route.queryParams.subscribe((params) => {
      if (params['client']) {
        this.client = params['client'];
        console.log('Client détecté :', this.client);
      }
    });
    let snapshot: ActivatedRouteSnapshot = this.route.snapshot;

    if (!isNil(snapshot.queryParams['wrongCredentials']) && snapshot.queryParams['wrongCredentials'] == 1) {
      this.messageService.add({
        key: 'notificationKey',
        severity: 'error',
        summary: 'Wrong Credentials',
        detail: 'Invalid username or password',
      });
    }

    if (!isNil(snapshot.queryParams['temporaryAccessExpired']) && snapshot.queryParams['temporaryAccessExpired'] == 1) {
      this.messageService.add({
        key: 'notificationKey',
        severity: 'error',
        summary: 'Account Locked',
        detail: 'Temporary access has expired',
      });
    }

    if (!isNil(snapshot.queryParams['unexistingOauthUser']) && snapshot.queryParams['unexistingOauthUser'] == 1) {
      this.messageService.add({
        key: 'notificationKey',
        severity: 'error',
        summary: 'User Not Found',
        detail: 'The user trying to log in is not registered in the application. Please contact your admin.',
      });
    }
    if (
      !isNil(snapshot.queryParams['temporaryAccessNotStarted']) &&
      snapshot.queryParams['temporaryAccessNotStarted'] == 1
    ) {
      this.messageService.add({
        key: 'notificationKey',
        severity: 'error',
        summary: 'Account Locked',
        detail: 'Temporary access has not started yet',
      });
    }
    if (!isNil(snapshot.queryParams['lockedAccount']) && snapshot.queryParams['lockedAccount'] == 1) {
      this.messageService.add({
        key: 'notificationKey',
        severity: 'error',
        summary: 'Account Locked',
        detail: 'User account is locked',
      });
    }

    if (
      !isNil(snapshot.queryParams['insufficientCredentials']) &&
      snapshot.queryParams['insufficientCredentials'] == 1
    ) {
      this.tokenId = snapshot.queryParams['tokenId'];
    }
    this.cssLoginConfig = this.cssService.getcssLoginConfig();
    this.getOauthUri();
  }

  resetPassword() {
    this.resetEmailSubmitted = true;
    if (this.validEmail()) {
      this.userPwdService.verifyEmail(this.email).subscribe((res) => {
        if (res['response'] == true) {
          this.userPwdService.sendResetPasswordUrl(this.email).subscribe(() => {
            this.messageService.add({
              key: 'notificationKey',
              severity: 'success',
              summary: 'Email Sent',
              detail: 'Check your inbox for the reset link',
            });
          });
        } else {
          this.messageService.add({
            key: 'notificationKey',
            severity: 'error',
            summary: 'Email not found',
            detail: 'No user is associated with this email address',
          });
        }
      });
    }
  }

  validEmail() {
    var re =
      /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
    return this.email.length != 0 ? re.test(String(this.email).toLowerCase()) : false;
  }

  isTokenInput(): boolean {
    let snapshot: ActivatedRouteSnapshot = this.route.snapshot;
    return !isNil(snapshot.queryParams['tokenId']);
  }

  togglePassword() {
    this.passwordVisible = !this.passwordVisible;
    const passwordField = document.getElementById('pwd-input');
    const type = passwordField.getAttribute('type') === 'password' ? 'text' : 'password';
    passwordField.setAttribute('type', type);
  }

  getOauthUri() {
    this.sessionService.getOauthUri().subscribe((res) => {
      this.keycloakOauthUrl = res?.keycloakOauthUri?.url;
    });
  }
}
