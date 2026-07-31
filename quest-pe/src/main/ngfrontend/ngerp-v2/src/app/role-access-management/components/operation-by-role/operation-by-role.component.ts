import { Component, ElementRef, EventEmitter, Inject, Injector, Input, OnInit, Output, Renderer2, ViewChild, ViewContainerRef } from '@angular/core';
import { WindowService, ConfirmationDialogService, WindowConfigService } from 'window-lib';
import { NotificationStatusEnum, Role, EntityAuditEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { OperationAccessDetailsComponent } from '../operation-access-details/operation-access-details.component';
import { OPERATION_DETAILS_CONFIG, ROLE_DIALOG_CONFIG } from '../../role-access-management.config';
import { OperationUserAccess } from '../../models/operation-user-access';
import {
  FundOperationTypeEnum,
  InvestorOperationTypeEnum,
  CompanyOperationTypeEnum,
} from '../../models/operation-type-enum';
import { RoleAccessManagementService } from '../../services/role-access-management.service';
import { isNil } from 'lodash';
import { FundDocumentAccessConfig } from '../../models/fundDocumentAccessConfig';
import { RoleDialogComponent } from '../role-dialog/role-dialog.component';
import { DynamicConfiguration } from '../../models/dynamic-configuration';
import { noop } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import { ADD_ACTIVITY_CONFIG } from '../../../crm-activity/crm-activity.config';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { AuditsService } from '../../../utils/services/audits.service';

@Component({
  selector: 'app-operation-by-role',
  templateUrl: './operation-by-role.component.html',
  styleUrls: ['./operation-by-role.component.css'],
})
export class OperationByRoleComponent extends AuditComponent implements OnInit {

  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  @ViewChild('revisionDeal', { read: ViewContainerRef, static: false }) revisionModuleContainerRef: ViewContainerRef;
  @ViewChild('revisionDocument', { read: ViewContainerRef, static: false })
  revisionDocumentContainerRef: ViewContainerRef;

  roles: Role[] = [];
  documentRBACroles: Role[] = [];
  dynamicRoles: Role[] = [];
  availableRoles: Role[] = [];
  operationAccessUsers: OperationUserAccess[] = [];
  dynamicConfiguration: DynamicConfiguration = new DynamicConfiguration();
  showChanges: boolean;
  allCategories: any[] = [];
  display: boolean = false;
  selectedCategories: any[] = [];
  fundDocumentAccessConfig: FundDocumentAccessConfig;
  rbacLegend: string = '';
  rbacDocumentLegend: string = '';
  isFundRBAC: boolean = false;
  isDealRBAC: boolean = false;
  componentName: any;
  allOtherCategory: any = {
    active: true,
    authorizedRoles: [],
    authorizedUsers: null,
    blackListUsers: [],
    folders: [],
    id: null,
    name: '',
    whiteListUsers: [],
  };
  legend: any;
  isVisible: boolean = true;
  revisionId = 0;

  public get operationTypes() {
    return this.isFundRelated()
      ? FundOperationTypeEnum
      : this.isInvestorRelated()
      ? InvestorOperationTypeEnum
      : CompanyOperationTypeEnum;
  }

  constructor(
    private windowService: WindowService,
    private translateService: TranslateService,
    private windowConfigService: WindowConfigService,
    private moduleLoadService: ModuleLoadService,
    private globalMessageService: GlobalMessageService,
    private auditsService: AuditsService,
    private roleAccessMgmntService: RoleAccessManagementService,
    private confirmationDialogService: ConfirmationDialogService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.translateService.get('ACCESS_RIGHTS').subscribe((res) => {
      this.legend = res;
    });
  }

  async ngOnInit() {
    if (!isNil(this.data.readOnly)) this.revisionId = this.data.revisionId;
    if (!isNil(this.data.displayMode) && this.data.displayMode) {
      Object.values(this.operationTypes).forEach((value) => {
        var accessByRole: OperationUserAccess = new OperationUserAccess();
        accessByRole.operation = value;
        this.operationAccessUsers.push(accessByRole);
      });
      this.dynamicConfiguration.id = this.data.configuration.id;
      this.dynamicConfiguration.generatedRole = this.data.configuration.generatedRole;
      this.initializeGridFromConfiguration();
    } else {
      this.fundDocumentAccessConfig = new FundDocumentAccessConfig();
      if (this.data.isFundRBAC) {
        this.isFundRBAC = true;
        this.roleAccessMgmntService
          .getFundDocumentAccessConfiguration(this.data.fundId, this.revisionId)
          .subscribe((res) => {
            if (res.id != null) {
              this.fundDocumentAccessConfig = res;
              this.allOtherCategory.authorizedRoles = res.authRoles;
              this.allOtherCategory.whiteListUsers = res.whiteList;
              this.allOtherCategory.blackListUsers = res.blackList;
              this.fundDocumentAccessConfig.categories.push(this.allOtherCategory);
            }
            this.rbacLegend = this.legend.ABOUT_FUND;
            this.rbacDocumentLegend = this.legend.FUND_DOCUMENTS;
          });
      }
      if (this.data.isDealRBAC) {
        this.roleAccessMgmntService
          .getDealDocumentAccessConfiguration(this.data.deal.id, this.revisionId)
          .subscribe((res) => {
            if (res.id != null) {
              this.fundDocumentAccessConfig = res;
              this.allOtherCategory.authorizedRoles = res.authRoles;
              this.allOtherCategory.whiteListUsers = res.whiteList;
              this.allOtherCategory.blackListUsers = res.blackList;
              this.fundDocumentAccessConfig.categories.push(this.allOtherCategory);
            }
            this.isDealRBAC = true;
            this.rbacLegend = this.legend.ABOUT_DEAL;
            this.rbacDocumentLegend = this.legend.DEAL_DOCUMENTS;
          });
      }

      Object.values(this.operationTypes).forEach((value) => {
        var accessByRole: OperationUserAccess = new OperationUserAccess();
        accessByRole.operation = value;
        this.operationAccessUsers.push(accessByRole);
      });
      let id: number = this.isFundRelated()
        ? this.data.fundId
        : this.isInvestorRelated()
        ? this.data.investor.id
        : this.isCompanyRelated()
        ? this.data.company.id
        : this.data.deal.id;
      if (this.data.readOnly) {
        await (this.isDealRelated()
          ? this.auditsService.getDealRoleBasedAccessConfigurationRevision(id, this.data.revisionId)
          : this.auditsService.getEntityRoleBasedAccessConfigurationRevision(id, this.data.revisionId)
        )
          .toPromise()
          .then((res) => {
            this.dynamicConfiguration.id = res.id;
            this.dynamicConfiguration.generatedRole = res.generatedRole;
            if (this.isDealRelated() || this.isCompanyRelated() || this.isInvestorRelated())
              this.dynamicConfiguration.confidential = res.confidential;
            if (res.configurationByOperation.length != 0) {
              res.configurationByOperation.map((config) => {
                this.operationAccessUsers
                  .filter((operationConfig) => operationConfig.operation == config.operation)
                  .forEach((configObj) => {
                    configObj.authorizedRoles = [...config.authorizedRoles];
                    configObj.whiteListUsers = [...config.whiteListUsers];
                    configObj.blackListUsers = [...config.blackListUsers];
                    configObj.authorizedUsers = [...config.authorizedUsers];
                  });
              });
            }
            this.dynamicRoles = [...res.selectedRoles];
          });
      } else {
        await (this.isDealRelated()
          ? this.roleAccessMgmntService.getDealConfigurations(id)
          : this.roleAccessMgmntService.getConfigurations(id)
        )
          .toPromise()
          .then((res) => {
            this.dynamicConfiguration.id = res.id;
            this.dynamicConfiguration.generatedRole = res.generatedRole;
            if (this.isDealRelated() || this.isCompanyRelated() || this.isInvestorRelated())
              this.dynamicConfiguration.confidential = res.confidential;
            if (res.configurationByOperation.length != 0) {
              res.configurationByOperation.map((config) => {
                this.operationAccessUsers
                  .filter((operationConfig) => operationConfig.operation == config.operation)
                  .forEach((configObj) => {
                    configObj.authorizedRoles = [...config.authorizedRoles];
                    configObj.whiteListUsers = [...config.whiteListUsers];
                    configObj.blackListUsers = [...config.blackListUsers];
                    configObj.authorizedUsers = [...config.authorizedUsers];
                  });
              });
            }
            this.dynamicRoles = [...res.selectedRoles];
          });
      }

      await this.roleAccessMgmntService
        .getAllDynamicRoles()
        .toPromise()
        .then((res) => {
          res.map((role) => {
            let convertedRole: Role = new Role();
            convertedRole = convertedRole.convertRole(role);
            this.roles.push(convertedRole);
            isNil(this.dynamicConfiguration.id) ? this.dynamicRoles.push(convertedRole) : noop();
          });
          this.operationAccessUsers.forEach((accessConfig) => {
            accessConfig.authorizedRoles.forEach((role) => {
              if (this.isFundRelated())
                this.dynamicRoles
                  .filter((r) => r.id == role.id)
                  .map(
                    (e: any) =>
                      (e[
                        accessConfig.operation == FundOperationTypeEnum.VIEW
                          ? 'canView'
                          : accessConfig.operation == FundOperationTypeEnum.UPDATE
                          ? 'canUpdate'
                          : 'canViewDeals'
                      ] = true),
                  );
              if (this.isInvestorRelated())
                this.dynamicRoles
                  .filter((r) => r.id == role.id)
                  .map(
                    (e: any) =>
                      (e[
                        accessConfig.operation == InvestorOperationTypeEnum.VIEW
                          ? 'canView'
                          : accessConfig.operation == InvestorOperationTypeEnum.UPDATE
                          ? 'canUpdate'
                          : 'canViewContacts'
                      ] = true),
                  );
              if (this.isCompanyRelated() || this.isDealRelated())
                this.dynamicRoles
                  .filter((r) => r.id == role.id)
                  .map(
                    (e: any) =>
                      (e[accessConfig.operation == CompanyOperationTypeEnum.VIEW ? 'canView' : 'canUpdate'] = true),
                  );
            });
          });
          this.availableRoles = this.roles.filter((elt) => !this.dynamicRoles.some((role) => role.id == elt.id));
          this.availableRoles.forEach((elt) => {
            Object.keys(elt)
              .filter((key) => /^can/.test(key))
              .map((operationKey) => (elt[operationKey] = false));
          });
          this.fundDocumentAccessConfig.categories.forEach((cat) => {
            cat.authorizedRoles.forEach((element) => {
              if (this.roles.find((el) => el.id == element.id)) {
                this.roles.find((el) => el.id == element.id).hasCategory[
                  this.fundDocumentAccessConfig.categories.indexOf(cat)
                ] = true;
              }
            });
          });
          if (this.fundDocumentAccessConfig.categories.length == 1) {
            this.allOtherCategory.name = 'All Documents Categories';
          } else {
            this.allOtherCategory.name = 'All Others';
          }
          if (this.fundDocumentAccessConfig.id == null) {
            this.allOtherCategory.name = 'All Documents Categories';
            // this.documentRBACroles = [...this.roles];
            this.fundDocumentAccessConfig.categories.push(this.allOtherCategory);
          } else if (this.fundDocumentAccessConfig.relatedRoles != null) {
            this.roles.forEach((role) => {
              if (this.fundDocumentAccessConfig.relatedRoles.find((element) => element.id == role.id)) {
                this.documentRBACroles.push(this.roles.find((element) => element.id == role.id));
              }
            });
          }
        });
    }
    if (
      this.data.entityName == 'DynamicRoleBasedAccessConfiguration' ||
      this.data.entityName == 'FundDocumentAccessConfig'
    ) {
      this.isVisible = false;
    }
    this.insertRevisionModule(this.dynamicConfiguration);
    if (this.isFundRBAC || this.isDealRBAC) this.insertRevisionDocumentModule(this.fundDocumentAccessConfig);
  }

  getRolesDetails() {
    if (!isNil(this.data.displayMode) && this.data.displayMode) {
      Object.values(this.operationTypes).forEach((value) => {
        var accessByRole: OperationUserAccess = new OperationUserAccess();
        accessByRole.operation = value;
        this.operationAccessUsers.push(accessByRole);
      });
      this.dynamicConfiguration.id = this.data.configuration.id;
      this.dynamicConfiguration.generatedRole = this.data.configuration.generatedRole;
      this.initializeGridFromConfiguration();
    } else {
      this.fundDocumentAccessConfig = new FundDocumentAccessConfig();
      this.isFundRBAC = true;
      if (!isNil(this.data.fundDocumentAccessConfig) && this.data.fundDocumentAccessConfig.id != null) {
        this.fundDocumentAccessConfig = this.data.fundDocumentAccessConfig;
        this.allOtherCategory.authorizedRoles = this.data.fundDocumentAccessConfig.authRoles;
        this.allOtherCategory.whiteListUsers = this.data.fundDocumentAccessConfig.whiteList;
        this.allOtherCategory.blackListUsers = this.data.fundDocumentAccessConfig.blackList;
        this.fundDocumentAccessConfig.categories.push(this.allOtherCategory);
      }
      this.rbacLegend = 'About Fund';
      this.rbacDocumentLegend = 'About Fund Documents';
      if (this.data.isDealRBAC) {
        if (!isNil(this.data.fundDocumentAccessConfig) && this.data.fundDocumentAccessConfig.id != null) {
          this.fundDocumentAccessConfig = this.data.fundDocumentAccessConfig;
          this.allOtherCategory.authorizedRoles = this.data.fundDocumentAccessConfig.authRoles;
          this.allOtherCategory.whiteListUsers = this.data.fundDocumentAccessConfig.whiteList;
          this.allOtherCategory.blackListUsers = this.data.fundDocumentAccessConfig.blackList;
          this.fundDocumentAccessConfig.categories.push(this.allOtherCategory);
        }
        this.isDealRBAC = true;
        this.rbacLegend = 'About Deal';
        this.rbacDocumentLegend = 'About Deal Documents';
      }
      Object.values(this.operationTypes).forEach((value) => {
        var accessByRole: OperationUserAccess = new OperationUserAccess();
        accessByRole.operation = value;
        this.operationAccessUsers.push(accessByRole);
      });
      let id: number = this.isFundRelated()
        ? this.data.fundId
        : this.isInvestorRelated()
        ? this.data.investor.id
        : this.isCompanyRelated()
        ? this.data.company.id
        : this.data.deal.id;
      if (!isNil(this.data.dynamicConfiguration)) {
        this.dynamicConfiguration.id = this.data.dynamicConfiguration.id;
        this.dynamicConfiguration.generatedRole = this.data.dynamicConfiguration.generatedRole;
        if (this.data.dynamicConfiguration.configurationByOperation.length != 0) {
          this.data.dynamicConfiguration.configurationByOperation.map((config) => {
            this.operationAccessUsers
              .filter((operationConfig) => operationConfig.operation == config.operation)
              .forEach((configObj) => {
                configObj.authorizedRoles = [...config.authorizedRoles];
                configObj.whiteListUsers = [...config.whiteListUsers];
                configObj.blackListUsers = [...config.blackListUsers];
                configObj.authorizedUsers = [...config.authorizedUsers];
              });
          });
        }
        this.dynamicRoles = [...this.data.dynamicConfiguration.selectedRoles];
      }
      this.roleAccessMgmntService.getAllDynamicRoles().subscribe((res) => {
        res.map((role) => {
          let convertedRole: Role = new Role();
          convertedRole = convertedRole.convertRole(role);
          this.roles.push(convertedRole);
          isNil(this.dynamicConfiguration.id) ? this.dynamicRoles.push(convertedRole) : noop();
        });
        this.operationAccessUsers.forEach((accessConfig) => {
          accessConfig.authorizedRoles.forEach((role) => {
            if (this.isFundRelated())
              this.dynamicRoles
                .filter((r) => r.id == role.id)
                .map(
                  (e: any) =>
                    (e[
                      accessConfig.operation == FundOperationTypeEnum.VIEW
                        ? 'canView'
                        : accessConfig.operation == FundOperationTypeEnum.UPDATE
                        ? 'canUpdate'
                        : 'canViewDeals'
                    ] = true),
                );
            if (this.isInvestorRelated())
              this.dynamicRoles
                .filter((r) => r.id == role.id)
                .map(
                  (e: any) =>
                    (e[
                      accessConfig.operation == InvestorOperationTypeEnum.VIEW
                        ? 'canView'
                        : accessConfig.operation == InvestorOperationTypeEnum.UPDATE
                        ? 'canUpdate'
                        : 'canViewContacts'
                    ] = true),
                );
            if (this.isCompanyRelated() || this.isDealRelated())
              this.dynamicRoles
                .filter((r) => r.id == role.id)
                .map(
                  (e: any) =>
                    (e[accessConfig.operation == CompanyOperationTypeEnum.VIEW ? 'canView' : 'canUpdate'] = true),
                );
          });
        });
        this.availableRoles = this.roles.filter((elt) => !this.dynamicRoles.some((role) => role.id == elt.id));
        this.availableRoles.forEach((elt) => {
          Object.keys(elt)
            .filter((key) => /^can/.test(key))
            .map((operationKey) => (elt[operationKey] = false));
        });
        if (!isNil(this.data.fundDocumentAccessConfig)) {
          this.fundDocumentAccessConfig.categories.forEach((cat) => {
            cat.authorizedRoles.forEach((element) => {
              if (this.roles.find((el) => el.id == element.id)) {
                this.roles.find((el) => el.id == element.id).hasCategory[
                  this.fundDocumentAccessConfig.categories.indexOf(cat)
                ] = true;
              }
            });
          });
          if (this.fundDocumentAccessConfig.categories.length == 1) {
            this.allOtherCategory.name = 'All Documents Categories';
          } else {
            this.allOtherCategory.name = 'All Others';
          }
          if (this.fundDocumentAccessConfig.id == null) {
            this.allOtherCategory.name = 'All Documents Categories';
            this.documentRBACroles = [...this.roles];
            this.fundDocumentAccessConfig.categories.push(this.allOtherCategory);
          } else if (this.fundDocumentAccessConfig.relatedRoles != null) {
            this.roles.forEach((role) => {
              if (this.fundDocumentAccessConfig.relatedRoles.find((element) => element.id == role.id)) {
                this.documentRBACroles.push(this.roles.find((element) => element.id == role.id));
              }
            });
          }
        }
      });
    }
  }

  private insertRevisionModule(dynamicConfiguration) {
    var data = {
      entity: dynamicConfiguration,
      entityName: EntityAuditEnum.ACCESSRIGHTS,
      isDealRBAC: this.isDealRBAC,
      isFundRBAC: this.isFundRBAC,
      deal: this.data.deal,
      investor: this.data.investor,
      company: this.data.company,
      fundId: this.data.fundId,
    };
    this.moduleLoadService.loadModule(RevisionsListComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(RevisionsListComponent);
      const component = factory.create(this.revisionModuleContainerRef.parentInjector);
      component.instance.data = data;
      this.revisionModuleContainerRef.insert(component.hostView);
    });
  }

  private insertRevisionDocumentModule(fundDocumentAccessConfig) {
    var data = {
      entity: fundDocumentAccessConfig,
      entityName: EntityAuditEnum.DOCUMENTACCESS,
      isDealRBAC: this.isDealRBAC,
      isFundRBAC: this.isFundRBAC,
      deal: this.data.deal,
      fundId: this.data.fundId,
    };
    this.moduleLoadService.loadModule(RevisionsListComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(RevisionsListComponent);
      const component = factory.create(this.revisionDocumentContainerRef.parentInjector);
      component.instance.data = data;
      this.revisionDocumentContainerRef.insert(component.hostView);
    });
  }

  viewOperationDetails(operation) {
    var objIndex: number = this.operationAccessUsers.indexOf(
      this.operationAccessUsers.filter((obj) => obj.operation == operation)[0],
    );
    var configByOperation: OperationUserAccess = Object.assign(
      new OperationUserAccess(),
      this.operationAccessUsers.filter((obj) => obj.operation == operation)[0],
    );
    const data: any = {
      operation: configByOperation,
      roles: this.dynamicRoles,
      displayMode: this.isDisplayMode(),
      configurationId:
        this.isDealRBAC || this.isCompanyRelated() || this.isInvestorRelated() ? this.dynamicConfiguration.id : null,
      confidential:
        this.isDealRBAC || this.isCompanyRelated() || this.isInvestorRelated()
          ? this.dynamicConfiguration.confidential
          : null,
      readOnly: this.data.readOnly,
    };
    if (this.isDisplayMode()) {
      data.operation.authorizedRoles = data.operation.authorizedRoles.filter((role) => !this.isDeletedRole(role));
      let currentOperationConfig: OperationUserAccess = isNil(this.data.currentConfiguration)
        ? new OperationUserAccess()
        : this.data.currentConfiguration.configurationByOperation.filter((config) => config.operation == operation)[0];
      let newOperationConfig: OperationUserAccess = this.data.configuration.configurationByOperation.filter(
        (config) => config.operation == operation,
      )[0];
      data.currentOperationConfig = currentOperationConfig;
      data.newOperationConfig = newOperationConfig;
    }
    this.windowService
      .openWindowDeprecated(OperationAccessDetailsComponent, data, OPERATION_DETAILS_CONFIG)
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.operationAccessUsers[objIndex] = res;

          if (this.isFundRelated())
            this.dynamicRoles.map(
              (e: any) =>
                (e[
                  operation == FundOperationTypeEnum.VIEW
                    ? 'canView'
                    : operation == FundOperationTypeEnum.UPDATE
                    ? 'canUpdate'
                    : 'canViewDeals'
                ] = false),
            );
          if (this.isInvestorRelated())
            this.dynamicRoles.map(
              (e: any) =>
                (e[
                  operation == InvestorOperationTypeEnum.VIEW
                    ? 'canView'
                    : operation == InvestorOperationTypeEnum.UPDATE
                    ? 'canUpdate'
                    : 'canViewContacts'
                ] = false),
            );
          if (this.isCompanyRelated() || this.isDealRelated())
            this.dynamicRoles.map(
              (e: any) => (e[operation == CompanyOperationTypeEnum.VIEW ? 'canView' : 'canUpdate'] = false),
            );
          res.authorizedRoles.forEach((role) => {
            if (this.isFundRelated())
              this.dynamicRoles
                .filter((r) => r.id == role.id)
                .map(
                  (e: any) =>
                    (e[
                      operation == FundOperationTypeEnum.VIEW
                        ? 'canView'
                        : operation == FundOperationTypeEnum.UPDATE
                        ? 'canUpdate'
                        : 'canViewDeals'
                    ] = true),
                );
            if (this.isInvestorRelated())
              this.dynamicRoles
                .filter((r) => r.id == role.id)
                .map(
                  (e: any) =>
                    (e[
                      operation == InvestorOperationTypeEnum.VIEW
                        ? 'canView'
                        : operation == InvestorOperationTypeEnum.UPDATE
                        ? 'canUpdate'
                        : 'canViewContacts'
                    ] = true),
                );
            if (this.isCompanyRelated() || this.isDealRelated())
              this.dynamicRoles
                .filter((r) => r.id == role.id)
                .map((e: any) => (e[operation == CompanyOperationTypeEnum.VIEW ? 'canView' : 'canUpdate'] = true));
          });
        });
      });
  }

  handleCheckboxChange(role: Role, operation: any, isChecked) {
    this.operationAccessUsers
      .filter((obj) => obj.operation == operation)
      .map((res) => {
        isChecked.checked
          ? res.authorizedRoles.push(role)
          : (res.authorizedRoles = res.authorizedRoles.filter((r) => r.id != role.id));
        if (!isChecked.checked) {
          res.whiteListUsers = [];
          res.blackListUsers = [];
        }
      });
    if (operation == FundOperationTypeEnum.VIEW && !isChecked.checked) {
      this.operationAccessUsers
        .filter((obj) => obj.operation != operation)
        .map((res) => {
          role[res.operation == FundOperationTypeEnum.UPDATE ? 'canUpdate' : 'canViewContacts'] = false;
          res.authorizedRoles = res.authorizedRoles.filter((r) => r.id != role.id);
          res.whiteListUsers = [];
          res.blackListUsers = [];
        });
    }
  }

  save() {
    this.dynamicConfiguration.selectedRoles = [...this.dynamicRoles];
    this.dynamicConfiguration.configurationByOperation = [...this.operationAccessUsers];
    let id: number = this.isFundRelated()
      ? this.data.fundId
      : this.isInvestorRelated()
      ? this.data.investor.id
      : this.isCompanyRelated()
      ? this.data.company.id
      : this.data.deal.id;
    if (this.isDealRelated()) {
      this.roleAccessMgmntService.generateNewDealConfigurationTask(id, this.dynamicConfiguration).subscribe(
        (res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'New Access Management Configuration Task sent successfully',
            'Success',
          );
        },
        (err) => {
          if (err.status == 404)
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Please consider defining referred user in parameters module',
              'Error',
            );
          if (err.status == 400 || err.status == 409) {
            this.roleAccessMgmntService.saveDealConfiguration(id, this.dynamicConfiguration).subscribe((res) => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                'Access Management Configuration Saved',
                'Success',
              );
              this.closeEvent.emit();
            });
          }
        },
      );
    } else {
      if (this.isFundRelated()) {
        this.roleAccessMgmntService.generateNewConfigurationTask(id, this.dynamicConfiguration).subscribe(
          (res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'New Access Management Configuration Task sent successfully',
              'Success',
            );
          },
          (err) => {
            if (err.status == 404)
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Error,
                'Please consider defining referred user in parameters module',
                'Error',
              );
            if (err.status == 400 || err.status == 409) {
              this.roleAccessMgmntService.saveConfiguration(id, this.dynamicConfiguration).subscribe((res) => {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Success,
                  'Access Management Configuration Saved',
                  'Success',
                );
                this.closeEvent.emit();
              });
            }
          },
        );
      } else {
        this.roleAccessMgmntService.saveConfiguration(id, this.dynamicConfiguration).subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Access Management Configuration Saved',
            'Success',
          );
          this.closeEvent.emit();
        });
      }
    }
    if (this.isFundRelated()) {
      this.fundDocumentAccessConfig.relatedRoles = this.documentRBACroles;
      let aux = this.fundDocumentAccessConfig.categories[this.fundDocumentAccessConfig.categories.length - 1];
      this.fundDocumentAccessConfig.whiteList = aux.whiteListUsers;
      this.fundDocumentAccessConfig.blackList = aux.blackListUsers;
      this.fundDocumentAccessConfig.authRoles = aux.authorizedRoles;
      let fundDocumentConfig: any = new FundDocumentAccessConfig();
      let FDAC: any[] = [...this.fundDocumentAccessConfig.categories];
      FDAC.pop();
      fundDocumentConfig = { ...this.fundDocumentAccessConfig };
      fundDocumentConfig.categories = FDAC;
      this.roleAccessMgmntService
        .saveFundDocumentAccessConfiguration(this.data.fundId, fundDocumentConfig)
        .subscribe((res) => {
          //this.fundDocumentAccessConfig.categories.push(aux);
        });
    }
    if (this.isDealRelated()) {
      this.fundDocumentAccessConfig.relatedRoles = this.documentRBACroles;
      let aux = this.fundDocumentAccessConfig.categories[this.fundDocumentAccessConfig.categories.length - 1];
      this.fundDocumentAccessConfig.whiteList = aux.whiteListUsers;
      this.fundDocumentAccessConfig.blackList = aux.blackListUsers;
      this.fundDocumentAccessConfig.authRoles = aux.authorizedRoles;
      let fundDocumentConfig: any = new FundDocumentAccessConfig();
      let FDAC: any[] = [...this.fundDocumentAccessConfig.categories];
      FDAC.pop();
      fundDocumentConfig = { ...this.fundDocumentAccessConfig };
      fundDocumentConfig.categories = FDAC;
      this.roleAccessMgmntService
        .saveDealDocumentAccessConfiguration(this.data.deal.id, fundDocumentConfig)
        .subscribe((res) => {
          // this.fundDocumentAccessConfig.categories.push(aux);
        });
      this.roleAccessMgmntService.generateNewDealDocumentConfigurationTask(id, fundDocumentConfig).subscribe(
        (res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'New Access Management Configuration Task sent successfully',
            'Success',
          );
        },
        (err) => {
          if (err.status == 404)
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Please consider defining referred user in parameters module',
              'Error',
            );
          if (err.status == 400 || err.status == 409) {
          }
        },
      );
    }
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }

  isFundRelated(): boolean {
    return !isNil(this.data) && !isNil(this.data.fundId);
  }

  isInvestorRelated(): boolean {
    return !isNil(this.data) && !isNil(this.data.investor);
  }

  isCompanyRelated(): boolean {
    return !isNil(this.data) && !isNil(this.data.company);
  }

  isDealRelated(): boolean {
    return !isNil(this.data) && !isNil(this.data.deal);
  }

  addCategory() {
    this.display = true;
  }

  handleCategoryChange() {}

  saveCategory() {
    if (
      this.selectedCategories[0] &&
      !this.fundDocumentAccessConfig.categories.find((el) => el.id == this.selectedCategories[0].id)
    ) {
      let aux: any = this.fundDocumentAccessConfig.categories[this.fundDocumentAccessConfig.categories.length - 1];
      this.fundDocumentAccessConfig.categories.pop();
      this.fundDocumentAccessConfig.categories.push(this.selectedCategories[0]);
      this.fundDocumentAccessConfig.categories.push(aux);
      this.fundDocumentAccessConfig.categories.forEach((cat) => {
        this.documentRBACroles.forEach((element) => {
          element.hasCategory[this.fundDocumentAccessConfig.categories.indexOf(cat)] = false;
        });
      });
      this.fundDocumentAccessConfig.categories.forEach((cat) => {
        if (cat && cat.authorizedRoles) {
          cat.authorizedRoles.forEach((element) => {
            if (this.documentRBACroles.find((el) => el.id == element.id))
              this.documentRBACroles.find((el) => el.id == element.id).hasCategory[
                this.fundDocumentAccessConfig.categories.indexOf(cat)
              ] = true;
          });
        }
      });
    }
    this.allOtherCategory.name = 'All Others';
    this.display = false;
    this.selectedCategories = [];
  }

  handleCategoryCheckboxChange(role, category, event) {
    if (event) {
      if (isNil(category.authorizedRoles)) {
        category.authorizedRoles = [];
      }
      if (!category.authorizedRoles.find((el) => el.id == role.id)) {
        category.authorizedRoles.push(role);
      }
    }
    if (!event) {
      let index = category.authorizedRoles.indexOf(category.authorizedRoles.find((el) => el.id == role.id));
      category.authorizedRoles.splice(index, 1);
    }
  }

  viewCategoryDetails(header) {
    let isPublicDealDocumentConfig: boolean = this.isDealRBAC && !this.dynamicConfiguration.confidential;
    if (header.id != null) isPublicDealDocumentConfig = false;
    if (this.data.isDealRBAC) {
      this.roleAccessMgmntService.getRelatedDynamicRole(this.data.deal.id).subscribe((res) => {
        if (header.authorizedRoles == undefined || header.authorizedRoles.length == 0) header.authorizedRoles = [res];
        let data = {
          readOnly: this.data.readOnly,
          operation: header,
          roles: this.documentRBACroles,
          isPublicDealDocumentConfig,
        };
        this.windowService
          .openWindowDeprecated(OperationAccessDetailsComponent, data, OPERATION_DETAILS_CONFIG)
          .then((window) => {
            window.onDataChange.subscribe((res) => {
              this.fundDocumentAccessConfig.categories.find((el) => el.id == res.id).authorizedRoles =
                res.authorizedRoles;
              this.fundDocumentAccessConfig.categories.find((el) => el.id == res.id).blackListUsers =
                res.blackListUsers;
              this.fundDocumentAccessConfig.categories.find((el) => el.id == res.id).authorizedUsers =
                res.authorizedUsers;
              this.fundDocumentAccessConfig.categories.find((el) => el.id == res.id).whiteListUsers =
                res.whiteListUsers;
              this.fundDocumentAccessConfig.categories.forEach((cat) => {
                this.documentRBACroles.forEach((element) => {
                  element.hasCategory[this.fundDocumentAccessConfig.categories.indexOf(cat)] = false;
                });
                cat.authorizedRoles.forEach((element) => {
                  if (this.documentRBACroles.find((el) => el.id == element.id)) {
                    this.documentRBACroles.find((el) => el.id == element.id).hasCategory[
                      this.fundDocumentAccessConfig.categories.indexOf(cat)
                    ] = true;
                  }
                });
              });
            });
          });
      });
    } else {
      let data = {
        readOnly: this.data.readOnly,
        operation: header,
        roles: this.documentRBACroles,
        isPublicDealDocumentConfig,
      };
      this.windowService
        .openWindowDeprecated(OperationAccessDetailsComponent, data, OPERATION_DETAILS_CONFIG)
        .then((window) => {
          window.onDataChange.subscribe((res) => {
            this.fundDocumentAccessConfig.categories.find((el) => el.id == res.id).authorizedRoles =
              res.authorizedRoles;
            this.fundDocumentAccessConfig.categories.find((el) => el.id == res.id).blackListUsers = res.blackListUsers;
            this.fundDocumentAccessConfig.categories.find((el) => el.id == res.id).authorizedUsers =
              res.authorizedUsers;
            this.fundDocumentAccessConfig.categories.find((el) => el.id == res.id).whiteListUsers = res.whiteListUsers;
            this.fundDocumentAccessConfig.categories.forEach((cat) => {
              this.documentRBACroles.forEach((element) => {
                element.hasCategory[this.fundDocumentAccessConfig.categories.indexOf(cat)] = false;
              });
              cat.authorizedRoles.forEach((element) => {
                if (this.documentRBACroles.find((el) => el.id == element.id)) {
                  this.documentRBACroles.find((el) => el.id == element.id).hasCategory[
                    this.fundDocumentAccessConfig.categories.indexOf(cat)
                  ] = true;
                }
              });
            });
          });
        });
    }
  }

  addRole() {
    const data = { availableRoles: this.availableRoles };
    this.windowService
      .openWindowDeprecated(
        RoleDialogComponent,
        data,
        this.windowConfigService.createConfig(ROLE_DIALOG_CONFIG, this.componentName.ADD_ROLES),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.dynamicRoles.push(...res);
          this.availableRoles = this.roles.filter((elt) => !this.dynamicRoles.some((role) => role.id == elt.id));
        });
      });
  }

  addRoleToDocumentRbac() {
    const data = {
      availableRoles: this.roles.filter((role) => !this.documentRBACroles.find((el) => el.id == role.id)),
    };
    this.windowService
      .openWindowDeprecated(
        RoleDialogComponent,
        data,
        this.windowConfigService.createConfig(ROLE_DIALOG_CONFIG, this.componentName.ADD_ROLES),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          if (this.documentRBACroles == undefined) {
            this.documentRBACroles = [];
          }
          this.documentRBACroles.push(...res);
        });
      });
  }

  deleteRole(role: Role) {
    this.confirmationDialogService
      .displayConfirmModal('Do you want to delete this role from the configuration?')
      .subscribe(() => {
        this.operationAccessUsers.forEach((operationConfig) => {
          operationConfig.authorizedRoles = operationConfig.authorizedRoles.reduce(
            (res, elt) => (elt.id !== role.id && res.push(elt), res),
            [],
          );
        });
        this.dynamicRoles.splice(
          this.dynamicRoles.findIndex((e) => e.id === role.id),
          1,
        );
        this.availableRoles = this.roles.filter((elt) => !this.dynamicRoles.some((role) => role.id == elt.id));
        this.availableRoles.forEach((elt) => {
          Object.keys(elt)
            .filter((key) => /^can/.test(key))
            .map((operationKey) => (elt[operationKey] = false));
        });
      });
  }

  deleteDocumentRBACRole(role: Role) {
    this.confirmationDialogService
      .displayConfirmModal('Do you want to delete this role from the configuration?')
      .subscribe(() => {
        this.documentRBACroles.splice(
          this.documentRBACroles.findIndex((e) => e.id === role.id),
          1,
        );
        this.fundDocumentAccessConfig.categories.forEach((cat) => {
          cat.authorizedRoles.splice(
            cat.authorizedRoles.findIndex((e) => e.id === role.id),
            1,
          );
        });
      });
  }

  isDisplayMode(): boolean {
    return !isNil(this.data.displayMode) && this.data.displayMode;
  }

  isDeletedRole(role): boolean {
    let newRoleSet: Role[] = [...this.data.configuration.selectedRoles];
    let deletedRoles: Role[] = isNil(this.data.currentConfiguration)
      ? []
      : this.data.currentConfiguration.selectedRoles.filter((role) => !newRoleSet.some((r) => role.id == r.id));
    return this.isDisplayMode() && this.showChanges && deletedRoles.some((r) => r.id == role.id);
  }

  isAddedRole(role): boolean {
    let oldRoleSet: Role[] = isNil(this.data.currentConfiguration)
      ? []
      : [...this.data.currentConfiguration.selectedRoles];
    let addedRoles: Role[] = this.data.configuration.selectedRoles.filter(
      (role) => !oldRoleSet.some((r) => role.id == r.id),
    );
    return this.isDisplayMode() && this.showChanges && addedRoles.some((r) => r.id == role.id);
  }

  hasChangedStateByOperation(role: Role, operation, checkForNewlyChecked: boolean): boolean {
    var currentRolesByOperation: Role[] = [];
    var newRolesByOperation: Role[] = [];
    if (
      !isNil(this.data.currentConfiguration) &&
      this.data.currentConfiguration.configurationByOperation.length != 0
    ) {
      this.data.currentConfiguration.configurationByOperation
        .filter((config) => config.operation == operation)
        .map((configuration) => {
          currentRolesByOperation = [...configuration.authorizedRoles];
        });
    }
    if (this.data.configuration.configurationByOperation.length != 0) {
      this.data.configuration.configurationByOperation
        .filter((config) => config.operation == operation)
        .map((configuration) => {
          newRolesByOperation = [...configuration.authorizedRoles];
        });
    }
    let stateChanged: boolean = checkForNewlyChecked
      ? !currentRolesByOperation.some((currentRole) => currentRole.id == role.id) &&
        newRolesByOperation.some((currentRole) => currentRole.id == role.id)
      : currentRolesByOperation.some((currentRole) => currentRole.id == role.id) &&
        !newRolesByOperation.some((currentRole) => currentRole.id == role.id);
    return this.isDisplayMode() && this.showChanges && stateChanged;
  }

  handleChangesState(event) {
    if (event.checked) {
      this.initializeGridFromConfigurationWithChanges();
    } else {
      this.initializeGridFromConfiguration();
    }
  }

  initializeGridFromConfigurationWithChanges() {
    if (
      !isNil(this.data.currentConfiguration) &&
      this.data.currentConfiguration.configurationByOperation.length != 0
    ) {
      this.data.currentConfiguration.configurationByOperation.map((config) => {
        this.operationAccessUsers
          .filter((operationConfig) => operationConfig.operation == config.operation)
          .forEach((configObj) => {
            let deletedRoles: Role[] = config.authorizedRoles.filter(
              (role) => !this.dynamicRoles.some((r) => role.id == r.id),
            );
            configObj.authorizedRoles.push(...deletedRoles);
          });
      });
    }
    if (
      !isNil(this.data.currentConfiguration) &&
      this.data.currentConfiguration.selectedRoles.length != 0
    ) {
      let deletedRoles: Role[] = this.data.currentConfiguration.selectedRoles.filter(
        (role) => !this.dynamicRoles.some((r) => role.id == r.id),
      );
      this.dynamicRoles.push(...deletedRoles);
    }
    this.operationAccessUsers.forEach((accessConfig) => {
      accessConfig.authorizedRoles.forEach((role) => {
        this.dynamicRoles
          .filter((r) => r.id == role.id)
          .map(
            (e: any) => (e[accessConfig.operation == CompanyOperationTypeEnum.VIEW ? 'canView' : 'canUpdate'] = true),
          );
      });
    });
  }

  initializeGridFromConfiguration() {
    Object.values(this.operationTypes).forEach((value) => {
      var accessByRole: OperationUserAccess = new OperationUserAccess();
      accessByRole.operation = value;
      this.operationAccessUsers.push(accessByRole);
    });
    if (this.data.readOnly == true) this.dynamicConfiguration = this.data.dynamicConfiguration;
    else this.dynamicConfiguration.id = this.data.configuration.id;
    if (this.dynamicConfiguration.configurationByOperation.length != 0) {
      this.dynamicConfiguration.configurationByOperation.map((config) => {
        this.operationAccessUsers
          .filter((operationConfig) => operationConfig.operation == config.operation)
          .forEach((configObj) => {
            configObj.authorizedRoles = [...config.authorizedRoles];
            configObj.whiteListUsers = [...config.whiteListUsers];
            configObj.blackListUsers = [...config.blackListUsers];
            configObj.authorizedUsers = [...config.authorizedUsers];
          });
      });
    }
    this.dynamicRoles = [...this.data.configuration.selectedRoles];
    this.operationAccessUsers.forEach((accessConfig) => {
      accessConfig.authorizedRoles.forEach((role) => {
        this.dynamicRoles
          .filter((r) => r.id == role.id)
          .map(
            (e: any) => (e[accessConfig.operation == CompanyOperationTypeEnum.VIEW ? 'canView' : 'canUpdate'] = true),
          );
      });
    });
  }

  isGeneratedRole(role: Role): boolean {
    return (
      !isNil(this.dynamicConfiguration.generatedRole) &&
      this.dynamicConfiguration.generatedRole.id == role.id
    );
  }

  isConfidential(): boolean {
    return this.dynamicConfiguration.confidential;
  }

  getBehavioralDescription(): string {
    if (this.isDealRBAC)
      return `By default, this deal and its related documents are visible ${
        this.dynamicConfiguration.confidential
          ? 'and editable only by the deal team.'
          : 'to all users and can be edited only by the deal team.'
      }`;
    return `By default, this ${this.isCompanyRelated() ? 'company' : 'investor'} is visible ${
      this.dynamicConfiguration.confidential
        ? `and editable by only the ${this.isCompanyRelated() ? 'company' : 'investor'}\'s owner.`
        : `to all users and can be edited by only the ${this.isCompanyRelated() ? 'company' : 'investor'}\'s owner.`
    }`;
  }
}
