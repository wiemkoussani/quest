import { Component, OnInit, Input, Renderer2, ElementRef, Output, EventEmitter } from '@angular/core';
import { NotificationStatusEnum, Role } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Parameters } from '../../models/parameters';
import { OperationUserAccess } from '../../models/operation-user-access';
import { RoleAccessManagementService } from '../../services/role-access-management.service';
import { isNil } from 'lodash';
import { AccessConfigurationUserVariation } from '../../models/access-configuration-user-variation';
import { noop } from 'rxjs';
import { FundOperationTypeEnum, InvestorOperationTypeEnum } from '../../models/operation-type-enum';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-operation-access-details',
  templateUrl: './operation-access-details.component.html',
  styleUrls: ['./operation-access-details.component.css'],
})
export class OperationAccessDetailsComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
 
  @Input() data;
  @Input() fileId: number;
  operation: any = { authorizedRoles: [], blackList: [], whiteList: [], type: '' };
  operations = [];
  userRoles: any[] = [];
  whiteListed: any[] = [];
  blackListed: any[] = [];
  usersBlackList: any[] = [];
  usersWhiteList: any[] = [];
  allAuthorizedUsers: any[] = [];
  transmit: boolean = true;
  userVariation: AccessConfigurationUserVariation = new AccessConfigurationUserVariation();
  users: any[] = [];
  params: Parameters = new Parameters();
  operationAccess: OperationUserAccess = new OperationUserAccess();
  emptyWhiteList: any[] = [];

  constructor(
    sharedService: SharedAuditService,
    private globalMessageService: GlobalMessageService,
    private roleAccessManagementService: RoleAccessManagementService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  async ngOnInit() {
    this.data.roles.forEach((elt) => {
      Object.keys(elt)
        .filter((key) => /^can/.test(key))
        .map((operationKey) => delete elt[operationKey]);
    });
    this.params.roles = [...this.data.roles];
    let selectedRoles: Role[] = [];
    if (this.data.operation.authorizedRoles != undefined) {
      this.params.roles = this.data.operation.authorizedRoles;
      this.data.operation.authorizedRoles.map((el) =>
        selectedRoles.push(this.params.roles.find((rol) => rol.id == el.id)),
      );
    }
    this.operationAccess = Object.assign(new OperationUserAccess(), this.data.operation);

    this.operationAccess.authorizedRoles = selectedRoles;
    await this.roleAccessManagementService
      .getParameters()
      .toPromise()
      .then((res) => {
        this.users = [...res.users];
      });

    this.getAuthorizedUsers();
    this.isDisplayMode() ? this.extractUsersVariation() : noop();
  }

  getAuthorizedUsers() {
    this.roleAccessManagementService
      .getAuthorizedUsersByOperation(this.operationAccess, this.data.configurationId)
      .subscribe((res) => {
        this.operationAccess.blackListUsers = [...res.blackListUsers];
        this.operationAccess.whiteListUsers = [...res.whiteListUsers];
        this.operationAccess.authorizedUsers = [...res.authorizedUsers];
        this.params.blackListUsers = [...res.blackListUsersChoiceList];
        this.params.whiteListUsers = this.users.filter(
          (user) =>
            !this.params.blackListUsers.some((e) => {
              return e.id == user.id;
            }),
        );
        this.params.blackListUsers.map((user) => (user.fullName = `${user.firstName} ${user.lastName}`));
        this.params.whiteListUsers.map((user) => (user.fullName = `${user.firstName} ${user.lastName}`));
        this.operationAccess.blackListUsers.map((user) => (user.fullName = `${user.firstName} ${user.lastName}`));
        this.operationAccess.whiteListUsers.map((user) => (user.fullName = `${user.firstName} ${user.lastName}`));
      });
  }


  roleExist(user): boolean {
    let exist: boolean = false;
    this.operation.authorizedRoles.forEach((element) => {
      if (user.usersRoles.find((el) => el.userRoleId == element.userRoleId)) {
        exist = true;
      }
    });
    return exist;
  }

  search(event) {
    this.userRoles = [...this.userRoles];
  }







  saveConfig(transmit: boolean) {
    let operationToSave = this.operation;
    operationToSave.blackList = this.blackListed;
    operationToSave.whiteList = this.whiteListed;
    operationToSave.type = this.operation.type.name;
    this.closeEvent.emit();
  }

  save() {
    this.saveConfig(false);
  }

  cancel() {
    this.closeEvent.emit();
  }

  applyConfig() {
    this.dataChangeEvent.emit(this.operationAccess);
    this.cancel();
  }

  isDisplayMode(): boolean {
    return !isNil(this.data.displayMode) && this.data.displayMode;
  }

  extractUsersVariation() {
    let configs: OperationUserAccess[] = [this.data.currentOperationConfig, this.data.newOperationConfig];
    this.roleAccessManagementService.extractUserVariationByOperation(configs).subscribe((res) => {
      this.userVariation = new AccessConfigurationUserVariation(res.addedUsers, res.deletedUsers);
      this.userVariation.addedUsers.forEach((usr) => (usr.fullName = `${usr.firstName} ${usr.lastName}`));
      this.userVariation.deletedUsers.forEach((usr) => (usr.fullName = `${usr.firstName} ${usr.lastName}`));
    });
  }

  isPublic(): boolean {
    return (
      (!isNil(this.data.configurationId) &&
        !this.data.confidential &&
        (this.operationAccess.operation == FundOperationTypeEnum.VIEW ||
          this.operationAccess.operation == InvestorOperationTypeEnum.VIEW_CONTACTS)) ||
      this.data.isPublicDealDocumentConfig
    );
  }
}
