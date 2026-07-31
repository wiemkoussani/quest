import { ChangeDetectorRef, Component, EventEmitter, OnInit, Output } from '@angular/core';
import {
  CustomWorkflow,
  Document,
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
  UserManagement,
} from 'models-lib';
import { ProfileService } from '../../services/profile.service';
import { noop } from 'rxjs';
import { UserProfile } from '../../models/user-profile';
import { isNil } from 'lodash';
import { PasswordState } from '../../models/password-state';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { ImgUtilsService, LARGE } from 'utils-lib';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { UsersService } from '../../services/users.services';
import { DealService } from 'src/app/deal/services/deal.service';
import { PasswordPolicySettingsService } from '../../../parameters/services/password-policy-settings.service';
import { PasswordPolicySettings } from 'src/app/parameters/models/password-policy-settings';
import { TranslateService } from '@ngx-translate/core';
import { INTRO_CONFIG_ADMINISTRATION, WindowConfigService, WindowService } from 'window-lib';
import { ActiveSessionsComponent } from '../active-sessions/active-sessions.component';

enum UserField {
  NAME = 'NAME',
  USERNAME = 'USERNAME',
  EMAIL = 'EMAIL',
  PASSWORD = 'PASSWORD',
  LANGUAGE = 'LANGUAGE',
  WORKFLOW = 'WORKFLOW',
  INACTIVITY_SECONDS = 'INACTIVITY_SECONDS',
}

