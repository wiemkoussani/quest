import { TranslateService } from '@ngx-translate/core';
import { Component, OnInit, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { UserProfile } from '../../models/user';
import { AddUserProfileComponent } from '../add-user-profile/add-user-profile.component';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { ProfilesService } from '../../services/profiles.service';
import { ADD_USER_PROFILE_CONFIG } from '../../profile.config';
import {
  ComponentIdentifierForVisibilityEnum,
  NotificationStatusEnum,
  STableConfig,
  TableColumn,
  EntityAuditEnum,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FilterService } from 'utils-lib';
import { isNil } from 'lodash';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { TableColumnProfileService } from '../../services/table-column-profile.service';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
@Component({
  selector: 'app-user-profile',
  templateUrl: './user-profile.component.html',
  styleUrls: ['./user-profile.component.css'],
})
export class UserProfileComponent implements OnInit {
  @ViewChild('tb', { static: false }) table: Table;
  users: UserProfile[] = [];
  roles: any[] = [];
  totalRecords: number;
  filterFields = ['name', 'description', 'roles'];
  componentName: any;
  tableColumns = TableColumnProfileService.getUserTableColumns();

  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: true,
    includeSort: true,
    isNoRecordsVisible: false,
    maxHeight: '300px',
    isSearchEnabled: true,
  };
  constructor(
    private profileService: ProfilesService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,

    private windowService: WindowService,
    private permissionService: PermissionService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
    private filterService: FilterService,
    public featureToggleService: FeatureToggleService,
  ) {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.USER_PROFILE,
      this.tableColumns,
    );
    this.refreshPage();
  }
  updateUserProfileTableColumns(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.USER_PROFILE)
      .subscribe();
  }
  hasPermission(operation: string) {
    return this.permissionService.hasPermission(operation);
  }

  refreshPage() {
    this.users = [];
    this.profileService.getUserProfiles().subscribe((res) => {
      this.totalRecords = res['count'];
      this.users = [...res.results];
    });
  }

  edit(user?: UserProfile) {
    let windowConf = { ...ADD_USER_PROFILE_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addUser;
    let data: any = null;
    let title = this.componentName.ADD_USER_PROFILE;
    if (!isNil(user)) {
      title = this.componentName.EDIT_USER_PROFILE;
      data = {};
      data.user = user;
    }
    // if (this.hasPermission('addCompany')) {
    this.windowService
      .openWindowDeprecated(AddUserProfileComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'User Profile saved',
            'Success',
          );
          this.refreshPage();
        });
      });
  }

  viewHistory(user?: UserProfile) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: user, entityName: EntityAuditEnum.USER_PROFILE };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  addUserProfile() {
    this.edit();
  }

  delete(user: UserProfile) {
    if (this.hasPermission('deleteCompanyProfile')) {
      this.confirmationDialogService.displayConfirmModal('Do you want to delete this Company Profile').subscribe(() => {
        this.profileService.deleteUserProfile(user.id).subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Company Profile deleted',
            'Success',
          );
          this.table.value = [];
          this.refreshPage();
        });
      });
    } else {
      this.confirmationDialogService.displayAlertModal(
        'Sorry, You do not have the permission to delete company profile',
      );
    }
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }
}
