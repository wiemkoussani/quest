import { Component } from '@angular/core';
import { ActivatedRoute, ActivatedRouteSnapshot } from '@angular/router';
import { MessageService } from 'primeng/api';
import { isNil } from 'lodash';
import { UserPasswordService } from '../services/user-password.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css', './app.quest-config-login.component.css'],
  providers: [],
})
export class LoginComponent {
  loginSectionShown: boolean = true;
  resetPwdSectionShown: boolean = false;
  email: string = '';
  resetEmailSubmitted: boolean = false;
  tokenId: any;

  constructor(
    private userPwdService: UserPasswordService,
    private messageService: MessageService,
    private route: ActivatedRoute,
  ) {}

  ngOnInit(): void {
    this.tokenId = this.getParameterByName('tokenId');
    let snapshot: ActivatedRouteSnapshot = this.route.snapshot;
    if (!isNil(snapshot.queryParams['wrongCredentials']) && snapshot.queryParams['wrongCredentials'] == 1) {
      this.messageService.add({
        severity: 'error',
        summary: 'Wrong Credentials',
        detail: 'Invalid username or password',
      });
    }
    if (!isNil(snapshot.queryParams['lockedAccount']) && snapshot.queryParams['lockedAccount'] == 1) {
      this.messageService.add({ severity: 'error', summary: 'Locked Account', detail: 'User account is locked' });
    }
    if (
      !isNil(snapshot.queryParams['temporaryAccessExpired']) &&
      snapshot.queryParams['temporaryAccessExpired'] == 1
    ) {
      this.messageService.add({
        severity: 'error',
        summary: 'Temporary Access Expired',
        detail: 'User temporary access has expired',
      });
    }
    if (
      !isNil(snapshot.queryParams['temporaryAccessNotStarted']) &&
      snapshot.queryParams['temporaryAccessNotStarted'] == 1
    ) {
      this.messageService.add({
        severity: 'error',
        summary: 'Temporary Access Not Started',
        detail: 'User temporary access has not started yet',
      });
    }
    if (
      !isNil(snapshot.queryParams['insufficientCredentials']) &&
      snapshot.queryParams['insufficientCredentials'] == 1
    ) {
      this.tokenId = snapshot.queryParams['tokenId'];
    }
  }

  getParameterByName(name, url?): string {
    if (!url) url = window.location.href;
    name = name.replace(/[\[\]]/g, '\\$&');
    var regex = new RegExp(`[?&]${name}(=([^&#]*)|&|#|$)`),
      results = regex.exec(url);
    if (!results) return null;
    if (!results[2]) return '';
    return decodeURIComponent(results[2].replace(/\+/g, ' '));
  }

  resetPassword() {
    this.resetEmailSubmitted = true;
    if (this.validEmail()) {
      this.userPwdService.verifyEmail(this.email).subscribe((res) => {
        if (res['response'] == true) {
          this.userPwdService.sendResetPasswordUrl(this.email).subscribe(() => {
            this.messageService.add({
              severity: 'success',
              summary: 'Email Sent',
              detail: 'Check your inbox for the reset link',
            });
          });
        } else {
          this.messageService.add({
            severity: 'error',
            summary: 'Email not found',
            detail: 'There is no user related to this email',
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
}
