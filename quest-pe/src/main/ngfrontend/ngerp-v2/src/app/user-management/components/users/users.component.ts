import { TranslateService } from '@ngx-translate/core';
import { Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { SelectItem } from 'primeng/api';
import { UsersService } from '../../services/users.services';
import { RolesService } from '../../services/roles.services';
import { Table } from 'primeng/table';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { FilterService, ImgUtilsService, LARGE, TableDirective } from 'utils-lib';
import { UserAddEditComponent } from '../user-add-edit/user-add-edit.component';
import { EDIT_USER_CONFIG, TableConfig, USER_HISTORY_CONFIG } from '../../user-management.config';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { shareReplay, takeUntil } from 'rxjs/operators';
import { Observable, Subject } from 'rxjs';
import { EntityAuditEnum, NotificationStatusEnum, TableFilterConfig, TableUtil, UserManagement } from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { SafeUrl } from '@angular/platform-browser';
import { UserHistoryComponent } from '../user-history/user-history.component';
import { OverlayPanel } from 'primeng/overlaypanel';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { UserManagementComponent } from '../user-profile/user-profile.component';
import { ActiveSessionsComponent } from '../active-sessions/active-sessions.component';
import { GlobalDeleteService } from '../../../utils/services/global-delete.service';
import { CurrentSubscriptionServiceDestroyer } from '../../../utils/services/rxjs-subscription-cleaner/current-subscription-service-destroyer.service';

@Component({
  selector: 'app-users',
  templateUrl: './users.component.html',
  styleUrls: ['./users.component.css'],
  providers: [UsersService, RolesService, CurrentSubscriptionServiceDestroyer],
})
export class UsersComponent implements OnInit, OnDestroy {
  @ViewChild('tableUser', { static: true }) table: Table;
  data: any;
  user: UserManagement = new UserManagement();
  users: UserManagement[];
  cols: any[];
  display: boolean = false;
  newUser: UserManagement;
  userToEdit: UserManagement;
  validmail: boolean = false;
  roleList: any[];
  filteredRole: SelectItem[];
  dialogTitle: string;
  edit: boolean = false;
  selectedCurrency: number;
  totalRecords: number = 0;
  listToLock: UserManagement[];
  destroyed$: Subject<{}> = new Subject();
  filterFields: any[] = ['fullName', 'login', 'email'];
  filterConfig: TableFilterConfig = new TableFilterConfig();
  tableDirective: TableDirective;
  tableUtil = new TableUtil(
    this.UsersServices.loadUserPage,
    this.UsersServices.getUsersTableColumns,
    TableConfig.converter,
    TableConfig.getFieldMapping(),
  );
  componentName: any;
  cache: Map<number, SafeUrl> = new Map<number, SafeUrl>();
  profilePictureObservables = new Map<number, Observable<SafeUrl>>();

  constructor(
    private UsersServices: UsersService,
    private rolesService: RolesService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private translateService: TranslateService,
    private confirmationDialogService: ConfirmationDialogService,
    private filterService: FilterService,
    private globalMessageService: GlobalMessageService,
    private imgUtilsService: ImgUtilsService,
    private permissionService: PermissionService,
    private destroyer: CurrentSubscriptionServiceDestroyer,
    public featureToggleService: FeatureToggleService,
    public globalDeleteService: GlobalDeleteService,
  ) {
    this.users = [];
    this.listToLock = [];
    this.roleList = [];
    this.newUser = new UserManagement();
    let translateData;
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    translateService.get('USER_MANAGER').subscribe((res) => {
      translateData = res;
    });
    this.cols = [
      { field: 'fullName', header: translateData.NAME },
      { field: 'login', header: translateData.USERNAME },
      { field: 'email', header: 'Email' },
    ];
  }

  ngOnInit() {
    this.filterConfig.setConfig(this.table, this.users, this.filterFields);
    if (this.data?.ruleId) {
      this.UsersServices.ruleId = this.data.ruleId;
    }
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.refresh();
      });
  }

  ngOnDestroy(): void {
    this.destroyer.cleanSubscription();
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  handleChange(user: UserManagement) {
    this.confirmationDialogService
      .displayConfirmModal(`Do you really want to ${user.enabled ? 'lock' : 'unlock'} this user ?`)
      .subscribe(() => {
        this.UsersServices.putlockUser([user]).subscribe((res) => {
          user.enabled = !user.enabled;
          this.refresh();
        });
      });
  }

  delete(user: UserManagement) {
    if (this.hasPermission('removeUser')) {
      this.confirmationDialogService.displayConfirmModal('Do you want to delete this user ?').subscribe(() => {
        this.UsersServices.verifieUserExistence(user.id).subscribe((res) => {
          if (res.exist) {
            this.confirmationDialogService.displayAlertModal('You can not delete this user');
          } else {
            this.UsersServices.deleteUser(user.id).subscribe(
              (res) => {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Success,
                  'User deleted successfully',
                  'Success',
                );
                this.refresh();
              },
              (error) => {
                console.log(`An error occurred while deleting.${error}`);
              },
            );
          }
        });
      });
    } else {
      this.confirmationDialogService.displayAlertModal('You do not have permission to delete user');
    }
  }

  editUser(entity: UserManagement) {
    let windowConf = { ...EDIT_USER_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.editUser;
    if (this.hasPermission('updateProfile')) {
      this.user.roles = [];
      let data: any;
      data = { user: entity, editUserMode: true };
      this.windowService
        .openWindowDeprecated(
          UserManagementComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_USER),
        )
        .then((window) => {
          window.onDataChange.subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'User saved',
              'Success',
            );
            this.refresh();
          });
        });
    } else {
      this.confirmationDialogService.displayAlertModal('You do not have permission to edit user');
    }
  }

  viewHistory(user: UserManagement) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: user, entityName: EntityAuditEnum.User };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  addUser() {
    let windowConf = { ...EDIT_USER_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addUser;
    if (this.hasPermission('addUser')) {
      this.windowService
        .openWindowDeprecated(
          UserAddEditComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.ADD_USER),
        )
        .then((window) => {
          window.onDataChange.subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Success, 'User saved');
            this.refresh();
          });
        });
    } else {
      this.confirmationDialogService.displayAlertModal('You do not have permission to add user');
    }
  }

  getPage(event) {
    if (event.first == 0) {
    } else {
      let curr: number;
      if (this.selectedCurrency != undefined) {
        curr = this.selectedCurrency;
      }
      this.UsersServices.getUserList(event.first / 10 + 1, 10).subscribe((res) => {
        this.setPage(res['results'], event.first / 10 + 1);
      });
    }
  }

  setPage(data, page) {
    let index: number = (page - 1) * 10;
    if (this.users[index] == undefined) {
      data.map((userList) => {
        let convertedUser: UserManagement = new UserManagement();
        convertedUser = convertedUser.convertUserListDTO(userList);
        this.users[index] = convertedUser;
        index++;
      });
    }
  }

  viewUserHistory(user: UserManagement) {
    let windowConf = { ...USER_HISTORY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.userHistory;
    var data = { user };
    this.windowService
      .openWindow(
        UserHistoryComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.USER_HISTORY),
      )
      .then(() => {});
  }

  refresh() {
    this.tableDirective.totalRecords = 0;
    this.tableDirective.currentPage.pageNumber = this.tableDirective.table.first / 20 + 1;
    this.tableDirective.getPage(this.tableDirective.currentPage).subscribe((res) => {
      this.tableDirective.totalRecords = res['count'];
    });
  }

  getUserProfilePicture(imageId: any) {
    if (this.profilePictureObservables.has(imageId)) {
      return this.profilePictureObservables.get(imageId);
    }
    const observable = this.imgUtilsService.loadImageAndCache(imageId, this.cache).pipe(
      shareReplay(1), // Ensures the Observable is shared and cached
    );
    this.profilePictureObservables.set(imageId, observable);
    return observable;
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  viewUserActiveSessions(user: any) {
    this.openActiveSessionsWindow(user.login);
  }

  viewAllActiveSessions() {
    this.openActiveSessionsWindow(null);
  }

  openActiveSessionsWindow(data) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.activeSessions;
    this.windowService
      .openWindowDeprecated(
        ActiveSessionsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Active Sessions'),
      )
      .then((editorWindow) => {
        editorWindow.onDataChange.subscribe(() => {});
      });
  }
}
