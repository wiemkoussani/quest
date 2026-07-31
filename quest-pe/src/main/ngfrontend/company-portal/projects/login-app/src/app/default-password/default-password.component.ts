import { Component, OnInit } from '@angular/core';
import { ActivatedRouteSnapshot, ActivatedRoute, Router } from '@angular/router';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { DefaultPassword } from '../models/default-password';
import { UserPasswordService } from '../services/user-password.service';

@Component({
  selector: 'app-default-password',
  templateUrl: './default-password.component.html',
  styleUrls: ['./default-password.component.css'],
})
export class DefaultPasswordComponent implements OnInit {
  passwordObject: DefaultPassword = new DefaultPassword();
  confirmPwd: string = '';
  isWrongPassword: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private globalMessageService: GlobalMessageService,
    private userPasswordService: UserPasswordService,
    private router: Router,
  ) {}

  ngOnInit() {
    let snapshot: ActivatedRouteSnapshot = this.route.snapshot;
    this.passwordObject.login = snapshot.queryParams['login'];
  }

  setNewPassword() {
    this.userPasswordService.resetFirstPassword(this.passwordObject).subscribe(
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
      this.passwordObject.currentPassword.length != 0 &&
      this.passwordObject.newPassword.length >= 8 &&
      this.confirmPwd.length >= 8
    );
  }
}
