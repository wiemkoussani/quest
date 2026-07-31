import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { ConflictedJointEntity } from '../../models/conflicted-joint-entity';
import {
  WindowService,
  WindowConfigService,
  ConfirmationDialogService,
  WindowConfig,
  INTRO_CONFIG_ADMINISTRATION,
} from 'window-lib';
import { InvestorDetailsComponent } from 'src/app/investors/components/investor-details/investor-details.component';
import { DealDetailsComponent } from 'src/app/pipeline/components/deal-details/deal-details.component';
import { FUND_DETAILS_CONFIG } from 'src/app/fund/fund.config';
import { FundRaisingOverviewComponent } from 'src/app/fund-raising-opportunity/components/fund-raising-overview/fund-raising-overview.component';
import { FUND_RAISING_OPPORTUNITY_CONFIG } from 'src/app/fund-raising-opportunity/fund-raising-opportunity.config';
import { FundRaisingOpportunityService } from 'src/app/fund-raising-opportunity/services/fund-raising-opportunity.service';
import { PipelineService } from 'src/app/pipeline/services/pipeline.service';
import { CompanyDetailsComponent } from 'src/app/company/components/company-details/company-details/company-details.component';
import { COMPANY_DEAL_CONFIG } from 'src/app/pipeline/pipeline.config';
import { PermissionService } from '../../services/permission.service';
import { InvestmentCashflowsService } from 'src/app/investment-cashflows/services/investment-cashflows.service';
import { Cashflow } from 'src/app/investment-cashflows/models/cashflow';
import { isNil } from 'lodash';
import CashflowDialogComponent from 'src/app/investment-cashflows/components/cashflow-dialog/cashflow-dialog.component';
import { CASHFLOWS_CONFIG } from 'src/app/investment-cashflows/cashflow-config';
import { SpvDetailsComponent } from 'src/app/portfolio/components/spv/spv-details/spv-details.component';
import { SPV_DETAILS_CONFIG } from 'src/app/portfolio/portfolio.config';
import { LoansDialogComponent } from 'src/app/loans/components/loans-dialog/loans-dialog.component';
import { LoansService } from 'src/app/loans/services/loans.service';
import { LOANS_DIALOG_CONFIG } from 'src/app/loans/loans-config';
import { UserAddEditComponent } from 'src/app/user-management/components/user-add-edit/user-add-edit.component';
import { UsersService } from 'src/app/user-management/services/users.services';
import { ADD_INVESTOR_PORTAL, EDIT_USER_CONFIG } from 'src/app/user-management/user-management.config';
import { InvestorPrtalManagementAddEditComponent } from 'src/app/user-management/components/investor-prtal-management-add-edit/investor-prtal-management-add-edit.component';
import { InvestorporatlmanagmentService } from 'src/app/user-management/services/investorportalmanagment.services';
import { CompanyPortalManagementAddEditComponent } from 'src/app/user-management/components/company-portal-management-add-edit/company-portal-management-add-edit.component';
import { CompanyportalmanagmentService } from 'src/app/user-management/services/company-portal-management.services';
import { DeleteConfigurationComponent } from 'src/app/parameters/components/delete-configuration/delete-configuration.component';
import { ACTIONS_CONFIG } from 'src/app/actions-steps/actions-config';
import { AddDelegationComponent } from 'src/app/tasks/components/add-delegation/add-delegation.component';
import { LARGE, MEDIUM } from 'utils-lib';

import { OverviewComponent } from 'src/app/committee-meeting/components/profile/overview/overview.component';
import { DealVisibility, NotificationStatusEnum } from 'models-lib';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { TranslateService } from '@ngx-translate/core';
import { ContactDetailsComponent } from 'src/app/crm-contact/components/contact-details/contact-details.component';
import { ContactService } from '../../../crm-contact/services/contact.service';
import { FundDetailsComponent } from '../../../fund/components/fund-details/fund-details.component';
import { AddSharingRuleComponent } from 'src/app/access-rights/components/add-sharing-rule/add-sharing-rule.component';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { MessageService } from 'primeng/api';
import { InstrumentEditComponent } from '../../../instruments/components/instrument-edit/instrument-edit.component';
import { InstrumentTypeEnum } from '../../../instruments/models/instrument-type-enum';
import { GlobalMessageService } from '../../services/global-message.service';
import { AlertDelegationComponent } from '../../../alerts/components/add-delegation/alert-delegation.component';
import { WorkflowConfigurationComponent } from '../../../workflow/components/workflow-configuration/workflow-configuration.component';
import { ProcessDefinitionDetailsComponent } from '../../../process-builder/components/process-definition-details/process-definition-details.component';
import { ProcessBuilderService } from '../../../process-builder/services/process-builder.service';

