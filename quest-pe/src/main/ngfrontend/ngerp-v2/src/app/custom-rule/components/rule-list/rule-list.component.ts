import { Component, OnInit } from '@angular/core';
import { UntypedFormBuilder } from '@angular/forms';
import { TranslateService } from '@ngx-translate/core';
import { getFields, NotificationStatusEnum, Rule } from 'models-lib';
import { CommitteeListComponent } from 'src/app/committee-meeting/components/committee-list/committee-list.component';
import { ActivitiesWindowComponent } from 'src/app/crm-activity/components/activities-window/activities-window.component';
import { ContactWindowComponent } from 'src/app/crm-contact/components/contact-window/contact-window.component';
import { ContactTypesEnum } from 'src/app/crm-contact/models/ContactTypes';
import { DealsComponent } from 'src/app/deal/components/deals/deals.component';
import { ActiveFundComponent } from 'src/app/fund/components/active-fund/active-fund.component';
import { InvestorVehiclesComponent } from 'src/app/investors/components/investor-vehicles/investor-vehicles.component';
import { InvestorsComponent } from 'src/app/investors/components/investors/investors.component';
import { InvestorTypes } from 'src/app/investors/models/InvestorEnum';
import { CommiteeMemberListComponent } from 'src/app/shareholders-and-governance/components/commitee-member-list/commitee-member-list.component';
import { UsersComponent } from 'src/app/user-management/components/users/users.component';
import { TableUtil } from 'src/app/utils/models/table-util';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { isNil } from 'lodash';
import { LanguageService, LARGE, TableDirective } from 'utils-lib';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_COMPANY,
  INTRO_CONFIG_COMMITEE,
  INTRO_CONFIG_COMPLIANCE,
  INTRO_CONFIG_CONTACT,
  INTRO_CONFIG_FUND,
  INTRO_CONFIG_INVESTOR,
  INTRO_CONFIG_PIPELINE,
  WindowConfigService,
  WindowService,
  INTRO_CONFIG_ADMINISTRATION,
} from 'window-lib';
import { TableConfig } from '../../custom-rule-config';
import { RuleService } from '../../services/rule.service';
import { AddRuleComponent } from '../add-rule/add-rule.component';
import { NewCompaniesListComponent } from 'src/app/company/components/new-companies-list/new-companies-list.component';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { FundLiberationComponent } from '../../../fund-liberation/components/fund-liberation/fund-liberation.component';

@Component({
  selector: 'app-rule-list',
  templateUrl: './rule-list.component.html',
  styleUrls: ['./rule-list.component.css'],
})
export class RuleListComponent implements OnInit {
  ruleId: number;
  rules: Rule[] = [];
  tableDirective: TableDirective;
  totalRecords: number = 0;
  hasUpdateAccess: boolean = true;
  nonDeletableRuleIds: number[] = [];
  translationData: any;
  applyAccessRights: boolean = true;
  tableUtil: TableUtil;
  items: any;
  destroyed$: Subject<{}> = new Subject();
  constructor(
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    public globalDeleteService: GlobalDeleteService,
    private ruleService: RuleService,
    private fb: UntypedFormBuilder,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public featureToggleService: FeatureToggleService,
    private translate: TranslateService,
    private permissionService: PermissionService,
    private languageService: LanguageService,
  ) {}

