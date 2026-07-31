import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { User } from '../../shared/models/user';
import { UserService } from '../../shared/services/user.service';
import { UserPassword } from '../models/user-password';
import { isNil } from 'lodash';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css'],
})
export class ProfileComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();

  user: User = new User();
  nameEdit: boolean = false;
  usernameEdit: boolean = false;
  emailEdit: boolean = false;
  validmail: boolean = true;
  pwEdit: boolean = false;
  newFN: string = '';
  newLN: string = '';
  newUN: string = '';
  newEmail: string = '';
  newUser: User = new User();
  usernameExist: boolean = false;
  emailExist: boolean = false;
  userPassword: UserPassword = new UserPassword();
  confirmedPwd: string;
  isWrongPassword: boolean = false;

  constructor(private userService: UserService) {}

  ngOnInit() {
    this.userService.getUser().subscribe((user) => {
      this.user.convertToUser(user);
    });
  }

  validateEmail() {
    var re =
      /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
    this.validmail = re.test(String(this.newUser.email).toLowerCase());
    return re.test(String(this.newUser.email).toLowerCase());
  }

  edit(field: string) {
    switch (field) {
      case 'Name': {
        this.nameEdit = !this.nameEdit;
        this.newUser.firstName = this.user.firstName;
        this.newUser.lastName = this.user.lastName;
        break;
      }
      case 'Username': {
        this.usernameExist = false;
        this.usernameEdit = !this.usernameEdit;
        this.newUser.login = this.user.login;
        break;
      }
      case 'Email': {
        this.emailExist = false;
        this.emailEdit = !this.emailEdit;
        this.newUser.email = this.user.email;
        break;
      }
      case 'PW': {
        this.isWrongPassword = false;
        this.userPassword = new UserPassword();
        this.confirmedPwd = undefined;
        this.pwEdit = !this.pwEdit;
      }
    }
  }

  save(field: string) {
    let aux: any = { ...this.user };
    switch (field) {
      case 'Name': {
        aux.firstName = this.newUser.firstName;
        aux.lastName = this.newUser.lastName;
        this.userService.updateUser(aux).subscribe((res) => {
          this.user.convertToUser(res);
          this.nameEdit = !this.nameEdit;
          this.dataChangeEvent.emit(`${res.firstName} ${res.lastName}`);
        });
        break;
      }
      case 'Username': {
        aux.login = this.newUser.login;
        this.userService.validateUsername(this.newUser.login).subscribe((res) => {
          if (res['alreadyExists'] == false) {
            this.usernameExist = false;
            this.userService.updateUser(aux).subscribe((res) => {
              this.user.convertToUser(res);
              this.usernameEdit = !this.usernameEdit;
            });
          } else {
            this.usernameExist = true;
          }
        });
        break;
      }
      case 'Email': {
        aux.email = this.newUser.email;
        this.userService.validateMail(this.newUser.email).subscribe((res) => {
          if (res['alreadyExists'] == false) {
            this.emailExist = false;
            this.userService.updateUser(aux).subscribe((res) => {
              this.user.convertToUser(res);
              this.emailEdit = !this.emailEdit;
            });
          } else {
            this.emailExist = true;
          }
        });
        break;
      }
      case 'PW': {
        this.userService.resetPassword(this.userPassword).subscribe(
          (res) => {
            this.userPassword = new UserPassword();
            this.confirmedPwd = '';
            this.pwEdit = !this.pwEdit;
          },
          (error) => {
            if (error.status == 400) {
              this.isWrongPassword = true;
            }
          },
        );
      }
    }
  }

  verif(field: string): boolean {
    switch (field) {
      case 'Name': {
        return this.newUser.firstName.length == 0 || this.newUser.lastName.length == 0;
      }
      case 'Username': {
        return this.newUser.login.length == 0;
      }
      case 'Email': {
        return this.newUser.email.length == 0 || !this.validmail;
      }
    }
  }

  validPwd(): boolean {
    return (
      !isNil(this.userPassword.currentPassword) &&
      !isNil(this.userPassword.newPassword) &&
      !isNil(this.confirmedPwd) &&
      this.userPassword.newPassword.length != 0 &&
      this.userPassword.currentPassword.length != 0 &&
      this.userPassword.newPassword == this.confirmedPwd
    );
  }

  windowParameters(): any {
    let options: any = {};
    options.width = 1000;
    options.height = 500;
    return options;
  }
}
