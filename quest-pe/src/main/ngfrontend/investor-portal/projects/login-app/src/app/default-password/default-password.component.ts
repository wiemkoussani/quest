import { Component } from '@angular/core';
import { DefaultPassword } from '../models/default-password';
import { ActivatedRoute, Router, ActivatedRouteSnapshot } from '@angular/router';
import { UserPasswordService } from '../services/user-password.service';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'default-password',
  templateUrl: './default-password.component.html',
  styleUrls: ['./default-password.component.css'],
  providers: [UserPasswordService],
})
export class DefaultPasswordComponent {
  passwordObject: DefaultPassword = new DefaultPassword();
  confirmPwd: string = '';
  isWrongPassword: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private userPasswordService: UserPasswordService,
    private messageService: MessageService,
    private router: Router,
  ) {}

  ngOnInit() {
    let snapshot: ActivatedRouteSnapshot = this.route.snapshot;
    this.passwordObject.login = snapshot.queryParams['login'];
    console.log(this.passwordObject);
  }

  setNewPassword() {
    this.userPasswordService.resetFirstPassword(this.passwordObject).subscribe(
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
      this.passwordObject.currentPassword.length != 0 &&
      this.passwordObject.newPassword.length >= 8 &&
      this.confirmPwd.length >= 8
    );
  }
}