@Component({
  selector: 'app-deletion-details',
  templateUrl: './deletion-details.component.html',
  styleUrls: ['./deletion-details.component.css'],
  providers: [InvestmentCashflowsService, LoansService],
})
export class DeletionDetailsComponent implements OnInit {
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private fundRaisingOpportunityService: FundRaisingOpportunityService,
    private pipelineService: PipelineService,
    private permissionService: PermissionService,
    private confirmationDialogService: ConfirmationDialogService,
    private cashflowsService: InvestmentCashflowsService,
    private loansService: LoansService,
    private UsersServices: UsersService,
    private investorporatlmanagmentService: InvestorporatlmanagmentService,
    private companyportalmanagmentService: CompanyportalmanagmentService,
    private overviewService: DealCompanyOverviewService,
    private translateService: TranslateService,
    private contactService: ContactService,
    private accessRightsService: AccessRightsService,
    private messageService: MessageService,
    private globalMessageService: GlobalMessageService,
    private processService: ProcessBuilderService,
  ) {
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }

  @Input() data: any;
  @Output() closeEvent = new EventEmitter();

  details: any;
  conflictedEntities: ConflictedJointEntity[] = [];
  entityName: string;
  msg: string;
  ownershipCategories = [
    'Investor Owner',
    'Investor Vehicle Owner',
    'Deal Owner',
    'Company Owner',
    'Contact Owner',
    'Fund Owner',
  ];

  ngOnInit() {
    console.log('data==>', this.data);
    this.conflictedEntities = [...this.data.conflictedJointsEntites];
    var isHTML = RegExp.prototype.test.bind(/(<([^>]+)>)/i);
    this.conflictedEntities.forEach((conflictedEntity) => {
      conflictedEntity.relatedEntities.map((relatedEntity) => {
        if (isHTML(relatedEntity.name)) relatedEntity.isFroalaView = true;
        else relatedEntity.isFroalaView = false;
      });
    });
    this.conflictedEntities.forEach((entity) => {
      entity.relatedEntities = entity.relatedEntities.filter((r) => r.id != null);
    });
    this.conflictedEntities = this.conflictedEntities.filter((e) => e.relatedEntities.length > 0);
    console.log(this.conflictedEntities);
    this.entityName = this.data.entityName;
    this.msg = `${this.entityName} cannot be deleted!`;
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  async showSearchItem(selectedItem, categoryIdx, idx) {
    console.log('selected item ===>', selectedItem);
    switch (selectedItem.type) {
      case 'INVESTOR': {
        if (this.hasPermission('editInvestor')) {
          this.windowService.openWindowDeprecated(
            InvestorDetailsComponent,
            selectedItem,
            this.windowConfigService.createConfig(LARGE, selectedItem.name),
          );
        } else {
          this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
        }
        break;
      }
      case 'INVESTOR_VEHICLE': {
        this.windowService.openWindowDeprecated(
          InvestorDetailsComponent,
          { isInvestorVehicle: true, investorVehicle: selectedItem, id: selectedItem.id },
          this.windowConfigService.createConfig(LARGE, selectedItem.name),
        );
        break;
      }
      case 'DEAL': {
        if (this.hasPermission('editDeal')) {
          let title: string = selectedItem.name;
          selectedItem.operation = 'profile';
          await this.overviewService
            .checkDealVisibility(selectedItem.id)
            .toPromise()
            .then((res) => {
              selectedItem.visibility = res.visibility;
            });
          if (selectedItem.visibility == DealVisibility.NONE) {
            this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
            return;
          }
          this.windowService.openWindowDeprecated(
            DealDetailsComponent,
            selectedItem,
            this.windowConfigService.createConfig(LARGE, title),
          );
        } else {
          this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
        }
        break;
      }
      case 'COMPANY': {
        if (this.hasPermission('editCompany')) {
          this.windowService.openWindowDeprecated(
            CompanyDetailsComponent,
            selectedItem,
            this.windowConfigService.createConfig(COMPANY_DEAL_CONFIG, selectedItem.name),
          );
        } else {
          this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
        }
        break;
      }
      case 'FUND': {
        if (this.hasPermission('editFund')) {
          this.windowService.openWindowDeprecated(
            FundDetailsComponent,
            { fund: selectedItem, hasUpdateAccess: true },
            this.windowConfigService.createConfig(FUND_DETAILS_CONFIG, selectedItem.name),
          );
        } else {
          this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
        }
        break;
      }
      case 'CONTACT': {
        if (this.hasPermission('editContact')) {
          this.contactService.getContactById(selectedItem.id).subscribe((crm) => {
            this.windowService.openWindowDeprecated(
              ContactDetailsComponent,
              crm,
              this.windowConfigService.createConfig(LARGE, `${crm.firstName} ${crm.lastName}`),
            );
          });
        } else {
          this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
        }
        break;
      }
      case 'FUNDRAISING': {
        if (this.hasPermission('editFundRaising')) {
          await this.accessRightsService
            .canAccessFundRaising(selectedItem.id, 2)
            .toPromise()
            .then((hasAccess) => {
              if (hasAccess) {
                this.fundRaisingOpportunityService.getFundRaisingById(selectedItem.id).subscribe((fr) => {
                  fr.fundRaisingRelated = true;
                  fr.fundRelated = true;
                  fr.editMode = true;
                  let data = { ...fr, isReadOnlyAccessRights: fr.permissionLevel < 3 };
                  this.windowService.openWindowDeprecated(
                    FundRaisingOverviewComponent,
                    data,
                    this.windowConfigService.createConfig(FUND_RAISING_OPPORTUNITY_CONFIG, fr.fundName.name),
                  );
                });
              } else {
                this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_FUNDRAISING);
              }
            });
        } else {
          this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
        }
        break;
      }
      case 'FUNDCASHFLOW': {
        if (this.hasPermission('editFundCashflow')) {
          await this.accessRightsService
            .canAccessFundCashFlow(selectedItem.id, 2)
            .toPromise()
            .then((hasAccess) => {
              if (hasAccess) {
                this.cashflowsService.getFundCashflow(selectedItem.id).subscribe((res: Cashflow) => {
                  let cashflow: Cashflow = new Cashflow();
                  cashflow.convertTo(res);
                  let aux: Cashflow = Object.assign(new Cashflow(), cashflow);
                  let data: any = {
                    cashflow: aux,
                    duplicate: true,
                    dealRelated: this.data.dealRelated,
                    isValuation: false,
                    isReadOnlyAccessRights: res.permissionLevel < 3,
                  };
                  if (!isNil(cashflow.selectedLoanPortion)) {
                    data.portion = cashflow.selectedLoanPortion;
                    data.receivableRelated = true;
                  }
                  this.windowService
                    .openWindowDeprecated(
                      CashflowDialogComponent,
                      data,
                      this.windowConfigService.createConfig(CASHFLOWS_CONFIG, 'Edit Fund Cashflow'),
                    )
                    .then((editWindow) => {
                      editWindow.onDataChange.subscribe((res) => {
                        this.cashflowsService.saveCashflow(res).subscribe();
                      });
                    });
                });
              } else {
                this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_FUND_CASHFLOW);
              }
            });
        } else {
          this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_EDIT_FUND_CASHFLOW);
        }
        break;
      }
      case 'SPV': {
        this.windowService
          .openWindowDeprecated(
            SpvDetailsComponent,
            { id: selectedItem.id },
            this.windowConfigService.createConfig(SPV_DETAILS_CONFIG, `Edit ${selectedItem.name}`),
          )
          .then((addSpvWindow) => {
            addSpvWindow.onDataChange.subscribe();
          });
        break;
      }
      case 'LOAN': {
        await this.accessRightsService
          .canAccessLoan(selectedItem.id, 2)
          .toPromise()
          .then((hasAccess) => {
            if (hasAccess) {
              this.loansService.getLoanById(selectedItem.id).subscribe((loan) => {
                var data: any = {
                  isGlobal: true,
                  loan,
                  isReadOnlyAccessRights: loan.permissionLevel < 3,
                };
                this.windowService
                  .openWindowDeprecated(
                    LoansDialogComponent,
                    data,
                    this.windowConfigService.createConfig(LOANS_DIALOG_CONFIG, 'Edit Loan'),
                  )
                  .then((addWindow) => {
                    addWindow.onDataChange.subscribe();
                  });
              });
            } else {
              this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_LOAN);
            }
          });
        break;
      }
      case 'USER': {
        let windowConf = { ...EDIT_USER_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addUser;
        if (this.hasPermission('updateProfile')) {
          this.UsersServices.getUserById(selectedItem.id).subscribe((user) => {
            user.roles = [];
            let data: any;
            data = { user };
            this.windowService
              .openWindowDeprecated(
                UserAddEditComponent,
                data,
                this.windowConfigService.createConfig(windowConf, 'Edit User'),
              )
              .then((window) => {
                window.onDataChange.subscribe();
              });
          });
        } else {
          this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_EDIT_USER);
        }
        break;
      }
      case 'INVESTORPORTAL': {
        if (this.hasPermission('editInvestor')) {
          this.investorporatlmanagmentService.getInvestorUserById(selectedItem.id).subscribe((investor) => {
            let data: any = {};
            data.investor = investor;
            this.windowService
              .openWindowDeprecated(
                InvestorPrtalManagementAddEditComponent,
                data,
                this.windowConfigService.createConfig(ADD_INVESTOR_PORTAL, 'Edit Investor Portal Management'),
              )
              .then((window) => {
                window.onDataChange.subscribe();
              });
          });
        } else {
          this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_EDIT_INVESTORS);
        }
        break;
      }

      case 'COMPANYPORTAL': {
        if (this.hasPermission('addPortalCompany')) {
          this.companyportalmanagmentService.getCompanyUserById(selectedItem.id).subscribe((company) => {
            let data: any = {};
            data.company = company;
            this.windowService
              .openWindowDeprecated(
                CompanyPortalManagementAddEditComponent,
                data,
                this.windowConfigService.createConfig(ADD_INVESTOR_PORTAL, 'Edit Company Portal Management'),
              )
              .then((window) => {
                window.onDataChange.subscribe();
              });
          });
        } else {
          this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_EDIT_COMPANY);
        }
        break;
      }
      case 'TASK': {
        console.log('task delegation ', this.data);
        console.log(selectedItem);
        let entity = {
          id: selectedItem.id,
          name: selectedItem.name,
          type: selectedItem.description,
          user: { id: this.data.entityId },
        };
        let data = {
          id: selectedItem.id,
          type: selectedItem.type,
          user: { id: this.data.entityId },
          entities: [entity],
        };

        this.windowService
          .openWindowDeprecated(
            AddDelegationComponent,
            data,
            this.windowConfigService.createConfig(ACTIONS_CONFIG, 'Delegation'),
          )
          .then((delegationWindow) => {
            delegationWindow.onDataChange.subscribe((res) => {
              this.spliceConflictedEntity(categoryIdx, idx);
            });
          });
        break;
      }
      case 'BEHAVIORAL_CONFIG': {
        this.windowService.openWindowDeprecated(
          DeleteConfigurationComponent,
          null,
          this.windowConfigService.createConfig(LARGE, 'Behavioral Configuration'),
        );
        break;
      }
      case 'COMMITTEE': {
        if (selectedItem.id == null) {
          this.confirmationDialogService.displayAlertModal(
            'This committee no longer exists and can be safely ignored.',
          );
          break;
        }
        if (this.hasPermission('editCommittee')) {
          let data = { committeeId: selectedItem.id };
          this.windowService.openWindowDeprecated(
            OverviewComponent,
            data,
            this.windowConfigService.createConfig(LARGE, 'Profile'),
          );
        } else {
          this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
        }
        break;
      }
      case 'SHARING_RULE': {
        let sharingRuleDetails = await this.accessRightsService.getSharingRuleById(selectedItem.id).toPromise();
        let data = {
          sharingRule: sharingRuleDetails,
        };
        let windowConf = { ...MEDIUM };
        this.windowService
          .openWindow(
            AddSharingRuleComponent,
            data,
            this.windowConfigService.createConfig(windowConf, 'Edit Sharing Rule'),
          )
          .then((window) => {
            window.onDataChange.subscribe((user) => {
              this.messageService.add({
                key: 'notificationKey',
                severity: 'success',
                summary: 'Succesfully saved',
              });
            });
          });
        break;
      }
      case 'ALERT':
      case 'COMPLIANCE_ALERT': {
        let data = { id: selectedItem.id };
        this.windowService
          .openWindowDeprecated(
            AlertDelegationComponent,
            data,
            this.windowConfigService.createConfig(ACTIONS_CONFIG, 'Delegation'),
          )
          .then((delegationWindow) => {
            delegationWindow.onDataChange.subscribe((res) => {
              this.spliceConflictedEntity(categoryIdx, idx);
            });
          });
        break;
      }
      case 'INSTRUMENT': {
        const INSTRUMENT_UPDATE_CONFIG: WindowConfig = {
          width: 600,
          title: 'Update Instrument',
        };
        let data: any = {
          instrumentId: selectedItem.id,
          type: InstrumentTypeEnum.ACTION,
        };
        this.windowService
          .openWindow(
            InstrumentEditComponent,
            data,
            this.windowConfigService.createConfig(INSTRUMENT_UPDATE_CONFIG, 'Update Instrument'),
          )
          .then((addWindow) => {
            addWindow.onDataChange.subscribe(() => {
              addWindow.onDataChange.subscribe(() => {
                this.sendSuccessMessage('Successfully saved');
              });
            });
          });
        break;
      }
      case 'CUSTOM_WORKFLOW': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.editworkflowConfig;
        this.windowService.openWindowDeprecated(
          WorkflowConfigurationComponent,
          selectedItem.id,
          this.windowConfigService.createConfig(windowConf, `Workflow Configuration: ${selectedItem.name}`),
        );
        break;
      }
      case 'PROCESS': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addProcessBuilder;
        this.processService.getProcessDefinitionById(selectedItem.id).subscribe((res) => {
          if (!isNil(res)) {
            this.windowService.openWindowDeprecated(
              ProcessDefinitionDetailsComponent,
              { processDefinition: res },
              this.windowConfigService.createConfig(windowConf, `Edit ${selectedItem.name}`),
            );
          }
        });
        break;
      }
      case 'COMPANY_OWNER':
      case 'FUND_OWNER':
      case 'INVESTOR_OWNER':
      case 'INVESTOR_VEHICLE_OWNER':
      case 'CONTACT_OWNER':
      case 'DEAL_OWNER': {
        this.windowService
          .openWindowDeprecated(
            AddDelegationComponent,
            { entities: [selectedItem], type: selectedItem.type.replace('_OWNER', ''), ownerId: this.data.entityId },
            this.windowConfigService.createConfig(ACTIONS_CONFIG, `Delegation ${selectedItem.name}`),
          )
          .then((delegationWindow) => {
            delegationWindow.onDataChange.subscribe((res) => {
              this.spliceConflictedEntity(categoryIdx, idx);
              this.sendSuccessMessage('Ownership Delegated Successfully');
            });
          });
      }
      default: {
        break;
      }
    }
  }

  isOwnerDelegateAllActive(category: string): boolean {
    return this.ownershipCategories.includes(category);
  }

  onOwnerDelegateAll(conflictedEntity: any, categoryIdx: number) {
    if (conflictedEntity.relatedEntities.length > 0) {
      let relatedEntities = conflictedEntity.relatedEntities;
      let type = relatedEntities[0].type.replace('_OWNER', '');
      this.windowService
        .openWindowDeprecated(
          AddDelegationComponent,
          { entities: relatedEntities, type, ownerId: this.data.entityId },
          this.windowConfigService.createConfig(ACTIONS_CONFIG, `Delegation ${type}`),
        )
        .then((delegationWindow) => {
          delegationWindow.onDataChange.subscribe((res) => {
            this.conflictedEntities.splice(categoryIdx, 1);
            this.sendSuccessMessage('Ownership Delegated Successfully');
            this.closeWindowIfConflictComplete();
          });
        });
    }
  }

  spliceConflictedEntity(categoryIdx: number, idx: number) {
    this.conflictedEntities[categoryIdx].relatedEntities.splice(idx, 1);
    if (this.conflictedEntities[categoryIdx].relatedEntities.length == 0)
      this.conflictedEntities.splice(categoryIdx, 1);
    this.closeWindowIfConflictComplete();
  }

  closeWindowIfConflictComplete() {
    if (this.conflictedEntities.length == 0) this.closeEvent.emit();
  }

  sendSuccessMessage(msg: string): void {
    this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Success, msg, 'Success');
  }
}
