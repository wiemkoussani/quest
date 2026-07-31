import { Component, OnInit } from '@angular/core';
import { ActivatedRouteSnapshot, ActivatedRoute, Router } from '@angular/router';
import { DefaultPassword } from '../models/default-password';
import { UserPasswordService } from '../services/user-password.service';
import { MessageService } from 'primeng/api';
import { ResetPassword } from '../models/reset-password';
import { noop } from 'rxjs';

@Component({
  selector: 'app-reset-password',
  templateUrl: './reset-password.component.html',
  styleUrls: ['./reset-password.component.css'],
})
export class ResetPasswordComponent implements OnInit {
  passwordObject: ResetPassword = new ResetPassword();
  confirmPwd: string = '';
  isWrongPassword: boolean = false;
  isValid: boolean = true;
  constructor(
    private route: ActivatedRoute,
    private userPasswordService: UserPasswordService,
    private messageService: MessageService,
    private router: Router,
  ) {}

  ngOnInit() {
    let snapshot: ActivatedRouteSnapshot = this.route.snapshot;
    this.passwordObject.uuid = snapshot.queryParams['id'];
    console.log(this.passwordObject);
    this.checkTokenValidation();
  }

  checkTokenValidation() {
    this.userPasswordService.checkIPTokenValidation(this.passwordObject.uuid).subscribe((res) => {
      console.log('result of check token validation ==>', res);
      // res?noop:this.router.navigate(['not-found']);
    });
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

  setNewPassword() {
    console.log(this.passwordObject);
    this.userPasswordService.resetPassword(this.passwordObject).subscribe(
      (res) => {
        this.messageService.add({
          severity: 'success',
          summary: 'Password changed successfully',
        });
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