  ngOnInit(): void {
    this.translationData = this.translate.instant('RULE_LIST');
    this.initButtons();
    this.tableUtil = new TableUtil(
      this.ruleService.loadRules,
      this.getRuleTableColumns,
      null,
      TableConfig.getFieldMapping(),
    );

    this.ruleService.getNonDeletableRuleIds().subscribe(
      (res) => (this.nonDeletableRuleIds = res),
      (error) => console.log(error),
    );
    console.log(this.rules);
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.getPage(this.tableDirective.currentPage).subscribe();
      });
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  get lang(): string {
    return this.languageService.lang;
  }
  removeRule(id) {
    this.confirmationDialogService.displayConfirmModal(this.translationData.DELETE_WARNING).subscribe((res) => {
      this.ruleService.removeRule(id).subscribe(
        (res) => {
          if (res) {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              this.translationData.MESSAGE.DELETE_SUCCESS.DETAIL,
              this.translationData.MESSAGE.DELETE_SUCCESS.SUMMARY,
            );
            setTimeout(() => {
              this.refreshPage();
            }, 500);
          }
        },
        (error) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            this.translationData.MESSAGE.DELETE_FAILURE.DETAIL,
            this.translationData.MESSAGE.DELETE_FAILURE.SUMMARY,
          );
          this.refreshPage();
        },
      );
    });
  }
  refreshPage() {
    this.tableDirective.reloadTable();
    this.ruleService.getNonDeletableRuleIds().subscribe(
      (res) => {
        this.nonDeletableRuleIds = res;
      },
      (error) => console.log(error),
    );
  }
  editRule(rule: Rule) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_COMPLIANCE.editComplianceRule;
    this.windowService
      .openWindow(
        AddRuleComponent,
        rule,
        this.windowConfigService.createConfig(windowConf, this.translationData.EDIT_RULE),
      )
      .then((window) =>
        window.onDataChange.subscribe((res) => {
          console.log(res);
          this.tableDirective.getPage(this.tableDirective.currentPage).subscribe((res) => {});
        }),
      );
  }
  addRule() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_COMPLIANCE.addComplianceRule;
    this.windowService
      .openWindow(
        AddRuleComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.translationData.ADD_RULE),
      )
      .then((window) =>
        window.onDataChange.subscribe((res) => {
          this.tableDirective.getPage(this.tableDirective.currentPage).subscribe();
        }),
      );
  }
  getClassName(classPath) {
    return classPath.slice(classPath.lastIndexOf('.') + 1);
  }
  applyRule(rule: Rule) {
    let data: any = { ruleRelated: true, ruleId: rule.id, applyAccessRights: this.applyAccessRights };
    let className = this.getClassName(rule.scope.classPath);
    console.log(className);
    switch (className) {
      case 'Contact': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_CONTACT.listContacts;
        data.contactType = ContactTypesEnum.CONTACTS;
        this.windowService.openWindow(
          ContactWindowComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.translationData.CONTACTS),
        );
        break;
      }
      case 'Company': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMPANY.listCompanies;
        this.windowService.openWindow(
          NewCompaniesListComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.translationData.COMPANIES),
        );
        break;
      }
      case 'Deal': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.listDeals;
        let dealData: any = { ...data };
        dealData.ruleRelated = false;
        this.windowService.openWindow(
          DealsComponent,
          dealData,
          this.windowConfigService.createConfig(windowConf, this.translationData.DEALS),
        );
        break;
      }
      case 'Investor': {
        let investorData: any = { ...data };
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.listInvestors;
        investorData.investorType = InvestorTypes.ALL_INVESTORS;
        this.windowService.openWindow(
          InvestorsComponent,
          investorData,
          this.windowConfigService.createConfig(windowConf, this.translationData.INVESTOR),
        );
        break;
      }
      case 'Fund': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_FUND.listFunds;
        this.windowService.openWindow(
          ActiveFundComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.translationData.FUND),
        );
        break;
      }
      case 'SubFund': {
        let subFundData: any = { ...data, isGlobal: true };
        let windowConf = { ...LARGE };
        this.windowService.openWindow(
          FundLiberationComponent,
          subFundData,
          this.windowConfigService.createConfig(windowConf, this.translationData.RELEASE),
        );
        break;
      }
      case 'AIUser': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.users;
        this.windowService.openWindow(
          UsersComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.translationData.USERS),
        );
        break;
      }
      case 'Activity': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_CONTACT.activities;
        this.windowService.openWindow(
          ActivitiesWindowComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.translationData.ACTIVITIES),
        );
        break;
      }
      case 'CommitteeMeeting': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMMITEE.committeeList;
        this.windowService.openWindow(
          CommitteeListComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.translationData.COMMITTEE_MEETING),
        );
        break;
      }
      case 'CommitteeMember': {
        this.windowService.openWindow(
          CommiteeMemberListComponent,
          data,
          this.windowConfigService.createConfig(LARGE, this.translationData.COMMITTEE_MEMBERS),
        );
        break;
      }
      case 'InvestorVehicle': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.listInvestorVehicles;
        let investorData: any = { ...data };

        investorData.investorType = InvestorTypes.VEHICLES;
        this.windowService.openWindow(
          InvestorVehiclesComponent,
          investorData,
          this.windowConfigService.createConfig(windowConf, this.translationData.VEHICLE),
        );
        break;
      }
    }
  }

  getRelatedFields(rule: Rule) {
    return getFields(rule, this.lang);
  }

  getRuleTableColumns = () => {
    return TableConfig.getRuleTableColumns(this.featureToggleService);
  };

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }

  initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: this.translationData.APPLY_ACCESS_RIGHTS,
          tooltipPosition: 'top',
        },
        command: () => {
          this.applyAccessRights = !this.applyAccessRights;
          console.log(this.applyAccessRights);
          this.updateIcons();
          this.updateLabel();
        },
      },
    ];
    this.updateIcons();
    this.updateLabel();
  }

  updateIcons() {
    this.items[0].icon = this.applyAccessRights ? 'fa fa-lock' : 'fa fa-unlock';
  }
  updateLabel() {
    this.items[0].tooltipOptions = {
      ...this.items[0].tooltipOptions,
      tooltipLabel: this.applyAccessRights
        ? this.translationData.APPLY_ACCESS_RIGHTS
        : this.translationData.DO_NOT_APPLY_ACCESS_RIGHTS,
    };
    this.items = [...this.items];
  }
}
