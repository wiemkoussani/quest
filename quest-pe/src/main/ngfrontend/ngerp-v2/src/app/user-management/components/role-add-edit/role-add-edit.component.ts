import { Component, OnInit, Input, Output, EventEmitter, Renderer2, ElementRef } from '@angular/core';
import { Role, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { RolesService } from '../../services/roles.services';
import { Operations } from '../../models/operations';
import { UsersService } from '../../services/users.services';
import { Message, MessageService, SelectItem } from 'primeng/api';
import { ConfirmationDialogService, WindowService, WindowConfigService } from 'window-lib';
import { noop } from 'rxjs';
import { WhitelistManagementComponent } from '../whitelist-management/whitelist-management.component';
import { MEDIUM, AuditComponent } from 'utils-lib';
import { ROLE_TYPES, TEAM_OPTIONS } from '../../user-management.config';
import { isNil } from 'lodash';
import { RoleParameters } from '../../models/role-parameters';
import { TestBed } from '@angular/core/testing';
import { map } from 'rxjs/operators';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { TranslateService } from '@ngx-translate/core';

enum ModuleShowOperations {
  PORTFOLIO = 'portfolio',
  INVESTOR = 'investor',
  FUND = 'fund',
  PIPELINE = 'pipeline',
  FUNDRAISING = 'fundRaising',
  CONTACT = 'contact',
  USERMANAGEMENT = 'userManagement',
  PARAMETER = 'parameter',
  ADMINISTRATION = 'administration',
  COMMITTEE = 'committee',
  COMPLIANCE = 'compliance',
  DELIVERABLE = 'deliverable',
  COMPANY = 'company',
}

@Component({
  selector: 'app-role-add-edit',
  templateUrl: './role-add-edit.component.html',
  styleUrls: ['./role-add-edit.component.css'],
  providers: [UsersService, UsersService, RolesService],
})
export class RoleAddEditComponent extends AuditComponent implements OnInit {
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  id: number;
  roleTosave: any = [];
  role: Role = new Role();
  title: string;
  operationList: any[];
  allOperations: any[];
  public checkedListToSave: Operations[];
  public checkedCommitteeOperationListToSave: any[];
  public checkedMetricOperationListToSave: any[];
  selectedContacts: string[] = [];
  alreadyExists: boolean = false;
  translateData: any;
  portfolioOperations: string[] = [
    'addActionPlan',
    'editActionPlan',
    'addAlert',
    'editAlert',
    'addReceivable',
    'editReceivable',
    'importPortfolioCompaniesFromExcel',
    'exportActionPlansToExcel',
    'editPortfolioCompanies',
    'addPortfolioValuation',
    'editPortfolioValuation',
    'removePortfolioValuation',
    'exportPortfolioValuationToExcel',
    'importPortfolioValuationToExcel',
  ];
  investorOperations: string[] = [
    'exportInvestorsToExcel',
    'addInvestor',
    'editInvestor',
    'importInvestorsFromExcel',
    'removeInvestor',
  ];
  fundOperations: string[] = [
    'exportFundPortfolioToExcel',
    'addFund',
    'editFund',
    'addFundCashflow',
    'editFundCashflow',
    'removeFund',
    'exportFundCashflowToExcel',
    'removeFundCashflow',
    'importFundCashflowToExcel',
    'addCapitalCall',
    'editCapitalCall',
    'removeCapitalCall',
    'importCapitalCall',
    'exportCapitalCall',
    'importFunds',
    'exportFunds',
  ];
  pipelineOperations: string[] = [
    'addDeal',
    'editDeal',
    'removeDeal',
    'exportDealsToExcel',
    'viewOverview',
    'viewAllDetails',
    'importDeals',
  ];
  fundRaisingOperations: string[] = [
    'addFundRaising',
    'editFundRaising',
    'addEvent',
    'removeFundRaising',
    'exportFundRaisingToExcel',
    'removeEvent',
  ];
  contactOperations: string[] = [
    'addContact',
    'editContact',
    'addActivity',
    'editActivity',
    'removeContact',
    'importContactsFromExcel',
    'exportContactsToExcel',
    'removeActivity',
    'showPrivateEmail',
    'showPrivatePhone',
    'showPrivateDocument',
    'addFollowUp',
    'editFollowUp',
    'deleteFollowUp',
  ];
  userManagementOperations: string[] = [
    'addUser',
    'updateProfile',
    'addRole',
    'addPortalCompany',
    'removeUser',
    'removeRole',
    'addPortalInvestor',
    'editRole',
  ];
  parameterOperations: string[] = ['addParameters', 'editParameters', 'removeParameters'];
  administrationOperations: string[] = ['showUserManagementModule', 'showParametersModule'];
  committeeOperations: any[] = [];
  metricOperations: any[] = [];
  committeeOperationsList: any[] = ['showCommitteeFollowUpTopic'];
  companyOperations: any[] = [
    'addCompany',
    'editCompany',
    'removeCompany',
    'exportCompanyToExcel',
    'importCompanyToExcel',
  ];
  deliverableOperations: any[] = [
    'addTask',
    'editTask',
    'removeTask',
    'addMetrics',
    'editMetrics',
    'removeMetrics',
    'exportMetrics',
    'importMetric',
    'manageConfiguration',
  ];
  complianceOperations: any[] = [
    'addRule',
    'editRule',
    'removeRule',
    'addComplianceAlert',
    'editComplianceAlert',
    'removeComplianceAlert',
    'manageAccessRights',
    'applyAccessRights',
  ];

  roleTypes: SelectItem[] = ROLE_TYPES;
  teamOptions: SelectItem[] = TEAM_OPTIONS;
  params: RoleParameters = new RoleParameters();
  submitted: boolean = false;

  moduleOperationsMap: Map<string, any> = new Map<string, any>();

  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private rolesService: RolesService,
    private usersService: UsersService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private translateService: TranslateService,
  ) {
    super(sharedService);
    this.roleTosave = [];
    this.operationList = [];
    this.selectedContacts = [];
    this.allOperations = [];
    this.checkedListToSave = [];
    this.checkedCommitteeOperationListToSave = [];
    this.checkedMetricOperationListToSave = [];
    this.moduleOperationsMap.set(ModuleShowOperations.PORTFOLIO, { operations: this.portfolioOperations });
    this.moduleOperationsMap.set(ModuleShowOperations.INVESTOR, { operations: this.investorOperations });
    this.moduleOperationsMap.set(ModuleShowOperations.FUND, { operations: this.fundOperations });
    this.moduleOperationsMap.set(ModuleShowOperations.PIPELINE, { operations: this.pipelineOperations });
    this.moduleOperationsMap.set(ModuleShowOperations.FUNDRAISING, { operations: this.fundRaisingOperations });
    this.moduleOperationsMap.set(ModuleShowOperations.CONTACT, { operations: this.contactOperations });
    this.moduleOperationsMap.set(ModuleShowOperations.USERMANAGEMENT, { operations: this.userManagementOperations });
    this.moduleOperationsMap.set(ModuleShowOperations.PARAMETER, { operations: this.parameterOperations });
    this.moduleOperationsMap.set(ModuleShowOperations.ADMINISTRATION, { operations: this.administrationOperations });
    this.moduleOperationsMap.set(ModuleShowOperations.COMMITTEE, { operations: this.committeeOperationsList });
    this.moduleOperationsMap.set(ModuleShowOperations.COMPANY, { operations: this.companyOperations });
    this.moduleOperationsMap.set(ModuleShowOperations.DELIVERABLE, { operations: this.deliverableOperations });
    this.moduleOperationsMap.set(ModuleShowOperations.COMPLIANCE, { operations: this.complianceOperations });
  }

  ngOnInit() {
    this.getParameters();
    this.getCommitteeOperations();
    this.getMetricOperations();
    if (!isNil(this.data.role)) {
      this.role = this.data.role;
      this.role.roleObj = this.roleTypes.filter((option) => option.value == this.data.role.roleType)[0];
      this.role.funds.length != 0 ? (this.role.team = this.teamOptions[1]) : noop();
      this.role.deals.length != 0 ? (this.role.team = this.teamOptions[0]) : noop();
      this.role.deals.map((deal) => {
        deal.fullName = `${deal.companyName} (${deal.fundShortName})`;
      });
      for (let role of this.role.operations) {
        this.operationList.push(role.operation);
      }
      for (let role of this.role.committeeOperations) {
        this.operationList.push(role.operation);
      }
      for (let metricOperation of this.role.metricOperations) {
        this.operationList.push(metricOperation.operation);
      }
    } else {
      this.role.roleObj = this.roleTypes.filter((option) => option.value == this.data.roleType)[0];
    }
    if (!isNil(this.data.role)) {
      this.title = 'Edit role';
    } else {
      this.title = 'Add role';
    }
  }

  setRoleOperations() {
    this.role.roleObj = this.roleTypes.filter((option) => option.value == this.data.role.roleType)[0];
    this.role.funds.length != 0 ? (this.role.team = this.teamOptions[1]) : noop();
    this.role.deals.length != 0 ? (this.role.team = this.teamOptions[0]) : noop();
    this.role.deals.map((deal) => {
      deal.fullName = `${deal.companyName} (${deal.fundShortName})`;
    });
    for (let role of this.role.operations) {
      this.operationList.push(role.operation);
    }
    for (let role of this.role.committeeOperations) {
      this.operationList.push(role.operation);
    }
  }

  getCommitteeOperations() {
    this.committeeOperations = [
      { operation: 'addCommittee', label: this.translateData.ADD_COMMITTEE, memberShip: false },
      { operation: 'editCommittee', label: this.translateData.EDIT_COMMITTEE, memberShip: false },
    ];
    this.rolesService.getCommitteeOperationsMap().subscribe((res) => {
      for (var i in res) {
        this.committeeOperations.push({ label: res[i].label, operation: res[i].operation, membership: true });
      }
      this.committeeOperations.forEach((committee) => this.committeeOperationsList.push(committee.operation));
      this.moduleOperationsMap.set(ModuleShowOperations.COMMITTEE, { operations: this.committeeOperationsList });
    });
  }

  getMetricOperations() {
    this.rolesService.getMetricOperationsMap().subscribe((res) => {
      for (var i in res) {
        this.metricOperations.push({ label: res[i].label, operation: res[i].operation, metricOperation: res[i] });
      }
      this.metricOperations.forEach((metric) => this.deliverableOperations.push(metric.operation));
      this.moduleOperationsMap.set(ModuleShowOperations.DELIVERABLE, { operations: this.deliverableOperations });
    });
  }
  toCamelCase = function (test) {
    if (test.length == 0) return '';
    let STR = test
      .toLowerCase()
      .trim()
      .split(/[ -_]/g)
      .map((word) => word.replace(word[0], word[0].toString().toUpperCase()))
      .join('');
    return STR.replace(STR[0], STR[0].toLowerCase());
  };

  validateRoleName() {
    this.alreadyExists = false;
    this.rolesService.getRole(this.data.roleType).subscribe((res) => {
      res.map((rolesList) => {
        if (this.role.roleDto == rolesList.roleDto) {
          this.alreadyExists = true;
        }
      });
    });
  }

  save(invalidForm: boolean) {
    this.submitted = true;
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Role name may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.rolesService.getAllOperations().subscribe((res) => {
      let operations = res[0];
      let committeeOperations = res[1];
      for (var i in operations) {
        if (this.operationList.includes(operations[i].operation)) {
          this.checkedListToSave.push(operations[i]);
        }
      }
      for (var i in committeeOperations) {
        if (this.operationList.includes(committeeOperations[i].operation)) {
          this.checkedCommitteeOperationListToSave.push(committeeOperations[i]);
        }
      }
      for (var i in this.metricOperations) {
        if (this.operationList.includes(this.metricOperations[i].operation)) {
          this.checkedMetricOperationListToSave.push(this.metricOperations[i].metricOperation);
        }
      }
      this.role.operations = this.checkedListToSave;
      this.role.committeeOperations = this.checkedCommitteeOperationListToSave;
      this.role.metricOperations = this.checkedMetricOperationListToSave;
      this.role.disabled = false;
      this.role.roleType = this.role.roleObj.value;
      console.log('role to be saved ==>', this.role);
      if (this.role.id) {
        this.rolesService.putRole(this.role).subscribe(
          (res) => {
            this.globalMessageService.NotificationPopupGenerator(
              NotificationStatusEnum.Success,
              NotificationTypeEnum.Edit,
              EntityEnum.ROLE,
            );
            this.dataChangeEvent.emit(res);
            this.closeEvent.emit();
          },
          (error) => {
            this.globalMessageService.NotificationPopupGenerator(
              NotificationStatusEnum.Error,
              NotificationTypeEnum.Edit,
              EntityEnum.ROLE,
            );
          },
        );
      } else {
        if (this.operationList.length == 0 && this.role.roleType == 'STATIC') {
          this.confirmationDialogService.displayAlertModal('Please select at least one operation !');
        } else {
          this.rolesService.postNewRole(this.role).subscribe(
            (res) => {
              this.globalMessageService.NotificationPopupGenerator(
                NotificationStatusEnum.Success,
                NotificationTypeEnum.Save,
                EntityEnum.ROLE,
              );
              this.dataChangeEvent.emit(res);
              this.closeEvent.emit();
              for (let role of this.role.operations) {
                this.operationList.push(role.operation);
              }
            },
            (error) => {
              this.globalMessageService.NotificationPopupGenerator(
                NotificationStatusEnum.Error,
                NotificationTypeEnum.Save,
                EntityEnum.ROLE,
              );
            },
          );
        }
      }
    });
  }

  handleModuleOperations(event, moduleName: string, operationModuleName: string) {
    !event.checked || !event.checked.includes(operationModuleName)
      ? this.uncheckModuleOperations(this.moduleOperationsMap.get(moduleName).operations)
      : noop();
    if (
      moduleName == ModuleShowOperations.ADMINISTRATION &&
      (!event.checked || !event.checked.includes(operationModuleName))
    ) {
      this.uncheckModuleOperations(this.userManagementOperations);
      this.uncheckModuleOperations(this.parameterOperations);
    }
    if (
      moduleName == ModuleShowOperations.CONTACT &&
      (!event.checked || !event.checked.includes(operationModuleName))
    ) {
      this.role.emailBlackList = [];
      this.role.phoneBlackList = [];
      this.role.documentBlackList = [];
    }
  }

  uncheckModuleOperations(moduleOperations: any[]) {
    this.operationList
      .filter((operation) => moduleOperations.includes(operation))
      .map((res) => this.operationList.splice(this.operationList.indexOf(res), 1));
  }

  manageBlackList(relatedTo: string) {
    let data: any = { users: [] };
    data.users =
      relatedTo == 'Email'
        ? this.role.emailBlackList
        : relatedTo == 'Phone'
        ? this.role.phoneBlackList
        : this.role.documentBlackList;
    this.windowService
      .openWindowDeprecated(
        WhitelistManagementComponent,
        data,
        this.windowConfigService.createConfig(MEDIUM, 'BlackList Management'),
      )
      .then((window) => {
        window.onDataChange.subscribe((users) => {
          relatedTo == 'Email'
            ? (this.role.emailBlackList = [...users])
            : relatedTo == 'Phone'
            ? (this.role.phoneBlackList = [...users])
            : (this.role.documentBlackList = [...users]);
        });
      });
  }

  initWhitelist(event, relatedTo, operationName) {
    !event.checked || !event.checked.includes(operationName)
      ? relatedTo == 'Email'
        ? (this.role.emailBlackList = [])
        : relatedTo == 'Phone'
        ? (this.role.phoneBlackList = [])
        : (this.role.documentBlackList = [])
      : noop();
  }

  handleTypeChange() {
    if (!this.isDynamic()) {
      this.operationList = [];
      this.role.operations = [];
      this.role.team = null;
      this.role.offices = [];
      this.role.funds = [];
      this.role.deals = [];
      this.role.staticRoles = [];
    } else {
      this.operationList = [];
      this.role.operations = [];
      this.role.documentBlackList = [];
      this.role.emailBlackList = [];
      this.role.phoneBlackList = [];
    }
  }

  isDynamic(): boolean {
    return !isNil(this.role.roleObj) && this.role.roleObj.value == 'DYNAMIC';
  }

  isFundTeam(): boolean {
    return !isNil(this.role.team) && this.role.team.value == 'FUND';
  }

  isDealTeam(): boolean {
    return !isNil(this.role.team) && this.role.team.value == 'DEAL';
  }

  getParameters() {
    this.rolesService.getParameters().subscribe((res) => {
      this.params.offices = res.offices;
      this.params.funds = res.funds;
      this.params.staticRoles = res.staticRoles;
      this.params.deals = res.deals;
      this.params.deals.map((deal) => {
        deal.fullName = `${deal.companyName} (${deal.fundShortName})`;
      });
      this.params.positions = res.positions;
    });
    this.translateService.get('USER_MANAGER').subscribe((data) => {
      this.translateData = data;
    });
  }

  handleTeamChange() {
    this.isFundTeam() ? (this.role.deals = []) : (this.role.funds = []);
  }

  onClearTeam() {
    this.role.team = null;
    this.role.deals = this.role.funds = [];
  }

  cancel() {
    this.closeEvent.emit();
  }

  invalidSave(): boolean {
    return (
      isNil(this.role.roleDto) ||
      this.alreadyExists ||
      isNil(this.role.roleObj) ||
      (this.role.roleObj.value == this.roleTypes[0].value
        ? false
        : this.role.offices.length == 0 &&
          this.role.staticRoles.length == 0 &&
          this.role.positions.length == 0 &&
          this.role.funds.length == 0 &&
          this.role.deals.length == 0)
    );
  }
}
