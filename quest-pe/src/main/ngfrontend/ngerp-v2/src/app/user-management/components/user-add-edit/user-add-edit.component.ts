import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { WindowConfig, ConfirmationDialogService } from 'window-lib';
import { UserPasswordService } from './../../../../../projects/login-app/src/app/services/user-password.service';
import { CustomWorkflow, NotificationStatusEnum, UserManagement, Role } from 'models-lib';
import { UsersService } from '../../services/users.services';
import { isNil } from 'lodash';
import { RolesService } from '../../services/roles.services';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { DealService } from 'src/app/deal/services/deal.service';

@Component({
  selector: 'app-user-add-edit',
  templateUrl: './user-add-edit.component.html',
  styleUrls: ['./user-add-edit.component.css'],
})
export class UserAddEditComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;
  user: UserManagement = new UserManagement();
  submitted: Boolean = false;
  edit: Boolean = false;
  alreadyExists: Boolean = false;
  alreadyExistsUserName: Boolean = false;
  roleList: any[] = [];
  userPositions: any[] = [];
  userSubSidiaries: any[] = [];
  offices: any[] = [];
  editUserMode: boolean = false;
  resetEmailSubmitted: boolean;
  email: string = '';
  username: string;
  langs: string[] = ['English', 'French'];
  output: string[];
  allCustomWorkflow: CustomWorkflow[];
  emailRegex = /^[a-z0-9._%+-À-ÖØ-öø-ÿ]+@[a-z0-9.-À-ÖØ-öø-ÿ]+\.[a-z]{2,}$/i;
  isMultipleSubSidiary: boolean = false;
  isCurrentUserSuperAdmin: boolean = false;
  constructor(
    private globalMessageService: GlobalMessageService,
    private usersService: UsersService,
    private rolesService: RolesService,
    private userPwdService: UserPasswordService,
    private confirmationDialogService: ConfirmationDialogService,
    private dealService: DealService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private UsersServices: UsersService,
  ) {
    super(sharedService);
    this.UsersServices.isMultipleSubSidiary().subscribe((res) => (this.isMultipleSubSidiary = res));
  }

  ngOnInit() {
    if (!isNil(this.data)) {
      this.user = this.data.user;
      this.editUserMode = this.data.editUserMode;
      this.edit = true;
      this.email = this.user.email;
      this.username = this.user.login;
    }
    this.getCurrentUser();
    this.getUserParameters();
    this.getCustomWorkflows();
  }

  validateEmail() {
    if (this.user.email != null) {
      if (this.user.email.length > 0) {
        this.usersService.checkValidUserEmail(this.user.email).subscribe((res) => {
          this.alreadyExists = res.alreadyExists;
        });
      }
    }
  }

  validateUserName() {
    if (this.user.login != null) {
      if (this.user.login.length > 0) {
        this.usersService.userNameValidation(this.user.login).subscribe((res) => {
          this.alreadyExistsUserName = res.alreadyExists;
        });
      }
    }
  }

  omitSpecialChar(event) {
    var k;
    k = event.charCode;
    return k == 45 || k == 46 || k == 95 || (63 < k && k < 91) || (47 < k && k < 58) || (k < 123 && k > 96);
  }

  validateMail() {
    var re =
      /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
    return re.test(String(this.user.email).toLowerCase());
  }

  validSave(): boolean {
    return (
      !isNil(this.user.firstName) &&
      !(this.user.firstName == '') &&
      !isNil(this.user.lastName) &&
      !(this.user.lastName == '') &&
      !isNil(this.user.login) &&
      !(this.user.login == '') &&
      this.validateMail() &&
      !this.alreadyExists &&
      !this.alreadyExistsUserName &&
      !isNil(this.user.roles) &&
      this.user.roles.length != 0
    );
  }

  selectDefaultValues() {
    if (isNil(this.data)) {
      this.userPositions.forEach((position: any) => {
        if (position.defaultValue) {
          this.user.position = position;
        }
      });
    }
  }

  save(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    if (this.edit) {
      this.usersService.postUser(this.user).subscribe(
        (res) => {
          this.dataChangeEvent.emit(res);
          this.closeEvent.emit();
          console.log('user edit successfully.', res);
        },
        (error) => {
          console.log(`An error occurred while saving.${error}`);
        },
      );
    } else {
      console.log('this.newuser---->', this.user);
      this.usersService.addUser(this.user).subscribe(
        (res) => {
          this.dataChangeEvent.emit(res);
          this.closeEvent.emit();
          console.log('user edit successfully.', res);
        },
        (error) => {
          console.log(`An error occurred while saving.${error}`);
        },
      );
    }
  }

  cancel() {
    this.closeEvent.emit();
  }

  getUserParameters() {
    this.rolesService.getUserParameters().subscribe((res) => {
      this.offices = res.offices;
      this.userPositions = res.positions;
      this.userSubSidiaries = res.userSubSidiary;
      this.selectDefaultValues();
      res.staticRoles.map((rolesList) => {
        // if (rolesList.roleDto == "Super Admin") {
        //   return
        // }
        let convertedRoles: Role = new Role();
        convertedRoles = convertedRoles.convertRole(rolesList);
        this.roleList.push(convertedRoles);
      });
    });
  }
  getCustomWorkflows() {
    this.dealService.getSnapshotFilterParameters().subscribe((res) => {
      this.allCustomWorkflow = res.customWorkflows;
    });
  }
  getCurrentUser() {
    this.usersService.getCurrentUser().subscribe((currentUser) => {
      this.isCurrentUserSuperAdmin = currentUser.superAdmin;
    });
  }
  toggleUserStatus() {
    this.user.disabled = !this.user.disabled;

    this.usersService.toggleUserStatus(this.user).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        this.user.disabled ? 'User disabled successfully' : 'User enabled successfully',
        'User Status',
      );
    });
  }
  resetPassword() {
    console.log(this.email);

    this.resetEmailSubmitted = true;
    if (this.validEmail()) {
      this.confirmationDialogService
        .displayConfirmModal(
          `Do you really want to send a reset password URL to ${this.user.firstName} ${this.user.lastName}`,
        )
        .subscribe(() => {
          this.userPwdService.verifyEmail(this.email).subscribe((res) => {
            if (res['response'] == true) {
              this.userPwdService.sendResetPasswordUrl(this.email).subscribe(() => {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Success,
                  `The user ${this.user.firstName} ${this.user.lastName}has received the reset link`,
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
        });
    }
  }

  validEmail() {
    var re =
      /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
    return this.email.length != 0 ? re.test(String(this.email).toLowerCase()) : false;
  }

  sendNewCredentials() {
    let config: WindowConfig;
    config = new WindowConfig(500, 200);
    config.sendNewCredentials = true;
    config.title = 'CONFIRM';
    console.log(config);

    console.log('send new credentials !');
    this.confirmationDialogService
      .displayConfirmModal(
        `Do you really want to send new credentials to ${this.user.firstName} ${this.user.lastName}`,
        config,
      )
      .subscribe(() => {
        this.usersService.sendNewCredentials(this.user).subscribe(() => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            `The user ${this.user.firstName} ${this.user.lastName} has received the new credentials`,
            'Email Sent',
          );
        });
      });
  }

  search(event) {
    this.output = this.langs.filter((c) => c.startsWith(event.query));
  }
  // activateOauth() {
  //   this.usersService.addOktaUser(this.user).subscribe(() => {
  //     this.globalMessageService.customNotificationPopupGenerator(
  //       NotificationStatusEnum.Success,
  //       `The user ${this.user.firstName} ${this.user.lastName} has activated Okta Oauth`,
  //       'Okta Oauth Activated',
  //     );
  //   });
  // }
}