@Component({
  selector: 'app-user-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css'],
})
export class ProfileComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  userField = UserField;
  user: UserManagement = new UserManagement();
  passwordState: PasswordState = new PasswordState();
  selectedField: UserField;
  profileUser: UserProfile = new UserProfile();
  editMode: boolean = false;
  saveByField: Map<UserField, any> = new Map();
  langs: string[] = ['English', 'French'];
  output: string[];
  profilePicture: string | ArrayBuffer;
  profilePictureDoc: Document;
  profilePics: any[] = [];
  allCustomWorkflow: CustomWorkflow[];
  alreadyExistsUserName: boolean = false;
  passwordSettings = new PasswordPolicySettings();
  passwordErrors: String[] = [];
  translateData: any;
  lockedOptions: any[];

  constructor(
    private globalMessageService: GlobalMessageService,
    private usersService: UsersService,
    private profileService: ProfileService,
    private imgUtilsService: ImgUtilsService,
    private notificationService: NotificationService,
    private dealService: DealService,
    private passwordSettingsService: PasswordPolicySettingsService,
    private changeDetectorRef: ChangeDetectorRef,
    private translateService: TranslateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    this.saveByField.set(UserField.NAME, this.saveName);
    this.saveByField.set(UserField.USERNAME, this.saveUsername);
    this.saveByField.set(UserField.EMAIL, this.saveEmail);
    this.saveByField.set(UserField.PASSWORD, this.savePassword);
    this.saveByField.set(UserField.LANGUAGE, this.saveLanguage);
    this.saveByField.set(UserField.WORKFLOW, this.saveWorkflow);
    this.saveByField.set(UserField.INACTIVITY_SECONDS, this.saveInactivityMinutes);
    this.translateService.get('USER_PROFILE').subscribe((res) => (this.translateData = res));
  }

  ngOnInit() {
    this.getUser();
    this.getCustomWorkflows();
    this.getPasswordSettings();
    this.initLockedOptions();
  }

  getCustomWorkflows() {
    this.dealService.getSnapshotFilterParameters().subscribe((res) => {
      this.allCustomWorkflow = res.customWorkflows;
    });
  }

  getUser() {
    this.profileService.getUser().subscribe((res) => {
      if (res.language === null) {
        res.language = 'English';
      }
      this.user = res;
      console.log(this.user);
      this.user.fullName = `${this.user.firstName} ${this.user.lastName}`;
      this.setProfilePicture(this.user);
      this.updateProfileUserLockScreen();
      if (this.user?.imageDto != null) {
        let reader = new FileReader();
        reader.addEventListener(
          'load',
          () => {
            this.profilePicture = reader.result;
          },
          false,
        );
        this.imgUtilsService.getProfilePictureFromService(this.user.imageDto.id, reader);
      }
    });
  }

  getPasswordSettings() {
    this.passwordSettingsService.getPasswordPolicySettings().subscribe((res) => {
      if (res != null) this.passwordSettings = res;
    });
  }

  setProfilePicture(user: any) {
    if (user.imageDto != null) {
      this.profilePics.push(user.imageDto);
    }
  }

  handleUserProfilePicture(event) {
    this.profilePicture = event?.croppedImage;
    this.profilePictureDoc = event?.imageDto;
    this.user.imageDto = this.profilePictureDoc ?? null;
    let data = { event: 'IMAGE_CHANGE', user: this.user };
    this.dataChangeEvent.emit(data);
  }

  edit(field: UserField, canceled?: boolean) {
    this.editMode = this.selectedField == field ? !this.editMode : true;
    canceled ? (this.selectedField = null) : (this.selectedField = field);
    switch (field) {
      case this.userField.NAME: {
        this.profileUser.firstName = this.user.firstName;
        this.profileUser.lastName = this.user.lastName;
        break;
      }
      case this.userField.USERNAME: {
        this.profileUser.userName = this.user.login;
        break;
      }
      case this.userField.EMAIL: {
        this.profileUser.email = this.user.email;
        break;
      }
      case this.userField.PASSWORD: {
        canceled ? this.initializePwd() : this.initializeFieldValidations();
        break;
      }
      case this.userField.LANGUAGE: {
        this.profileUser.language = this.user.language;
        break;
      }
      case this.userField.INACTIVITY_SECONDS: {
        this.profileUser.lockScreenInactivityDuration = this.user.lockScreenInactivityDuration;
        break;
      }
    }
  }

  initializePwd() {
    this.profileUser.newPassword = '';
    this.profileUser.currentPassword = '';
    this.profileUser.confirmedPassword = '';
  }

  initializeFieldValidations() {
    this.passwordState = new PasswordState();
  }

  save() {
    this.saveByField.get(this.selectedField)();
  }

  invalidField(): boolean {
    switch (this.selectedField) {
      case this.userField.NAME: {
        return this.profileUser.firstName.length == 0 || this.profileUser.lastName.length == 0;
      }
      case this.userField.USERNAME: {
        return this.profileUser.userName.length == 0;
      }
      case this.userField.EMAIL: {
        return this.profileUser.email.length == 0;
      }
      case this.userField.PASSWORD: {
        return isNil(this.profileUser.newPassword) ||
          isNil(this.profileUser.confirmedPassword) ||
          isNil(this.profileUser.currentPassword)
          ? true
          : !(
              this.profileUser.newPassword == this.profileUser.confirmedPassword &&
              this.profileUser.currentPassword.length != 0
            );
      }
      case this.userField.LANGUAGE: {
        return this.profileUser.language.length == 0;
      }
      case this.userField.INACTIVITY_SECONDS: {
        return (
          this.profileUser.lockScreenInactivityDuration == 0 || this.profileUser.lockScreenInactivityDuration == null
        );
      }
    }
  }

  onPWChange(field) {
    field == 'CurrentPassword' ? (this.passwordState.incorrectCurrentPassword = false) : noop();
    field == 'NewPassword' ? (this.passwordState.unchangedPassword = false) : noop();
  }

  omitSpecialChar(event) {
    var k;
    k = event.charCode;
    return k == 45 || k == 95 || (63 < k && k < 91) || (47 < k && k < 58) || (k < 123 && k > 96);
  }

  saveName = () => {
    this.user.firstName = this.profileUser.firstName;
    this.user.lastName = this.profileUser.lastName;
    this.user.fullName = `${this.user.firstName} ${this.user.lastName}`;
    this.editMode = !this.editMode;
    this.profileService.postUser(this.user).subscribe((res) => {
      this.notificationService.user.firstName = this.user.firstName;
      this.notificationService.user.lastName = this.user.lastName;
      this.notificationService.user.fullName = this.user.fullName;
    });
  };

  saveUsername = () => {
    if (this.alreadyExistsUserName) return;
    this.user.login = this.profileUser.userName;
    this.editMode = !this.editMode;
    this.profileService.postUser(this.user).subscribe((res) => {
      this.notificationService.user.login = this.user.login;
      this.dataChangeEvent.emit('USERNAME_CHANGE');
    });
  };

  validateUserName() {
    if (this.profileUser.userName != null) {
      if (this.user.login.length > 0) {
        this.usersService.userNameValidation(this.profileUser.userName).subscribe((res) => {
          this.alreadyExistsUserName = res.alreadyExists;
        });
      }
    }
  }

  saveLanguage = () => {
    this.user.language = this.profileUser.language;
    this.editMode = !this.editMode;
    this.profileService.postUser(this.user).subscribe((res) => {
      this.notificationService.user.language = this.user.language;
    });
    if (this.user.language === 'French') {
      localStorage.setItem('lang', 'fr');
    } else {
      localStorage.setItem('lang', 'en');
    }
    window.location.reload();
  };
  saveWorkflow = () => {
    this.user.customWorkflow = this.profileUser.customWorkflow;
    this.editMode = !this.editMode;
    this.profileService.postUser(this.user).subscribe((res) => {
      this.notificationService.user.customWorkflow = this.user.customWorkflow;
    });
  };

  saveInactivityMinutes = () => {
    this.user.lockScreenEnabled = this.profileUser.lockScreenEnabled;
    this.user.lockScreenInactivityDuration = this.profileUser.lockScreenInactivityDuration;
    this.editMode = !this.editMode;
    this.profileService.postUser(this.user).subscribe((res) => {
      this.notificationService.user.lockScreenEnabled = this.user.lockScreenEnabled;
      this.notificationService.user.lockScreenInactivityDuration = this.user.lockScreenInactivityDuration;
      this.notificationService.userInactivityUpdate.next(null);
    });
  };

  saveEmail = () => {
    this.user.email = this.profileUser.email;
    this.editMode = !this.editMode;
    this.profileService.postUser(this.user).subscribe((res) => {
      this.notificationService.user.email = this.user.email;
    });
  };

  savePassword = () => {
    this.passwordState = new PasswordState();
    this.profileService
      .putResetPassword({
        currentPassword: this.profileUser.currentPassword,
        newPassword: this.profileUser.newPassword,
      })
      .subscribe(
        (res) => {
          if (!isNil(res) && res.length > 0) {
            this.handlePasswordErrors(res);
            return;
          }
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Info,
            this.translateData.PASSWORD_UPDATED_SUCCESSFULLY,
            this.translateData.EDIT_PASSWORD,
          );
          this.initializePwd();
          this.editMode = !this.editMode;
        },
        (error) => {
          if (error.status == 400) {
            this.passwordState.incorrectCurrentPassword = true;
          }
          if (error.status == 404) {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'User not found',
              this.translateData.EDIT_PASSWORD,
            );
          }
          if (error.status == 409) {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              this.translateData.UNCHANGED_PASSWORD,
              this.translateData.EDIT_PASSWORD,
            );
            this.passwordState.unchangedPassword = true;
          }
        },
      );
  };

  handlePasswordErrors(errorsCodes: any[]) {
    this.passwordErrors = [];
    if (errorsCodes.includes('password.length')) {
      this.passwordErrors.push(
        `${this.translateData.PASSWORD_MUST_CONTAIN} ${this.passwordSettings.minLength} ${this.translateData.CHARACTERS} ${this.translateData.AND_AT_MOST} ${this.passwordSettings.maxLength} ${this.translateData.CHARACTERS}`,
      );
    }
    if (errorsCodes.includes('password.uppercase')) {
      this.passwordErrors.push(`${this.translateData.PASSWORD_MUST_CONTAIN} ${this.translateData.UPPERCASE_LETTER}`);
    }
    if (errorsCodes.includes('password.lowercase')) {
      this.passwordErrors.push(`${this.translateData.PASSWORD_MUST_CONTAIN} ${this.translateData.LOWER_LETTER}`);
    }
    if (errorsCodes.includes('password.number')) {
      this.passwordErrors.push(`${this.translateData.PASSWORD_MUST_CONTAIN} ${this.translateData.ONE_NUMBER}`);
    }
    if (errorsCodes.includes('password.specialCharacter')) {
      this.passwordErrors.push(`${this.translateData.PASSWORD_MUST_CONTAIN} ${this.translateData.SPECIAL_CHARACTER}`);
    }
    if (errorsCodes.includes('password.passwordReuse')) {
      this.passwordErrors.push(
        this.translateData.PASSWORD_REUSE_LAST` ${this.passwordSettings.lastPasswordsNotReusedCount} ` +
          this.translateData.PASSSWORDS,
      );
    }
    this.changeDetectorRef.detectChanges();
  }

  search(event) {
    this.output = this.langs.filter((c) => c.startsWith(event.query));
  }

  update() {
    this.profileService.postUser(this.user).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.PROFILE,
        );
        this.notificationService.user.lockScreenEnabled = this.user.lockScreenEnabled;
        this.dataChangeEvent.emit(this.user);
        this.closeEvent.emit('close');
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.PROFILE,
        );
      },
    );
  }

  updateProfileUserLockScreen() {
    this.profileUser.lockScreenEnabled = this.user.lockScreenEnabled;
  }

  updateUserLockScreen() {
    this.user.lockScreenEnabled = this.profileUser.lockScreenEnabled;
  }

  private initLockedOptions() {
    this.lockedOptions = [
      { label: this.translateData.SCREEN_LOCK_ENABLE, value: true, icon: 'pi pi-lock' },
      { label: this.translateData.SCREEN_LOCK_DISABLE, value: false, icon: 'pi pi-lock-open' },
    ];
  }

  viewCurrentUserActiveSessions() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.activeSessions;
    this.windowService
      .openWindowDeprecated(
        ActiveSessionsComponent,
        this.user.login,
        this.windowConfigService.createConfig(windowConf, 'Active Sessions'),
      )
      .then((editorWindow) => {
        editorWindow.onDataChange.subscribe(() => {});
      });
  }
}
