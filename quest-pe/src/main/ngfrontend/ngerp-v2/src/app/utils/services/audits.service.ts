import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { noop, Observable } from 'rxjs';
import { EntityAuditEnum, PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { ResultWrapper } from '../models/result-wrapper.model';
import { BaseHttpService } from './base-http.service';
import { AddActivityComponent } from '../../crm-activity/components/add-activity/add-activity.component';
import { ADD_ACTIVITY_CONFIG } from '../../crm-activity/crm-activity.config';
import { WindowConfigService, INTRO_CONFIG_CONTACT } from 'window-lib';
import { InvestorDetailsComponent } from 'src/app/investors/components/investor-details/investor-details.component';
import { BANK_ACCOUNT_CONFIG } from 'src/app/investors/investors.config';
import { AddBankAccountComponent } from 'src/app/investors/components/investor-details/funds/add-bank-account/add-bank-account.component';
import { ContactDialogComponent } from 'src/app/contacts/components/contact-dialog/contact-dialog.component';
import { CONTACTS_CONFIG } from 'src/app/contacts/contacts-config';
import { INVESTOR_DETAILS_CONFIG, VEHICLE_CONFIG } from '../../investors/investors.config';
import { FundRaisingOverviewComponent } from '../../fund-raising-opportunity/components/fund-raising-overview/fund-raising-overview.component';
import { AddRelationComponent } from '../../investors/components/add-relation/add-relation.component';
import { REVISIONS_LIST_CONFIG } from '../config/audits.config';
import { FUND_RAISING_OPPORTUNITY_CONFIG } from '../../fund-raising-opportunity/fund-raising-opportunity.config';
import { ProfileKycComponent } from '../../investors/components/investor-details/profile/kyc/kyc.component';
import { EVENTS_DIALOG_CONFIG } from '../../events/events-config';
import { EventsDialogComponent } from '../../events/components/events-dialog/events-dialog.component';
import { DealDetailsComponent } from '../../pipeline/components/deal-details/deal-details.component';
import { ADD_DOCUMENT_CONFIG, AddDocumentComponent, LARGE, MEDIUM, SMALL } from 'utils-lib';
import { AddCoInvestorComponent } from '../../co-investors/components/add-co-investor/add-co-investor.component';
import { CO_INVESTOR_CONFIG } from '../../co-investors/co-investor-config';
import { GovernanceMeetingsDialogComponent } from 'src/app/pipeline/components/deal-details/profile/activities-meetings/governance-meetings/governance-meetings-dialog/governance-meetings-dialog.component';
import { COMPANY_DEAL_CONFIG, GOVERNANCE_MEETINGS_CONFIG } from 'src/app/pipeline/pipeline.config';
import { ActionsStepsDialogComponent } from 'src/app/actions-steps/components/actions-steps-dialog/actions-steps-dialog.component';
import { ACTIONS_CONFIG } from 'src/app/actions-steps/actions-config';
import { AddFundShareholderComponent } from 'src/app/fund-shareholder/components/add-fund-shareholder/add-fund-shareholder.component';
import { AddCapitalCallsDistComponent } from 'src/app/capital-calls-distributions/components/add-capital-calls-dist/add-capital-calls-dist.component';
import { ValuationDialogComponent } from 'src/app/valuation/components/valuation-dialog/valuation-dialog.component';
import { VALUATION_CONFIG } from 'src/app/valuation/valuation-config';

import { AddFeesComponent } from '../../fees/components/add-fees/add-fees.component';
import { ADD_FEES_CONFIG, ADD_FEES_HISTORY_CONFIG } from '../../fees/fees-config';
import { CASHFLOWS_CONFIG } from 'src/app/investment-cashflows/cashflow-config';
import CashflowDialogComponent from '../../investment-cashflows/components/cashflow-dialog/cashflow-dialog.component';
import { AddAlertComponent } from '../../alerts/components/add-alert/add-alert.component';
import { ADD_FUND_MEETING_CONFIG } from 'src/app/fund-meeting/fund-Meeting.config';
import { AddFundMeetingComponent } from 'src/app/fund-meeting/components/add-fund-meeting/add-fund-meeting.component';
import { NoticesDialogComponent } from 'src/app/notices/components/notices-dialog/notices-dialog.component';
import { AddReceivableComponent } from 'src/app/receivables/components/add-receivable/add-receivable.component';
import { AddActionPlanComponent } from '../../esg/components/esg/add-action-plan/add-action-plan.component';
import { EnhancementsOptionsComponent } from '../../esg/components/esg/enhancements-options/enhancements-options.component';
import {
  ESG_STATS_CONFIG,
  SHAREHOLDER_CONFIG,
  STATUS_CONFIG,
  VISIT_HISTORY_STATS_CONFIG,
} from '../../shareholding/shareholder.config';
import { VisitHistoryOptionsComponent } from '../../esg/components/esg/visit-history-options/visit-history-options.component';
import { CertificationsOptionsComponent } from '../../esg/components/esg/certifications-options/certifications-options.component';
import { RiskRatingsOptionsComponent } from '../../esg/components/esg/risk-ratings-options/risk-ratings-options.component';
import { IncidentsOptionsComponent } from '../../esg/components/esg/incidents-options/incidents-options.component';

import { OPERATION_DETAILS_CONFIG } from '../../role-access-management/role-access-management.config';
import { FundDetailsComponent } from 'src/app/fund/components/fund-details/fund-details.component';
import { OperationByRoleComponent } from '../../role-access-management/components/operation-by-role/operation-by-role.component';
import { ExitOutlookComponent } from '../../exit/components/exit-outlook/exit-outlook.component';
import { FinancialPostionStatementComponent } from 'src/app/fund/components/financial-postion-statement/financial-postion-statement.component';
import { ComprehensiveIncomeStatementComponent } from 'src/app/fund/components/comprehensive-income-statement/comprehensive-income-statement.component';
import { ChangesInNetAssetsStatementComponent } from 'src/app/fund/components/changes-in-net-assets-statement/changes-in-net-assets-statement.component';
import { CashflowsStatementComponent } from 'src/app/fund/components/cashflows-statement/cashflows-statement.component';
import { TeamComponent } from '../../team/components/team/team.component';
import { LoansDialogComponent } from '../../loans/components/loans-dialog/loans-dialog.component';
import { LOANS_CONFIG, LOANS_DIALOG_CONFIG } from '../../loans/loans-config';
import { FUND_DETAILS_CONFIG } from 'src/app/fund/fund.config';
import { AddMetricTemplateInstanceComponent } from '../../deliverables/components/add-metric-template-instance/add-metric-template-instance.component';
import { LaunchedProcessComponent } from '../../pipeline/components/deal-details/deal-process/launched-process/lanched-process/launched-process.component';
import { SpvDetailsComponent } from 'src/app/portfolio/components/spv/spv-details/spv-details.component';
import { AddShareholderComponent } from 'src/app/shareholding/components/add-shareholder/add-shareholder.component';
import { AddShareholdingStatsComponent } from 'src/app/shareholding/components/add-shareholding-stats/add-shareholding-stats.component';
import { NewShareholdersComponent } from '../../shareholding/components/new-shareholders/new-shareholders.component';
import { CompanyDetailsComponent } from '../../company/components/company-details/company-details/company-details.component';
import { AddGovernanceComponent } from '../../shareholders-and-governance/components/add-governance/add-governance.component';
import { AFFILIATE_CONFIG } from '../../shareholders-and-governance/shareholders-and-governance-config';
import { AddAffiliateComponent } from '../../shareholders-and-governance/components/add-affiliate/add-affiliate.component';
import { EsgWindowComponent } from '../../esg/components/esg/esg-window/esg-window.component';
import { DEAL_DETAILS_CONFIG } from '../../portfolio-company/portfolio-company.config';
import { RoleAddEditComponent } from '../../user-management/components/role-add-edit/role-add-edit.component';
import {
  ADD_INVESTOR_PORTAL,
  ADD_OTHER_TEAM,
  EDIT_USER_CONFIG,
  ROLE_CONFIG,
} from '../../user-management/user-management.config';
import { UserAddEditComponent } from '../../user-management/components/user-add-edit/user-add-edit.component';
import { InvestorPrtalManagementAddEditComponent } from '../../user-management/components/investor-prtal-management-add-edit/investor-prtal-management-add-edit.component';
import { CompanyPortalManagementAddEditComponent } from '../../user-management/components/company-portal-management-add-edit/company-portal-management-add-edit.component';
import { AddCompanyProfileComponent } from '../../profile/components/add-company-profile/add-company-profile.component';
import { ADD_MEDIUM, ADD_USER_PROFILE_CONFIG } from '../../profile/profile.config';
import { AddUserProfileComponent } from '../../profile/components/add-user-profile/add-user-profile.component';
import { AddTeamGroupComponent } from '../../workflow/components/teams/add-team-group/add-team-group.component';
import { AddOtherTeamComponent } from '../../user-management/components/add-other-team/add-other-team.component';
import { AlterTeamMemberComponent } from '../../workflow/components/teams/team-member-accordion/alter-team-member/alter-team-member.component';
import { ProcessDefinitionDetailsComponent } from '../../process-builder/components/process-definition-details/process-definition-details.component';
import { ProcessStepDetailsComponent } from '../../process-builder/components/process-step-details/process-step-details.component';
import { CompanyStatusComponent } from '../../workflow/components/company-status/company-status.component';
import { TransitionsComponent } from '../../workflow/components/transitions/transitions.component';
import { BuilderComponent } from '../../custom-checklist-builder/components/builder/builder.component';
import { ValidatorsComponent } from '../../workflow/components/validators/validators.component';
import { MondatoryFieldsComponent } from '../../workflow/components/mondatory-fields/mondatory-fields.component';
import { ProcessComponent } from '../../workflow/components/process/process.component';
import { AddEditStatusComponent } from '../../status/components/add-edit-status/add-edit-status.component';
import { DeleteConfigurationComponent } from '../../parameters/components/delete-configuration/delete-configuration.component';
import { AddCustomWorkflowComponent } from '../../workflow/components/custom-workflow-list/add-custom-workflow/add-custom-workflow.component';
import { UserRoleComponent } from '../../user-management/components/user-role/user-role.component';
import { ParametersConfigurationComponent } from '../../parameters/components/component-configuration-tabs/parameters-configuration/parameters-configuration.component';
import { PresenceFormAddComponent } from 'src/app/committee-meeting/components/profile/presence-form-add/presence-form-add.component';
import { SignatureAddComponent } from 'src/app/committee-meeting/components/profile/signature-add/signature-add.component';
import { AddFollowUpComponent as CommitteeAddFollowUpComponent } from 'src/app/committee-meeting/components/profile/add-follow-up/add-follow-up.component';
import { AddFollowUpComponent } from 'src/app/follow-up/components/add-follow-up/add-follow-up.component';
import { OverviewComponent } from 'src/app/committee-meeting/components/profile/overview/overview.component';
import {
  COMMITTEE_PROFILE_CONFIG,
  FOLLOWUP_CONFIG,
  PRESENCE_FORM_CONFIG,
  SIGNATURE_CONFIG,
} from 'src/app/committee-meeting/committee-meeting.config';
import { AddActionFollowupComponent } from 'src/app/committee-meeting/components/profile/add-action-followup/add-action-followup.component';
import { CommitteeMembershipComponent } from 'src/app/committee-meeting/components/committee-membership/committee-membership.component';
import { AddMetricComponent } from 'src/app/deliverables/components/catalog/add-metric/add-metric.component';
import { ADD_METRIC_CONFIG } from 'src/app/deliverables/config/catalog-config';
import { LoansConfigurationComponent } from 'src/app/loans/components/loans-configuration/loans-configuration.component';
import { GovernanceCommitteeComponent } from 'src/app/shareholders-and-governance/components/governance-committee/governance-committee.component';
import { EditNodeComponent } from '../../parameters/components/edit-node/edit-node.component';
import { ADD_PARAMETER_CONFIG } from '../../parameters/parameter-config';
import { ADD_ALERT_CONFIG } from '../../alerts/alerts-config';
import { ExitTermsComponent } from '../../exit/components/exit-terms/exit-terms.component';
import { ADD_ACTION_PLAN_DIALOG_CONFIG } from '../../esg/components/esg/esg-config';
import { ClassicImpactComponent } from '../../esg/components/esg/impact-data/classic-impact/classic-impact.component';
import { DETAIL_IMPACT_DATA_CONFIG } from '../../esg/esg.config';
import { EditFinancialComponent } from '../../portfolio/components/spv/spv-details/financials/edit-financial/edit-financial.component';
import { AddFeesHistoryComponent } from '../../fees/components/add-fees-history/add-fees-history.component';
import { ADD_RECEIVABLE_CONFIG } from '../../receivables/receivable-config';
import { ContactDetailsComponent } from '../../crm-contact/components/contact-details/contact-details.component';
import { KycDetailsComponent } from '../../crm-contact/components/kyc-details/kyc-details.component';
import { AddOtherDetailsComponent } from '../../crm-contact/components/add-other-details/add-other-details.component';
import { DealStakeholderComponent } from '../../pipeline/components/deal-details/profile/stakeholder/deal-stakeholder/deal-stakeholder.component';
import { TransitionsTabsComponent } from '../../workflow/components/workflow-configuration/transitions-tabs/transitions-tabs.component';
import { TeamsComponent } from '../../workflow/components/teams/teams.component';
import { AddBidirectionalRelationsComponent } from '../../bidirectional-relations/components/add-bidirectional-relations/add-bidirectional-relations.component';
import { DynamicLinkDescriptionComponent } from '../../bidirectional-relations/components/dynamic-link-description/dynamic-link-description.component';
import { AddSharingRuleComponent } from 'src/app/access-rights/components/add-sharing-rule/add-sharing-rule.component';
import { DefaultAccessRightsComponent } from 'src/app/access-rights/components/default-access-rights/default-access-rights.component';
import { InstrumentEditComponent } from 'src/app/instruments/components/instrument-edit/instrument-edit.component';
import { PasswordPolicyComponent } from '../../parameters/components/password-policy/password-policy.component';

@Injectable({
  providedIn: 'root',
})
export class AuditsService extends BaseHttpService {
  private entityName: string;
  private entityId: number;
  public entity: any;
  private readonly: boolean;
  componentByEntityMap: Map<string, any> = new Map();

  constructor(private http: HttpClient, private windowConfigService: WindowConfigService) {
    super('');
    this.loadEntityAudit();
  }

  public setEntityName(entityName: string): void {
    this.entityName = entityName;
  }

  public setEntityId(entityId: number): void {
    this.entityId = entityId;
  }

  getEntity(): any {
    return this.entity;
  }

  setEntity(value: any) {
    this.entity = value;
  }

  getReadonly(): boolean {
    return this.readonly;
  }

  setReadonly(value: boolean) {
    this.readonly = value;
  }

  loadEntityAudit = function () {
    this.componentByEntityMap.set(EntityAuditEnum.ACTIVITY, {
      field: 'activity',
      component: AddActivityComponent,
      config: this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, 'Activity Audit'),
      calledFnNames: [{ name: 'setExternalParticipant', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.INVESTOR, {
      field: 'investor',
      component: InvestorDetailsComponent,
      config: this.windowConfigService.createConfig(INVESTOR_DETAILS_CONFIG, 'Investor Audit'),
      calledFnNames: [{ name: 'aumConversion', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.VEHICLE, {
      field: 'vehicle',
      component: InvestorDetailsComponent,
      config: this.windowConfigService.createConfig(VEHICLE_CONFIG, 'Vehicle Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.CONTACT, {
      field: 'contact',
      component: ContactDetailsComponent,
      config: this.windowConfigService.createConfig(null, 'Contact Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.CONTACT_RELATION, {
      field: 'relation',
      component: AddRelationComponent,
      config: this.windowConfigService.createConfig(SMALL, 'Relation Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.BANKACCOUNT, {
      field: 'account',
      component: AddBankAccountComponent,
      config: this.windowConfigService.createConfig(BANK_ACCOUNT_CONFIG, 'Bank Account  Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.FUNDCONTACT, {
      field: 'contact',
      component: ContactDialogComponent,
      config: this.windowConfigService.createConfig(CONTACTS_CONFIG, 'Fund Contacts  Audit'),
      converter: (param) => {
        param.fundRaising.forEach((part) => (part.displayName = `${part.firstName} ${part.lastName}`));
        param.acMember.forEach((part) => (part.displayName = `${part.firstName} ${part.lastName}`));
        param.proxyAcMember.forEach((part) => (part.displayName = `${part.firstName} ${part.lastName}`));
        param.signatory.forEach((part) => (part.displayName = `${part.firstName} ${part.lastName}`));
        param.monitoring.forEach((part) => (part.displayName = `${part.firstName} ${part.lastName}`));
        param.administration.forEach((part) => (part.displayName = `${part.firstName} ${part.lastName}`));
        param.capitalCalls.forEach((part) => (part.displayName = `${part.firstName} ${part.lastName}`));
        param.legal.forEach((part) => (part.displayName = `${part.firstName} ${part.lastName}`));
      },
      calledFnNames: [{ name: 'setInvestorRelated', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.FUNDRAISING, {
      field: 'fundRaising',
      component: FundRaisingOverviewComponent,
      config: this.windowConfigService.createConfig(FUND_RAISING_OPPORTUNITY_CONFIG, 'FundRaising Audit'),
      calledFnNames: [
        { name: 'setRelatedto', parameters: null },
        { name: 'insertFRProfileComponent', parameters: null },
        { name: 'insertActionStepsComponent', parameters: null },
        { name: 'insertActivitiesComponent', parameters: null },
        { name: 'initializeLeadContactDisplayField', parameters: null },
      ],
    });
    this.componentByEntityMap.set(EntityAuditEnum.RELATION, {
      field: 'relation',
      component: AddRelationComponent,
      config: this.windowConfigService.createConfig(null, 'Relation Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.KYC, {
      field: 'kyc',
      component: ProfileKycComponent,
      config: this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, 'KYCInvestor Audit'),
      calledFnNames: [{ name: 'setBeneficialOwners', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.EVENT, {
      field: 'fundRaisingEvent',
      component: EventsDialogComponent,
      config: this.windowConfigService.createConfig(EVENTS_DIALOG_CONFIG, 'Event Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.DEAL, {
      field: 'dealOverview',
      component: DealDetailsComponent,
      config: this.windowConfigService.createConfig(DEAL_DETAILS_CONFIG, 'Deal Pipeline Audit'),
      calledFnNames: [
        { name: 'getWorkflowDetails', parameters: null },
        { name: 'SetDealDetails', parameters: null },
      ],
    });
    this.componentByEntityMap.set(EntityAuditEnum.FUND, {
      field: 'fund',
      component: FundDetailsComponent,
      config: this.windowConfigService.createConfig(FUND_DETAILS_CONFIG, 'Fund Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.MEETING, {
      field: 'meeting',
      component: GovernanceMeetingsDialogComponent,
      config: this.windowConfigService.createConfig(GOVERNANCE_MEETINGS_CONFIG, 'Meeting Audit'),
      calledFnNames: [{ name: 'pushdocument', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.DOCUMENT, {
      field: 'document',
      component: AddDocumentComponent,
      config: this.windowConfigService.createConfig(ADD_DOCUMENT_CONFIG, 'Document Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.COINVESTOR, {
      field: 'coInvestor',
      component: AddCoInvestorComponent,
      config: this.windowConfigService.createConfig(CO_INVESTOR_CONFIG, 'CoInvestor Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.ACTION, {
      field: 'action',
      component: ActionsStepsDialogComponent,
      config: this.windowConfigService.createConfig(ACTIONS_CONFIG, 'Action Audit'),
      calledFnNames: ['getActionParameters'],
      converter: (param) => {
        param.owners.forEach((part) => (part.name = `${part.firstName} ${part.lastName}`));
      },
    });
    this.componentByEntityMap.set(EntityAuditEnum.FEES, {
      field: 'fees',
      component: AddFeesComponent,
      config: this.windowConfigService.createConfig(ADD_FEES_CONFIG, 'Fees Audit'),
    });

    this.componentByEntityMap.set(EntityAuditEnum.FUNDSHAREHOLDING, {
      field: 'shareholding',
      component: AddFundShareholderComponent,
      config: this.windowConfigService.createConfig(CO_INVESTOR_CONFIG, 'Fund Shareholding Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.CAPITALCALLANDDIST, {
      field: 'capitalCall',
      component: AddCapitalCallsDistComponent,
      config: this.windowConfigService.createConfig(CO_INVESTOR_CONFIG, 'Fund Shareholding Audit'),
      converter: (param) => {
        param.investor['name'] = `${param.investor.shortName}`;
      },
    });
    this.componentByEntityMap.set(EntityAuditEnum.FUNDVALUATION, {
      field: 'valuation',
      component: ValuationDialogComponent,
      config: this.windowConfigService.createConfig(VALUATION_CONFIG, 'Valuation Audit'),
      calledFnNames: [{ name: 'setAuditValuation', parameters: null }],
    });

    this.componentByEntityMap.set(EntityAuditEnum.CASHFLOW, {
      field: 'cashflow',
      component: CashflowDialogComponent,
      config: this.windowConfigService.createConfig(CASHFLOWS_CONFIG, 'Fund Shareholding Audit'),
    });

    this.componentByEntityMap.set(EntityAuditEnum.DEALVALUATION, {
      field: 'cashflow',
      component: CashflowDialogComponent,
      config: this.windowConfigService.createConfig(CASHFLOWS_CONFIG, 'Valuation Audit'),
    });

    this.componentByEntityMap.set(EntityAuditEnum.FUNDMEETING, {
      field: 'fundMeeting',
      component: AddFundMeetingComponent,
      config: this.windowConfigService.createConfig(ADD_FUND_MEETING_CONFIG, 'Fund Shareholding Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.ALERT, {
      field: 'alert',
      component: AddAlertComponent,
      config: this.windowConfigService.createConfig(ADD_ALERT_CONFIG, 'Alert Audit'),
    });

    this.componentByEntityMap.set(EntityAuditEnum.NOTICE, {
      field: 'notice',
      component: NoticesDialogComponent,
      config: this.windowConfigService.createConfig(ADD_FUND_MEETING_CONFIG, 'Fund Shareholding Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.RECEIVABLE, {
      field: 'receivable',
      component: AddReceivableComponent,
      config: this.windowConfigService.createConfig(ADD_RECEIVABLE_CONFIG, 'Receivable Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.ACTIONPLAN, {
      field: 'actionPlanEdit',
      component: AddActionPlanComponent,
      config: this.windowConfigService.createConfig(ADD_ACTION_PLAN_DIALOG_CONFIG, 'Action Plan Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.ENHANCEMENT, {
      field: 'enhance',
      component: EnhancementsOptionsComponent,
      config: this.windowConfigService.createConfig(ESG_STATS_CONFIG, 'Enhancement Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.ACCESSRIGHTS, {
      field: 'dynamicConfiguration',
      component: OperationByRoleComponent,
      config: this.windowConfigService.createConfig(OPERATION_DETAILS_CONFIG, 'ACCESS RIGHTS AUDIT'),
      calledFnNames: [{ name: 'getRolesDetails', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.DOCUMENTACCESS, {
      field: 'fundDocumentAccessConfig',
      component: OperationByRoleComponent,
      config: this.windowConfigService.createConfig(OPERATION_DETAILS_CONFIG, 'DEAL DOCUMENT ACCESS RIGHTS AUDIT'),
      calledFnNames: [{ name: 'getRolesDetails', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.EXITOUTLOOK, {
      field: 'exitOutlook',
      component: ExitOutlookComponent,
      config: this.windowConfigService.createConfig(MEDIUM, 'Exit Outlook AUDIT'),
      calledFnNames: [{ name: 'setExitOutlookDetails', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.DYNAMICDEALTEAM, {
      field: 'teamDefinition',
      component: TeamComponent,
      config: this.windowConfigService.createConfig(null, 'Team Audit '),
      calledFnNames: [{ name: 'initTeamMemberToAiUser', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.LOAN, {
      field: 'loan',
      component: LoansDialogComponent,
      config: this.windowConfigService.createConfig(LOANS_DIALOG_CONFIG, 'Loan Audit '),
    });
    this.componentByEntityMap.set(EntityAuditEnum.FINANCIAL_POSITION_STATMENT, {
      field: 'statement',
      component: FinancialPostionStatementComponent,
      config: this.windowConfigService.createConfig(VALUATION_CONFIG, 'Statement of Financial Position  Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMPREHENSIVE_INCOME_STATMENT, {
      field: 'statement',
      component: ComprehensiveIncomeStatementComponent,
      config: this.windowConfigService.createConfig(VALUATION_CONFIG, 'Statement of Comprehensive Income Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.CHANGES_IN_NET_ASSETS_STATMENT, {
      field: 'statement',
      component: ChangesInNetAssetsStatementComponent,
      config: this.windowConfigService.createConfig(
        VALUATION_CONFIG,
        'Statement of Changes in Net Assets Attributable to the Partners Audit',
      ),
    });
    this.componentByEntityMap.set(EntityAuditEnum.CASHFLOWS_STATMENT, {
      field: 'statement',
      component: CashflowsStatementComponent,
      config: this.windowConfigService.createConfig(VALUATION_CONFIG, 'Statement of Cashflows Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.VISITHISTORY, {
      field: 'visitHistory',
      component: VisitHistoryOptionsComponent,
      config: this.windowConfigService.createConfig(VALUATION_CONFIG, 'VISIT HISTORY Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.CERTIFICATION, {
      field: 'certification',
      component: CertificationsOptionsComponent,
      config: this.windowConfigService.createConfig(ESG_STATS_CONFIG, 'Certifications Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.RISKRATING, {
      field: 'riskRating',
      component: RiskRatingsOptionsComponent,
      config: this.windowConfigService.createConfig(VALUATION_CONFIG, 'Risk Rating Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.INCIDENT, {
      field: 'incident',
      component: IncidentsOptionsComponent,
      config: this.windowConfigService.createConfig(VISIT_HISTORY_STATS_CONFIG, 'Incident Rating Audit'),
      calledFnNames: [{ name: 'setTime', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.DYNAMIC_FUND_TEAM, {
      field: 'teamDefinition',
      component: TeamComponent,
      config: this.windowConfigService.createConfig(null, 'Team Audit '),
      calledFnNames: [{ name: 'initTeamMemberToAiUser', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.METRIC, {
      field: 'metric',
      component: AddMetricTemplateInstanceComponent,
      config: this.windowConfigService.createConfig(MEDIUM, 'Metric Audit'),
      calledFnNames: [{ name: 'changeMetricInstance', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.PROCESS, {
      field: 'processInstance',
      component: LaunchedProcessComponent,
      config: this.windowConfigService.createConfig(null, 'Process Instance Details Audit'),
      calledFnNames: [{ name: 'setItems', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.SPV, {
      field: 'spv',
      component: SpvDetailsComponent,
      config: this.windowConfigService.createConfig(null, 'SPV Audit'),
      //calledFnNames: [{name: "setItemDetails", parameters: null}]
    });
    this.componentByEntityMap.set(EntityAuditEnum.FINANCIAL_SPV, {
      field: 'financial',
      component: EditFinancialComponent,
      config: this.windowConfigService.createConfig(MEDIUM, 'Financial SPV Audit'),
      // calledFnNames: [{name: "ge", parameters: null}]
    });
    this.componentByEntityMap.set(EntityAuditEnum.SHAREHOLDER_SPV, {
      field: 'shareholder',
      component: AddShareholderComponent,
      config: this.windowConfigService.createConfig(SHAREHOLDER_CONFIG, 'Financial SPV Audit'),
      //calledFnNames: [{name: "setDialogPopupVisible", parameters: null}]
    });
    this.componentByEntityMap.set(EntityAuditEnum.SHAREHOLDER_STATS_SPV, {
      field: 'shareholdingStats',
      component: AddShareholdingStatsComponent,
      config: this.windowConfigService.createConfig(SHAREHOLDER_CONFIG, 'Financial SPV Audit'),
      //calledFnNames: [{name: "setDialogPopupVisible", parameters: null}]
    });
    this.componentByEntityMap.set(EntityAuditEnum.CAPTABLE, {
      field: 'capTable',
      component: NewShareholdersComponent,
      config: this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, 'CapTable Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMPANY, {
      field: 'company',
      component: CompanyDetailsComponent,
      config: this.windowConfigService.createConfig(COMPANY_DEAL_CONFIG, 'Company Audit'),
      calledFnNames: [{ name: 'setCompanyDetails', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMMITTEEMEMBER, {
      field: 'governance',
      component: AddGovernanceComponent,
      config: this.windowConfigService.createConfig(AFFILIATE_CONFIG, 'Committee Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.AFFILIATE, {
      field: 'affiliate',
      component: AddAffiliateComponent,
      config: this.windowConfigService.createConfig(AFFILIATE_CONFIG, 'Affiliate Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.FICHEESG, {
      field: 'ficheESG',
      component: EsgWindowComponent,
      config: this.windowConfigService.createConfig(null, 'FicheESG Audit'),
      calledFnNames: [{ name: 'setFicheESGDetails', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.QUESTDOCUMENT, {
      field: 'document',
      component: AddDocumentComponent,
      config: this.windowConfigService.createConfig(ADD_DOCUMENT_CONFIG, 'Document Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.PORTFOLIO, {
      field: 'dealOverview',
      component: DealDetailsComponent,
      config: this.windowConfigService.createConfig(DEAL_DETAILS_CONFIG, 'Portfolio Deal Audit'),
      calledFnNames: [
        { name: 'getWorkflowDetails', parameters: null },
        { name: 'SetDealDetails', parameters: null },
      ],
    });
    this.componentByEntityMap.set(EntityAuditEnum.ROLES, {
      field: 'role',
      component: RoleAddEditComponent,
      config: this.windowConfigService.createConfig(ROLE_CONFIG, 'Audit Role'),
      calledFnNames: [{ name: 'setRoleOperations', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.User, {
      field: 'user',
      component: UserAddEditComponent,
      config: this.windowConfigService.createConfig(EDIT_USER_CONFIG, 'Audit User'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.INVESTOR_PORTAL_USER, {
      field: 'investor',
      component: InvestorPrtalManagementAddEditComponent,
      config: this.windowConfigService.createConfig(ADD_INVESTOR_PORTAL, 'Audit Investor Portal'),
      calledFnNames: [{ name: 'setInvestorPortalUserName', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMPANY_PORTAL_USER, {
      field: 'company',
      component: CompanyPortalManagementAddEditComponent,
      config: this.windowConfigService.createConfig(ADD_INVESTOR_PORTAL, 'Audit Company Portal'),
      calledFnNames: [{ name: 'setCompanyPortalUsername', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMPANY_PROFILE, {
      field: 'company',
      component: AddCompanyProfileComponent,
      config: this.windowConfigService.createConfig(ADD_MEDIUM, 'Audit Company Profile'),
      calledFnNames: [{ name: 'getCompanyInput', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.USER_PROFILE, {
      field: 'user',
      component: AddUserProfileComponent,
      config: this.windowConfigService.createConfig(ADD_USER_PROFILE_CONFIG, 'Audit User Profile'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.TEAM_GROUP, {
      field: 'newTeam',
      component: AddTeamGroupComponent,
      config: this.windowConfigService.createConfig(SMALL, 'Audit Fund Team'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.TEAM_MEMBER, {
      field: 'memberForm',
      component: AlterTeamMemberComponent,
      config: this.windowConfigService.createConfig(SMALL, 'Audit Team Member'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.OTHER_TEAM, {
      field: 'team',
      component: AddOtherTeamComponent,
      config: this.windowConfigService.createConfig(ADD_OTHER_TEAM, 'Audit Other Team'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.PROCESS_DEFINITION, {
      field: 'processDefinition',
      component: ProcessDefinitionDetailsComponent,
      config: this.windowConfigService.createConfig(LARGE, 'Audit Process'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.PROCESS_STEP_DEFINITION, {
      field: 'step',
      component: ProcessStepDetailsComponent,
      config: this.windowConfigService.createConfig(MEDIUM, 'Audit Process Step'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.CUSTOM_WORKFLOW, {
      field: 'newWorkflowForm',
      component: AddCustomWorkflowComponent,
      config: this.windowConfigService.createConfig(SMALL, 'Audit Workflow Definition'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMPANY_STATUS_DEFINITION, {
      field: 'companyStatusDefinition',
      component: CompanyStatusComponent,
      config: this.windowConfigService.createConfig(LARGE, 'Audit Company Status'),
      calledFnNames: [{ name: 'setStatusDetails', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.DEAL_STATUS, {
      field: 'status',
      component: AddEditStatusComponent,
      config: this.windowConfigService.createConfig(STATUS_CONFIG, 'Audit Status'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.TRANSITION_SNAPSHOT, {
      field: 'transitionSnapshot',
      component: TransitionsComponent,
      config: this.windowConfigService.createConfig(LARGE, 'Audit Transitions'),
      calledFnNames: [{ name: 'setTransitionDetails', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.VALIDATOR, {
      field: 'validators',
      component: ValidatorsComponent,
      config: this.windowConfigService.createConfig(LARGE, 'Audit Validators'),
      calledFnNames: [{ name: 'setValidatorDetails', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.MANDATORY_FIELD, {
      field: 'mandatoryFields',
      component: MondatoryFieldsComponent,
      config: this.windowConfigService.createConfig(LARGE, 'Audit Mandatory Fields'),
      calledFnNames: [{ name: 'setMandatoryFieldsAudit', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.PLANNED_PROCESS, {
      field: 'plannedProcess',
      component: ProcessComponent,
      config: this.windowConfigService.createConfig(LARGE, 'Audit Planned Process'),
      calledFnNames: [{ name: 'setProcessAudit', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.CHECKLIST, {
      field: 'checklistInstance',
      component: BuilderComponent,
      config: this.windowConfigService.createConfig(LARGE, 'Audit Checklist'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.USER_ROLE, {
      field: 'user',
      component: UserRoleComponent,
      config: this.windowConfigService.createConfig(LARGE, 'Audit User Role'),
      calledFnNames: [{ name: 'setUserAudit', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.ENTITY_CONFIGURATION, {
      field: 'config',
      component: DeleteConfigurationComponent,
      config: this.windowConfigService.createConfig(LARGE, 'Audit Behavioral Configuration'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.OVERVIEW_FIELDS, {
      field: 'overview',
      component: ParametersConfigurationComponent,
      config: this.windowConfigService.createConfig(LARGE, 'Audit Overview field'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.CASHFLOW_FIELD, {
      field: 'cashflow',
      component: ParametersConfigurationComponent,
      config: this.windowConfigService.createConfig(LARGE, 'Audit Cashflow field'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMMITTEE_OVERVIEW, {
      field: 'committee',
      component: OverviewComponent,
      config: this.windowConfigService.createConfig(COMMITTEE_PROFILE_CONFIG, 'Committee Audit'),
      //calledFnNames: [{name: "setDialogPopupVisible", parameters: null}]
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMMITTEE_FOLLOW_UP, {
      field: 'followUp',
      component: CommitteeAddFollowUpComponent,
      config: this.windowConfigService.createConfig(FOLLOWUP_CONFIG, 'Committee FollowUp Audit'),
      //calledFnNames: [{name: "setDialogPopupVisible", parameters: null}]
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMMITTEE_SIGNATURE, {
      field: 'signature',
      component: SignatureAddComponent,
      config: this.windowConfigService.createConfig(SIGNATURE_CONFIG, 'Committee Signature Audit'),
      calledFnNames: [{ name: 'setAttributs', parameters: null }],
      converter: (param) => {
        param.permanentMember['username'] = `${param.permanentMember.firstName} ${param.permanentMember.lastName}`;
      },
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMMITTEE_PRESENCE_FORM, {
      field: 'presForm',
      component: PresenceFormAddComponent,
      config: this.windowConfigService.createConfig(PRESENCE_FORM_CONFIG, 'Committee presence form Audit'),
      converter: (param) => {
        param.nonPermanentMember['username'] = `${param.nonPermanentMember.fullName}`;
      },
    });
    this.componentByEntityMap.set(EntityAuditEnum.FOLLOWUP_DECISION, {
      field: 'actionFollowUp',
      component: AddActionFollowupComponent,
      config: this.windowConfigService.createConfig(PRESENCE_FORM_CONFIG, 'Committee Decision Audit'),
      //calledFnNames: [{name: "setDialogPopupVisible", parameters: null}]
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMMITTEE_MEMBERSHIP, {
      field: 'committeeMember',
      component: CommitteeMembershipComponent,
      config: this.windowConfigService.createConfig(PRESENCE_FORM_CONFIG, 'Committee member Audit'),
      calledFnNames: [{ name: 'setEntityRevision', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.METRIC_NAME, {
      field: 'metric',
      component: AddMetricComponent,
      config: this.windowConfigService.createConfig(ADD_METRIC_CONFIG, 'Metric Audit'),
      calledFnNames: [{ name: 'setEntityRevision', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.LOAN_CONFIG, {
      field: 'config',
      component: LoansConfigurationComponent,
      config: this.windowConfigService.createConfig(LOANS_CONFIG, 'Loan Configuration Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMPANY_GOVERNERANCE, {
      field: 'governanceView',
      component: GovernanceCommitteeComponent,
      config: this.windowConfigService.createConfig(PRESENCE_FORM_CONFIG, 'Governerance Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.KEY_DATE, {
      field: 'node',
      component: EditNodeComponent,
      config: this.windowConfigService.createConfig(ADD_PARAMETER_CONFIG, 'Company Key Date Audit'),
      calledFnNames: [{ name: 'viewRevision', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.CASHFLOW_TYPE, {
      field: 'node',
      component: EditNodeComponent,
      config: this.windowConfigService.createConfig(ADD_PARAMETER_CONFIG, 'Cashflow Type Audit'),
      calledFnNames: [{ name: 'viewRevision', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.INSTRUMENT_TYPE, {
      field: 'node',
      component: EditNodeComponent,
      config: this.windowConfigService.createConfig(ADD_PARAMETER_CONFIG, 'Cashflow Type Audit'),
      calledFnNames: [{ name: 'viewRevision', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.Investor_Cashflow_TYPE, {
      field: 'node',
      component: EditNodeComponent,
      config: this.windowConfigService.createConfig(ADD_PARAMETER_CONFIG, 'Investor Cashflow Type Audit'),
      calledFnNames: [{ name: 'viewRevision', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.PAYABLE_TYPE, {
      field: 'node',
      component: EditNodeComponent,
      config: this.windowConfigService.createConfig(ADD_PARAMETER_CONFIG, 'Payable Type Audit'),
      calledFnNames: [{ name: 'viewRevision', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.RECEIVABLE_TYPE, {
      field: 'node',
      component: EditNodeComponent,
      config: this.windowConfigService.createConfig(ADD_PARAMETER_CONFIG, 'Receivable Type Audit'),
      calledFnNames: [{ name: 'viewRevision', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.FINANCIAL_TYPE, {
      field: 'node',
      component: EditNodeComponent,
      config: this.windowConfigService.createConfig(ADD_PARAMETER_CONFIG, 'Financial Type Audit'),
      calledFnNames: [{ name: 'viewRevision', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.FOREX, {
      field: 'node',
      component: EditNodeComponent,
      config: this.windowConfigService.createConfig(ADD_PARAMETER_CONFIG, 'Financial Type Audit'),
      calledFnNames: [{ name: 'viewRevision', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.MEETING_CATEGORY, {
      field: 'node',
      component: EditNodeComponent,
      config: this.windowConfigService.createConfig(ADD_PARAMETER_CONFIG, 'Meeting Category Audit'),
      calledFnNames: [{ name: 'viewRevision', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.EXIT_TERM, {
      field: 'exitTerm',
      component: ExitTermsComponent,
      config: this.windowConfigService.createConfig(null, 'Exit Term Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.IMPACT_DATA, {
      field: 'classicImpact',
      component: ClassicImpactComponent,
      config: this.windowConfigService.createConfig(DETAIL_IMPACT_DATA_CONFIG, 'Impact Data Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.FEES_HISTORY, {
      field: 'feesHistory',
      component: AddFeesHistoryComponent,
      config: this.windowConfigService.createConfig(ADD_FEES_HISTORY_CONFIG, 'Fees History Audit'),
    });
    let windowConfKycAudit = { ...REVISIONS_LIST_CONFIG };
    windowConfKycAudit.tutoInfo = INTRO_CONFIG_CONTACT.kycAuditContact;

    this.componentByEntityMap.set(EntityAuditEnum.KYC_CONTACT, {
      field: 'contactKyc',
      component: KycDetailsComponent,
      config: this.windowConfigService.createConfig(windowConfKycAudit, 'KYC Contact Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.ADDRESS, {
      field: 'address',
      component: AddOtherDetailsComponent,
      config: this.windowConfigService.createConfig(SMALL, 'Address Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.EMAIL, {
      field: 'email',
      component: AddOtherDetailsComponent,
      config: this.windowConfigService.createConfig(SMALL, 'Email Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.PHONE, {
      field: 'phone',
      component: AddOtherDetailsComponent,
      config: this.windowConfigService.createConfig(SMALL, 'Phone Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.STAKEHOLDER, {
      field: 'stakeholder',
      component: DealStakeholderComponent,
      config: this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, 'Stakeholder Audit'),
      calledFnNames: [{ name: 'setExternalParticipant', parameters: null }],
    });
    this.componentByEntityMap.set(EntityAuditEnum.COMPANYSHAREHOLDING, {
      field: 'companyShareholding',
      component: AddShareholderComponent,
      config: this.windowConfigService.createConfig(SMALL, 'Shareholder Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.WORKFLOWDEFINITION, {
      field: 'workflowDefinition',
      component: TransitionsTabsComponent,
      config: this.windowConfigService.createConfig(SMALL, 'WorkflowDefinition Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.TEAM_DEFINITION, {
      field: 'teamDefinition',
      component: TeamsComponent,
      config: this.windowConfigService.createConfig(SMALL, 'TeamDefinition Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.BidirectionalRelation, {
      field: 'bidirectionalRelation',
      component: AddBidirectionalRelationsComponent,
      config: this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, 'Bidirectional Relation Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.DynamicLink, {
      field: 'dynamicLink',
      component: DynamicLinkDescriptionComponent,
      config: this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, 'Dynamic Link Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.USER_DYNAMIC_LINK, {
      field: 'userDynamicLink',
      component: DynamicLinkDescriptionComponent,
      config: this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, 'User Link Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.SHARING_RULE, {
      field: 'sharingRule',
      component: AddSharingRuleComponent,
      config: this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, 'Sharing Rule Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.MODULE, {
      field: 'module',
      component: DefaultAccessRightsComponent,
      config: this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, 'Module Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.INSTRUMENT, {
      field: 'Instrument',
      component: InstrumentEditComponent,
      config: this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, 'Instrument Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.PASSWORD_POLICY_SETTINGS, {
      field: 'PasswordPolicySettings',
      component: PasswordPolicyComponent,
      config: this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, 'Password Policy Settings Audit'),
    });
    this.componentByEntityMap.set(EntityAuditEnum.FOLLOW_UP, {
      field: 'followUp',
      component: AddFollowUpComponent,
      config: this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, 'Follow Up Audit'),
    });
  };

  loadAuditPage = (requestedPage: PageQuery): Observable<any> => {
    let url = `${this.baseResourceURI}/entities/revisions/${this.entityName}/page/${this.entityId}`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }

    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ResultWrapper<any>>(url, options);
  };
  loadTeamDefinitionAuditPage = (requestedPage: PageQuery): Observable<any> => {
    let url = `${this.baseResourceURI}/entities/revisions/team-definition/page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ResultWrapper<any>>(url, options);
  };
  loadWorkflowTeamDefinitionAuditPage = (requestedPage: PageQuery): Observable<any> => {
    let url = `${this.baseResourceURI}/entities/revisions/team-definition/workflow/page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ResultWrapper<any>>(url, options);
  };
  public getEntityState(entityName: string, entityId: number, revisionId: number): Observable<any> {
    let url = `${this.baseResourceURI}/entities/revisions/${entityName}/${entityId}/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public getDeletedEntities = (requestedPage: PageQuery): Observable<any> => {
    let url = `${this.baseResourceURI}/entities/revisions/${this.entityName}`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ResultWrapper<any>>(url, options);
  };

  public getDeletedEntity(entityName: string, entityId: number): Observable<any> {
    let url = `${this.baseResourceURI}/entities/revisions/${entityName}/${entityId}/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
  public getAlertListByEntityAtSpecificRevision(entityId: number, revisionNumber: number): Observable<any> {
    let url = `${this.baseResourceURI}/entities/revisions/alerts/${entityId}/${revisionNumber}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
  public getEntityActivitiesAtSpecificRevision(id: number, revisionNumber: number): Observable<any> {
    let url = `${this.baseResourceURI}/entities/revisions/${id}/activities/${revisionNumber}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
  public getEntityRoleBasedAccessConfigurationRevision(id: number, revisionNumber: number): Observable<any> {
    let url = `${this.baseResourceURI}/entities/revisions/dynamic-role-based-access-configuration/investors/${id}/${revisionNumber}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }
  public getDealRoleBasedAccessConfigurationRevision(id: number, revisionNumber: number): Observable<any> {
    let url = `${this.baseResourceURI}/entities/revisions/deals/dynamic-role-based-access-configuration/${id}/${revisionNumber}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public getLoansPageAtSpecificRevision(
    page: number,
    itemPerPage: number,
    fundId: number,
    revisionNumber: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/entities/revisions/loans/funds/${fundId}/${revisionNumber}`;
    let options = { ...this.options };
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemPerPage = itemPerPage;
    }
    options.params = params;

    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  getMainDealDetailsAtSpecificRevision(entityId: Number, revisionNumber: number): Observable<any> {
    let uri = `${this.baseResourceURI}/entities/revisions/deals/${entityId}/${revisionNumber}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  getFundRaisingActivitiesAtSpecificRevision(entityId: Number, revisionNumber: number): Observable<any> {
    let uri = `${this.baseResourceURI}/entities/revisions/fund-raising-activities/${entityId}/${revisionNumber}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
