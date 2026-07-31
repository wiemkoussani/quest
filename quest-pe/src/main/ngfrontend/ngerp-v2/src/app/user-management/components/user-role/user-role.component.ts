import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { Role, UserManagement, EntityAuditEnum } from 'models-lib';
import { RolesService } from '../../services/roles.services';
import { Message } from 'primeng/api';
import { Table } from 'primeng/table';
import { isNil } from 'lodash';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { WindowService, WindowConfigService, INTRO_CONFIG_FUNDRAISING } from 'window-lib';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';

@Component({
  selector: 'app-user-role',
  templateUrl: './user-role.component.html',
  styleUrls: ['./user-role.component.css'],
})
export class UserRoleComponent extends AuditComponent implements OnInit {
  @Input() data;
  cols: any[];
  users: UserManagement[];
  colRoles: any[];
  msgs: Message[] = [];
  checked: true;
  checkUserRoles: boolean = false;
  dbRoles: Role[];
  ListToSave: any[];
  readOnly = false;
  constructor(
    private rolesService: RolesService,
    private translateService: TranslateService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    let translateData;
    translateService.get('USER_MANAGER').subscribe((res) => {
      translateData = res;
    });
    this.users = [];
    this.cols = [{ header: translateData.NAME, field: 'fullName', item: 'Name' }];
    this.dbRoles = [];
    this.ListToSave = [];
    translateService.get('TABLE').subscribe((res) => {
      translateData = res;
    });
  }
  ngOnInit() {
    if (!isNil(this.data)) {
      this.readOnly = true;
    }
    this.rolesService.getAllStaticRoles().subscribe((res) => {
      this.dbRoles = [...res];
      res.map((role) => {
        if (role.roleDto == 'Super Admin') {
          return;
        }
        let column: any = {
          header: '',
        };
        column.header = role.roleDto;
        this.cols.push(column);
      });
    });

    if (isNil(this.data))
      this.rolesService.getUserRole().subscribe((res) => {
        res.map((userList) => {
          let convertedUser: UserManagement = new UserManagement();
          convertedUser = convertedUser.convertUserListDTO(userList);
          this.users.push(convertedUser);
        });
      });
  }

  setUserAudit() {
    let user = new UserManagement();
    this.users.push(user.convertUserListDTO(this.data.user));
  }

  viewHistory(user?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    const data = { entity: user, entityName: EntityAuditEnum.USER_ROLE };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  checkUserRole(user: UserManagement, col: any): boolean {
    let aux: boolean = false;
    user.roles.map((role) => {
      if (role.roleDto == col.header) {
        aux = true;
      }
    });
    return aux;
  }
  onRoleCheck(event, user: UserManagement, col: any) {
    if (event.checked) {
      this.dbRoles
        .filter((role) => role.roleDto == col.header)
        .map((rle) => {
          user.roles.push(rle);
        });
    } else {
      user.roles.map((rle) => {
        if (rle.roleDto == col.header) {
          user.roles.splice(user.roles.indexOf(rle), 1);
        }
      });
    }
    if (this.ListToSave.includes(user)) {
      this.ListToSave.splice(this.ListToSave.indexOf(user), 1);
      this.ListToSave.push(user);
    } else {
      this.ListToSave.push(user);
    }
  }
  save() {
    if (this.ListToSave.length > 0) {
      this.rolesService.putUpdateUserRole(this.ListToSave).subscribe(
        (res) => {
          console.log(' updated successfully.');
          this.msgs = [{ severity: 'info', summary: 'saved', detail: 'Changes have been saved' }];
        },
        (error) => {
          console.log(`An error occurred ${error}`);
        },
      );
    }
  }

  globalFilter(event, table: Table) {
    if (!isNil(event.target.value)) {
      var filteredUsers: UserManagement[] = this.users.filter((user) =>
        user.fullName.toLowerCase().includes(event.target.value.toLowerCase()),
      );
      table.value = [...filteredUsers];
    }
  }
}
