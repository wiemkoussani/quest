import { Component, OnInit, ViewChild } from '@angular/core';
import {
  ComponentIdentifierForVisibilityEnum,
  NotificationStatusEnum,
  Role,
  STableConfig,
  TableColumn,
  EntityAuditEnum,
} from 'models-lib';
import {
  WindowService,
  ConfirmationDialogService,
  WindowConfigService,
  Window,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
} from 'window-lib';
import { RoleAddEditComponent } from '../role-add-edit/role-add-edit.component';
import { RolesService } from '../../services/roles.services';
import { Message } from 'primeng/api';
import { ROLE_CONFIG } from '../../user-management.config';
import { Table } from 'primeng/table';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumnRoleService } from '../../services/tableColumnRoleService';

@Component({
  selector: 'app-roles',
  templateUrl: './roles.component.html',
  styleUrls: ['./roles.component.css'],
})
export class RolesComponent extends Window implements OnInit {
  @ViewChild('dt', { static: true }) table: Table;
  roles: Role[];
  cols: any[];
  listToDisable: Role[];
  msgs: Message[] = [];
  componentName: any;
  constructor(
    private windowService: WindowService,
    private rolesService: RolesService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private confirmationDialogService: ConfirmationDialogService,
    private translateService: TranslateService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
  ) {
    super();
    this.roles = [];
    this.cols = [];
    this.listToDisable = [];
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    let translateData;
    translateService.get('TABLE').subscribe((res) => {
      translateData = res;
    });
    this.cols = [{ field: 'roleDto', header: translateData.NAME }];
  }
  tableColumns = TableColumnRoleService.getTableColumnRole();

  sTableConfig: STableConfig = {
    includePagination: false,
    includeSort: true,
    isNoRecordsVisible: false,
    isSearchEnabled: false,
  };

  ngOnInit() {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.ROLE_STABLE,
      this.tableColumns,
    );

    this.rolesService.getRole(this.data.roleType).subscribe((res) => {
      res.map((rolesList) => {
        let convertedRoles: Role = new Role();
        convertedRoles = convertedRoles.convertRole(rolesList);
        this.roles.push(convertedRoles);
      });
    });
  }
  edit(role: Role) {
    let windowConf = { ...ROLE_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.editrole;
    let data: any = { role, roleType: this.data.roleType };
    console.log(data);
    this.windowService
      .openWindowDeprecated(
        RoleAddEditComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_ROLE),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          let convertedRoles: Role = new Role();
          convertedRoles = convertedRoles.convertRole(res);
          this.roles
            .filter((role) => role.id == convertedRoles.id)
            .map((oldRole) => {
              this.roles[this.roles.indexOf(oldRole)] = convertedRoles;
            });
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Role saved successfully',
            'Success',
          );
        });
      });
  }

  viewHistory(role: Role) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: role, entityName: EntityAuditEnum.ROLES, roleType: this.data.roleType };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }
  addRole() {
    let windowConf = { ...ROLE_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.editrole;
    let data: any = { roleType: this.data.roleType };
    this.windowService
      .openWindowDeprecated(
        RoleAddEditComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_ROLE),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          let convertedRoles: Role = new Role();
          convertedRoles = convertedRoles.convertRole(res);
          this.roles.push(convertedRoles);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Role saved successfully',
            'Success',
          );
        });
      });
  }
  delete(role: Role) {
    this.confirmationDialogService.displayConfirmModal('Do you want to delete this role ?').subscribe(() => {
      this.msgs = [{ severity: 'info', summary: 'Confirmed', detail: 'Role is deleted' }];
      this.roles.splice(this.roles.indexOf(role), 1);
      this.listToDisable.push(role);
      this.rolesService.disableRoles(this.listToDisable).subscribe(
        (res) => {
          console.log('role deleted successfully.');
        },
        (error) => {
          console.log(`An error occurred while deleting.${error}`);
        },
      );
    });
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  updateRoleVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.ROLE_STABLE)
      .subscribe();
  }
}
