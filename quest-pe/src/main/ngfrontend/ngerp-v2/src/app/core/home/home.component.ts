import { AfterViewInit, Component, Inject, OnDestroy, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { DOCUMENT } from '@angular/common';
import {
  ConfirmationDialogService,
  DynamicWindowComponent,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_COMMITEE,
  INTRO_CONFIG_COMPANY,
  INTRO_CONFIG_COMPLIANCE,
  INTRO_CONFIG_CONTACT,
  INTRO_CONFIG_DELIVERABLE,
  INTRO_CONFIG_DOCUMENT,
  INTRO_CONFIG_FUND,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_INVESTOR,
  INTRO_CONFIG_MEDIA,
  INTRO_CONFIG_PIPELINE,
  INTRO_CONFIG_PORTFOLIO,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { UsersComponent } from '../../user-management/components/users/users.component';
import { ProfileComponent } from '../../user-management/components/profile/profile.component';
import { InvestorportalmanagementComponent } from '../../user-management/components/investor-portal-management/investor-portal-management.component';
import { CompanyportalmanagementComponent } from '../../user-management/components/company-portal-management/company-portal-management.component';
import { CalendarComponent } from '../../calendar/components/calendar/calendar.component';
import { UserRoleComponent } from '../../user-management/components/user-role/user-role.component';
import { InvestorsComponent } from '../../investors/components/investors/investors.component';
import { ActiveFundComponent } from '../../fund/components/active-fund/active-fund.component';
import { DealDetailsComponent } from '../../pipeline/components/deal-details/deal-details.component';
import { SpvComponent } from '../../portfolio/components/spv/spv.component';
import { ExitsStartedComponent } from '../../portfolio/components/exits-started/exits-started/exits-started.component';
import { WatchListComponent } from '../../portfolio/components/watch-list/watch-list.component';
import { TasksComponent } from '../../tasks/components/tasks/tasks.component';
import { SearchService } from '../../utils/services/search.service';
import { InvestorDetailsComponent } from '../../investors/components/investor-details/investor-details.component';
import { ComparatorComponent } from '../../portfolio/components/comparator/comparator.component';
import { DealVisibility, Document, DocumentLinkedToEnum, NotificationStatusEnum, UserManagement } from 'models-lib';
import { PipelineService } from '../../pipeline/services/pipeline.service';
import {
  AppConstants,
  autoDisplayMenuItems,
  CustomSearchEntityEnum,
  DEAL_SNAPSHOT_CONFIG,
  FULL_SCREEN,
  FUNDRAISING_SNAPSHOT_CONFIG,
  ImgUtilsService,
  LARGE,
  MEDIUM,
  NotificationsListComponent,
  SMALL,
} from 'utils-lib';
import { PermissionService } from '../../utils/services/permission.service';
import { AlertsComponent } from '../../alerts/components/alerts/alerts.component';
import { ReceivablesComponent } from '../../receivables/components/receivables/receivables.component';
import { FundRaisingListComponent } from '../../fund-raising-opportunity/components/fund-raising-list/fund-raising-list.component';
import { ActionPlanComponent } from 'src/app/esg/components/esg/action-plan/action-plan.component';
import { ImpactDataComponent } from 'src/app/esg/components/esg/impact-data/impact-data.component';
import { ContactWindowComponent } from '../../crm-contact/components/contact-window/contact-window.component';
import { ActivitiesWindowComponent } from 'src/app/crm-activity/components/activities-window/activities-window.component';
import { FundRaisingActivitiesComponent } from 'src/app/crm-activity/components/fund-raising-activities/fund-raising-activities.component';
import { CashflowsListComponent } from '../../investment-cashflows/components/cashflows-list/cashflows-list.component';
import { ValuationsListComponent } from 'src/app/valuation/components/valuations-list/valuations-list.component';
import { NotificationService } from '../../utils/services/notification.service';
import { PortfolioListComponent } from 'src/app/portfolio-company/components/portfolio-list/portfolio-list.component';
import { DealsComponent } from '../../deal/components/deals/deals.component';
import { CapitalCallsDistributionsComponent } from '../../capital-calls-distributions/components/capital-calls-distributions/capital-calls-distributions.component';
import { FundRaisingOverviewComponent } from '../../fund-raising-opportunity/components/fund-raising-overview/fund-raising-overview.component';
import { MissionRequestWindowComponent } from '../../mission-request/components/mission-request-window/mission-request-window.component';
import { FUND_DETAILS_CONFIG } from '../../fund/fund.config';
import {
  FUND_RAISING_OPPORTUNITY_CONFIG,
  FUND_RAISING_OPPORTUNITY_DIALOG_CONFIG,
} from '../../fund-raising-opportunity/fund-raising-opportunity.config';
import { DashboardComponent } from 'src/app/dashboard/dashboard.component';
import { RoleOverviewComponent } from 'src/app/user-management/components/role-overview/role-overview.component';
import { AlertNotificationComponent } from 'src/app/alerts/components/alert-notification/alert-notification.component';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { ActivatedRoute, Router } from '@angular/router';
import { isNil } from 'lodash';
import { AddActivityComponent } from '../../crm-activity/components/add-activity/add-activity.component';
import { ADD_ACTIVITY_CONFIG } from '../../crm-activity/crm-activity.config';
import { AddInvestorComponent } from '../../investors/components/add-investor/add-investor.component';
import { ADD_INVESTOR_CONFIG } from '../../investors/investors.config';
import { AddFinancialComponent } from '../../financials/components/financials/add-financial/add-financial.component';
import { FINANCIALS_DETAILS_CONFIG } from '../../financials/financials.config';
import { CASHFLOWS_CONFIG } from '../../investment-cashflows/cashflow-config';
import CashflowDialogComponent from '../../investment-cashflows/components/cashflow-dialog/cashflow-dialog.component';
import { FundRaisingDialogComponent } from '../../fund-raising-opportunity/components/fund-raising-dialog/fund-raising-dialog.component';
import { Financial } from '../../financials/models/financial';
import { FundProfileComponent } from '../../fund/components/fund-profile/fund-profile.component';
import { ModuleLoadService } from '../../utils/services/module-load.service';
import { AddAlertComponent } from '../../alerts/components/add-alert/add-alert.component';
import { AddReceivableComponent } from '../../receivables/components/add-receivable/add-receivable.component';
import { ADD_ALERT_CONFIG } from '../../alerts/alerts-config';
import { ADD_RECEIVABLE_CONFIG } from '../../receivables/receivable-config';
import { SnapshotsComponent } from 'src/app/utils/components/snapshots/snapshots.component';

import { FeesComponent } from '../../fees/components/fees/fees.component';
import { TasksService } from 'src/app/tasks/services/tasks.service';
import { Subject, Subscription } from 'rxjs';
import { EventsOverviewComponent } from '../../events/components/events-overview/events-overview.component';
import { FundRaisingOpportunityService } from '../../fund-raising-opportunity/services/fund-raising-opportunity.service';
import { TemplatesComponent } from '../../deliverables/components/templates/templates.component';
import { CompanyProfileComponent } from 'src/app/profile/components/company-profile/company-profile.component';
import { UserProfileComponent } from 'src/app/profile/components/user-profile/user-profile.component';
import { CatalogListComponent } from '../../deliverables/components/catalog/catalog-list/catalog-list.component';
import { DeliverableTasksListComponent } from '../../deliverables/components/deliverable-tasks-list/deliverable-tasks-list.component';
import { MetricTemplateInstanceListComponent } from '../../deliverables/components/metric-template-instance-list/metric-template-instance-list.component';
import { TemplateMatchingListComponent } from '../../deliverables/components/template-matcher/template-matching-list/template-matching-list.component';
import { DeliverableComparatorComponent } from '../../deliverables/components/comparator/deliverable-comparator.component';
import { DealTypes } from '../../deal/models/DealTypesEnum';
import { OTHER_TEAM } from 'src/app/user-management/user-management.config';
import { debounceTime, distinctUntilChanged, map, switchMap, tap } from 'rxjs/operators';
import { CompanyProfileMetricConfigComponent } from 'src/app/profile/components/company-profile-metric-config/company-profile-metric-config.component';
import { ParametersService } from 'src/app/utils/services/parameters.service';
import { ParameterNewComponent } from 'src/app/parameters/components/parameter-new/parameter-new.component';
import { MetricGlobalConfigComponent } from 'src/app/deliverables/components/metric-global-config/metric-global-config.component';
import { ImportTemplateService } from 'src/app/utils/services/import-template.service';
import { InvestorTypes } from '../../investors/models/InvestorEnum';
import { DashboardCompanyComponent } from '../../portfolio/components/dashboard-company/dashboard-company.component';
import { OtherTeamComponent } from 'src/app/user-management/components/other-team/other-team.component';
import { ImportTemplateMap } from 'src/app/utils/config/import-template-map';
import { saveAs } from 'file-saver';
import { CustomWorkflowListComponent } from '../../workflow/components/custom-workflow-list/custom-workflow-list.component';
import { ProcessDefinitionListComponent } from 'src/app/process-builder/components/process-definition-list/process-definition-list.component';
import { ContactTypesEnum } from '../../crm-contact/models/ContactTypes';
import { AffinityProfileComponent } from 'src/app/affinity-plugin/components/affinity-profile/affinity-profile.component';
import { TimeSheetComponent } from '../../time-sheet/components/time-sheet/time-sheet.component';
import { TimeSheetReportingComponent } from '../../time-sheet/components/reporting/time-sheet-reporting.component';
import { CommitteeListComponent } from '../../committee-meeting/components/committee-list/committee-list.component';
import {
  COMMITTEECONFIG,
  COMMITTEETOPICCONFIG,
  INVESTMENT_MEMBERSHIP_CONFIG,
} from '../../committee-meeting/committee-meeting.config';
import { CommitteeMembershipComponent } from '../../committee-meeting/components/committee-membership/committee-membership.component';
import { DashboardLayoutService } from '../../reporting-dashboard/services/dashboard-layout.service';
import { ReportingTypes } from '../../utils/config/Reporting-Utils';
import { DashboardsListComponent } from 'src/app/reporting-dashboard/layout/containers/dashboards-list/dashboards-list.component';
import { DashboardLayoutComponent } from 'src/app/reporting-dashboard/layout/containers/dashboard-layout/dashboard-layout.component';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { AddNewDealComponent } from 'company-deal-lib';
import { PARAMETER_CONFIG } from 'src/app/parameters/parameter-config';
import { ComponentConfigurationTabsComponent } from 'src/app/parameters/components/component-configuration-tabs/component-configuration-tabs.component';
import { LoansListComponent } from 'src/app/loans/components/loans-list/loans-list.component';
import { WorkflowRulesListComponent } from '../../workflow/components/workflow-rules-list/workflow-rules-list.component';
import { ConfigurationsListComponent } from 'src/app/deliverables/components/comparator/components/configurations-list/configurations-list.component';
import { BankAccountsComponent } from 'src/app/investors/components/investor-details/funds/bank-accounts/bank-accounts.component';
import { PushNotificationService } from '../../utils/services/push-notification.service';
import { OtherCompanyService } from 'src/app/crm-contact/services/other-company.service';
import { NoticeImportTemplateConfigurationComponent } from 'src/app/notices/components/notice-import-template-configuration/notice-import-template-configuration.component';
import { NOTICE_TEMPLATE_CONFIG } from 'src/app/notices/notices-config';
import { NoticeTemplateImportConfiguration } from 'src/app/notices/models/notice-template-import-configuration';
import { LOANS_CONFIG } from 'src/app/loans/loans-config';
import { LoansConfigurationComponent } from 'src/app/loans/components/loans-configuration/loans-configuration.component';
import { TeamsComponent } from 'src/app/workflow/components/teams/teams.component';
import { QuestDocumentsComponent } from 'src/app/documents/components/quest-documents/quest-documents.component';
import { ChatRoomComponent } from 'src/app/chat/components/chat-room/chat-room.component';
import { CommitteeService } from 'src/app/committee-meeting/services/committee.service';
import { DeleteConfigurationComponent } from 'src/app/parameters/components/delete-configuration/delete-configuration.component';
import { RolesService } from 'src/app/user-management/services/roles.services';
import { IpAddressRestrictionsComponent } from 'src/app/parameters/components/ip-address-restrictions/ip-address-restrictions.component';
import { MainTableComponent } from '../../metrics-monitoring/components/main-table/main-table.component';
import { MenubarSub } from 'primeng/menubar';
import { CommitteeFollowUpTopicComponent } from 'src/app/committee-meeting/components/committee-follow-up-topic/committee-follow-up-topic.component';
import { FullScreenUtilsService } from '../../utils/services/full-screen-utils.service';
import { ConflictedContactComponent } from '../../outlook/components/conflicted-contact/conflicted-contact.component';
import { DeletedEntityComponent } from '../../utils/components/deleted-entity/deleted-entity.component';
import { DashboardViewComponent } from 'src/app/reporting-dashboard/layout/containers/dashboard-view/dashboard-view.component';
import { ReportingEventsService } from 'src/app/reporting-dashboard/SharedEvents/ReportingEvents.service';
import { DashboardLayout } from 'src/app/reporting-dashboard/models/dashboard-layout';
import { MainPageConfigComponent } from '../../parameters/components/main-page-config/main-page-config.component';
import { DisplayConfigService } from '../../parameters/services/DisplayConfig.service';
import { TranslateService } from '@ngx-translate/core';
import { ContactDetailsComponent } from 'src/app/crm-contact/components/contact-details/contact-details.component';
import { ImportTasksComponent } from '../../utils/modules/dynamic-file-import/components/import-tasks/import-tasks.component';
import { NewCompaniesListComponent } from 'src/app/company/components/new-companies-list/new-companies-list.component';
import { FormBuilderComponent, FormBuilderNewComponent } from 'form-builder-lib';
import { ComplianceAlertListComponent } from 'src/app/compliance-alert/components/compliance-alert-list/compliance-alert-list.component';
import { RuleListComponent } from 'src/app/custom-rule/components/rule-list/rule-list.component';
import { SpvService } from 'src/app/portfolio/services/spv.service';
import { SpvDetailsComponent } from 'src/app/portfolio/components/spv/spv-details/spv-details.component';
import { SPV_DETAILS_CONFIG } from 'src/app/portfolio/portfolio.config';
import { CompanyDetailsComponent } from 'src/app/company/components/company-details/company-details/company-details.component';
import { COMPANY_DEAL_CONFIG } from 'src/app/pipeline/pipeline.config';
import { CompanyService } from 'src/app/company/services/company.service';
import { InvestmentCashflowsService } from '../../investment-cashflows/services/investment-cashflows.service';
import { TemplateListComponent } from 'src/app/crm-mailing/components/template-list/template-list.component';
import { ZoomApiConfigurationStepsComponent } from '../../api-configuration-steps/components/zoom-api-configuration-steps/zoom-api-configuration-steps.component';
import { MicrosoftApiConfigurationStepsComponent } from '../../api-configuration-steps/components/microsoft-api-configuration-steps/microsoft-api-configuration-steps.component';
import { GoogleApiConfigurationStepsComponent } from '../../api-configuration-steps/components/google-api-configuration-steps/google-api-configuration-steps.component';
import { MailJobDisplayComponent } from 'src/app/crm-mailing/components/mail-job-display/mail-job-display.component';
import { MissionsComponent } from 'src/app/mission-request/components/missions/missions.component';
import { VersionsListComponent } from '../../release-notes/components/versions-list/versions-list.component';
import { ConversationComponent } from 'chat-lib';
import { ConversationService } from '../../real-time-chat/services/conversation.service';
import { PostListComponent } from '../../forum/components/post-list/post-list.component';
import { MenuItem } from 'primeng/api';
import { DialogService } from 'primeng/dynamicdialog';
import { DarkModeService } from '../../utils/services/dark-mode.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ChecklistsComponent } from '../../custom-checklist-builder/components/builder/checklists/checklists.component';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { InvestorVehiclesComponent } from '../../investors/components/investor-vehicles/investor-vehicles.component';

import { PowerBiDashboardComponent } from '../../utils/components/power-bi-dashboard/power-bi-dashboard.component';
import { FundDetailsComponent } from '../../fund/components/fund-details/fund-details.component';
import { GrantListComponent } from '../../grant-management/components/grant-list/grant-list.component';
import { GrantStatusComponent } from '../../grant-management/components/grant-status/grant-status.component';
import { GrantProjectListComponent } from '../../grant-management/components/grant-project-list/grant-project-list.component';
import { GrantCompanyListComponent } from 'src/app/grant-management/components/grant-company-list/grant-company-list.component';
import { GrantImportHistoryComponent } from '../../grant-management/components/grant-import-history/grant-import-history.component';
import { QuestConfigService } from 'src/app/utils/services/quest-config.service';
import { HttpClient } from '@angular/common/http';
import { TaskOpportunityHistoryComponent } from '../../pipeline/components/task-opportunity-history/task-opportunity-history.component';
import { VersionService } from './services/VersionService';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AccessRightsComponent } from 'src/app/access-rights/components/access-rights/access-rights.component';
import { UsersService } from '../../user-management/services/users.services';
import { CompanyStatusComponent } from 'src/app/workflow/components/company-status/company-status.component';
import { InstrumentListComponent } from 'src/app/instruments/components/instrument-list/instrument-list.component';
import { PasswordPolicyComponent } from '../../parameters/components/password-policy/password-policy.component';
import { HomeDocumentsComponent } from 'src/app/documents/components/home-documents/home-documents.component';
import { TemplateService } from 'src/app/crm-mailing/services/template/template.service';
import { TemplateGalleryComponent } from '../../crm-mailing/components/template-gallery/template-gallery.component';
import { ExternalCalendarsAccountListComponent } from 'src/app/external-calendars/components/external-calendars-account-list/external-calendars-account-list.component';
import { UnlayerConfigurationStepsComponent } from '../../crm-mailing/components/unlayer-configuration-steps/unlayer-configuration-steps.component';
import { ImapConfigurationsComponent } from 'src/app/crm-mailing/components/imap-configurations/imap-configurations.component';
import { ScreenLockService } from '../../utils/services/screen-lock.service';
import { MetricInstanceService } from 'src/app/deliverables/services/metric-instance.service';
import { UploadSectionComponent } from '../../ia-chat/components/upload-section/upload-section.component';
import { ChartSectionComponent } from '../../ia-chat/components/chart-section/chart-section.component';
import { FundLiberationComponent } from '../../fund-liberation/components/fund-liberation/fund-liberation.component';
import { AssistantSectionComponent } from '../../ia-chat/components/assistant-section/assistant-section.component';
import { ReportingSectionComponent } from '../../ia-chat/components/reporting-section/reporting-section.component';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css'],
  providers: [DisplayConfigService],
})
export class HomeComponent implements OnInit, AfterViewInit, OnDestroy {
  //HOTFIX HARD CODED TRANSLATE CONFIG
  static ENG_MCP_HOME_translationData = {
    SEARCH: 'Search...',
    USERMANAGEMENT_MENU_QUICK_ADD: 'Quick Add',
    USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW: 'Deal Flow & CRM',
    USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW_NEW_DEAL: 'New Deal',
    USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW_NEW_CONTACT: 'New Contact',
    USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW_NEW_ACTIVITY: 'New Activity',
    USERMANAGEMENT_MENU_FUNDRAISING: 'FundRaising',
    USERMANAGEMENT_MENU_FUNDRAISING_NEW_FUND_OPPORTUNITY: 'New FundRaising Opportunity',
    USERMANAGEMENT_MENU_FUNDRAISING_NEW_INVESTOR: 'New Investor',
    USERMANAGEMENT_MENU_FUNDRAISING_NEW_FUND: 'New Fund',
    USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING: 'Portfolio Monitoring',
    USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING_NEW_FUND_CASHFLOW: 'New Fund Cashflow',
    USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING_NEW_ALERT: 'New Alert',
    USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING_NEW_RECEIVABLE: 'New Receivable',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES: 'Import Templates',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_DEALFLOW: 'Deals',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_COMPANIES: 'Companies',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_FUNDS: 'Funds',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_INVESTORS: 'Investors',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_CONTACTS: 'Contacts',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_PORTFOLIO_CASHFLOWS: 'Portfolio CashFlows',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_PORTFOLIO_LOANS: 'Portfolio Loans',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_CAP_TABLES: 'Cap tables',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_CAPITAL_CALLS: 'Capital Calls & Dist',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_NOTICE: 'Notice',
    USERMANAGEMENT_MENU_REPORTING: 'Reporting',
    USERMANAGEMENT_MENU_REPORTING_DEALS: 'Deals',
    USERMANAGEMENT_MENU_REPORTING_FUNDRAISING: 'FundRaising',
    USERMANAGEMENT_MENU_REPORTING_INVESTMENT_CASHFLOWS: 'Investment Cashflows',
    USERMANAGEMENT_MENU_REPORTING_INVESTOR_CASHFLOWS: 'Investor Cashflows',
    USERMANAGEMENT_MENU_REPORTING_ESG_ACTION_PLANS: 'ESG Action Plans',
    USERMANAGEMENT_MENU_REPORTING_VARIOUS_DASHBOARDS: 'Various Dashboards',
    USERMANAGEMENT_MENU_REPORTING_FINANCIALS: 'Financials',
    USERMANAGEMENT_MENU_REPORTING_DASHBOARDS_LIST: 'Dashboards List',
    USERMANAGEMENT_MENU_REPORTING_MASS_MAILING: 'Mass Mailing',
    USERMANAGEMENT_MENU_ADMINISTRATION: 'Administration',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT: 'Access Management',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS: 'Accounts',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS_ERP: 'ERP',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS_INVESTOR_PORTAL: 'Investor Portal',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS_COMPANY_PORTAL: 'Company Portal',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ROLES: 'Roles',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ROLES_ROLES_LIST: 'Roles List',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ROLES_USER_ASSIGNMENT: 'User Assignment',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PROFILES: 'Profiles',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PROFILES_COMPANY_PROFILE: 'Company Profile',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PROFILES_USER_PROFILE: 'User Profile',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_SETTINGS: 'Settings',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_IP_ADDRESS: 'IP Address Restrictions',
    USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS: 'Parameters',
    USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS_PARAMETERS_LIST: 'Parameters List',
    USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS_FIELDS_VISIBILITY: 'Fields Visibility',
    USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS_DISPLAY_CONFIGURATION: 'Display Configuration',
    USERMANAGEMENT_MENU_ADMINISTRATION_PLUGINS: 'Plugins',
    USERMANAGEMENT_MENU_ADMINISTRATION_PLUGINS_OUTLOOK_PLUGIN: 'Outlook Plugin',
    USERMANAGEMENT_MENU_ADMINISTRATION_PLUGINS_AFFINITY_PLUGIN: 'Affinity Plugin',
    USERMANAGEMENT_MENU_ADMINISTRATION_FUND_TEAMS: 'Fund Teams',
    USERMANAGEMENT_MENU_ADMINISTRATION_FUND_TEAMS_TEAM_STRUCTURE: 'Team Structure',
    USERMANAGEMENT_MENU_ADMINISTRATION_FUND_TEAMS_TEAM_EMAIL: "Team's Emails",
    USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS: 'Workflows',
    USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS_WORKFLOW_EDITOR: 'Workflow Editor',
    USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS_WORKFLOW_MANAGEMENT_BUILDER: 'Workflow management Builder',
    USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS_PROCESS_BUILDER: 'Process Builder',
    USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS_CHECKLIST_BUILDER: 'Checklist Builder',
    USERMANAGEMENT_MENU_ADMINISTRATION_FORM_BUILDER: 'Form Builder',
    USERMANAGEMENT_MENU_ADMINISTRATION_MAILING_TEMPLATE_LIST: 'Mailing',
    USERMANAGEMENT_MENU_ADMINISTRATION_COMPANY_STATUS: 'Company Status',
    SIDEBAR_CONTACTS: 'Contacts',
    SIDEBAR_PIPELINE: 'Pipeline',
    SIDEBAR_PIPELINE_PER_STATUS: 'Pipeline per Status',
    SIDEBAR_PIPELINE_ALL_DEALS: 'All Deals',
    SIDEBAR_PIPELINE_NEW_DEAL: 'New Deal',
    SIDEBAR_PIPELINE_ACTIVE_DEALS: 'Active Deals',
    SIDEBAR_PIPELINE_DEAD_DEALS: 'Dead Deals',
    SIDEBAR_COMMITTEE: 'Committee',
    SIDEBAR_COMMITTEE_LIST: 'Committee List',
    SIDEBAR_COMMITTEE_FOLLOW_UP: 'Follow Up',
    SIDEBAR_COMPANIES: 'Companies',
    SIDEBAR_PORTFOLIO: 'Portfolio',
    SIDEBAR_PORTFOLIO_ALL_INVESTMENTS: 'All investments',
    SIDEBAR_PORTFOLIO_PORTFOLIO_DEALS: 'Portfolio Deals',
    SIDEBAR_PORTFOLIO_EXITED_DEALS: 'Exited Deals',
    SIDEBAR_PORTFOLIO_SPV: 'SPV',
    SIDEBAR_PORTFOLIO_WATCHLIST: 'Watchlist',
    SIDEBAR_PORTFOLIO_FINANCIALS: 'Financials',
    SIDEBAR_PORTFOLIO_FINANCIAL_CONFIGURATIONS_LIST: 'Financial configurations list',
    SIDEBAR_PORTFOLIO_ESG_ACTION_PLANS: 'ESG Action Plans',
    SIDEBAR_PORTFOLIO_VALUE_CREATION_PLAN: 'Value Creation Plans',
    SIDEBAR_PORTFOLIO_IMPACT_DATA: 'Impact Data',
    SIDEBAR_PORTFOLIO_DASHBOARD_MINUTES: 'Dashboard Minutes',
    SIDEBAR_PORTFOLIO_ALERTS: 'Alerts And Reminders',
    SIDEBAR_PORTFOLIO_RECEIVABLES_PAYABLES: 'Receivables And Payables',
    SIDEBAR_PORTFOLIO_RECEIVABLES: 'Receivables',
    SIDEBAR_PORTFOLIO_FEES: 'Fees',
    SIDEBAR_PORTFOLIO_EXITS_STARTED: 'Exits started',
    SIDEBAR_PORTFOLIO_IMPACTDATA_COMPARATOR: 'ImpactData Comparator',
    SIDEBAR_PORTFOLIO_IMPACTDATA_COMPARATOR_CONFIGURATIONS_LIST: 'Impact data configurations list',
    SIDEBAR_PORTFOLIO_VALUATION: 'Valuation',
    SIDEBAR_FUNDS: 'Fund',
    SIDEBAR_FUNDS_ACTIVE_FUND: 'Active fund',
    SIDEBAR_FUNDS_PORTFOLIO: 'Portfolio',
    SIDEBAR_FUNDS_CAPITAL_CALLS: 'Capital Calls And Dist',
    SIDEBAR_FUNDS_CASHFLOWS: 'Cashflows',
    SIDEBAR_FUNDS_LOANS: 'Loans',
    SIDEBAR_FUNDS_LOANS_LIST: 'Loans list',
    SIDEBAR_FUNDS_LOANS_CONFIG: 'Loans configuration',
    SIDEBAR_FUNDS_LOANS_VALUATION: 'Valuation',
    SIDEBAR_FUNDS_BANK_ACCOUNTS: 'Bank Accounts',
    SIDEBAR_FUNDS_FUND_DOCUMENTS: 'Fund documents',
    SIDEBAR_FUNDRAISING: 'FundRaising',
    SIDEBAR_FUNDRAISING_DASHBOARD: 'Dashboard',
    SIDEBAR_FUNDRAISING_OPPORTUNITIES: 'FundRaising opportunities',
    SIDEBAR_FUNDRAISING_ACTIVITIES: 'Activities',
    SIDEBAR_FUNDRAISING_EVENTS: 'Events',
    SIDEBAR_INVESTORS: 'Investors',
    SIDEBAR_INVESTORS_CURRENT: 'Current investors',
    SIDEBAR_INVESTORS_PROSPECTOR: 'Prospective investors',
    SIDEBAR_VEHICLES: 'Vehicles',
    SIDEBAR_CALENDAR: 'Calendar',
    SIDEBAR_TIME_SHEET: 'Time Sheet',
    SIDEBAR_TIME_SHEET_REPORTING: 'Rapports',
    SIDEBAR_DELIVERABLES: 'Deliverables',
    SIDEBAR_DELIVERABLES_TASKS: 'Tasks',
    SIDEBAR_DELIVERABLES_CONFIGURATION: 'Configuration',
    SIDEBAR_DELIVERABLES_CONFIGURATION_CATALOG: 'Catalog',
    SIDEBAR_DELIVERABLES_CONFIGURATION_TEMPLATE_EDITOR: 'Templates Editor',
    SIDEBAR_DELIVERABLES_CONFIGURATION_DELIVERABLES_SETTINGS: 'Deliverables Settings',
    SIDEBAR_DELIVERABLES_METRICS: 'Metrics',
    SIDEBAR_DELIVERABLES_MONITORING: 'Monitoring',
    SIDEBAR_DELIVERABLES_DOCUMENTS: 'Documents',
    SIDEBAR_CONTACTS_INVESTORS: 'Investors',
    SIDEBAR_CONTACTS_CONTACT_DEAL_FLOW_COMPANIES: 'Contact deal flow companies',
    SIDEBAR_CONTACTS_DEAL_FLOW_COMPANIES: 'Deal flow companies',
    SIDEBAR_CONTACTS_PROSPECTS: 'Prospects',
    SIDEBAR_CONTACTS_PORTFOLIO_COMPANIES: 'Portfolio companies',
    SIDEBAR_CONTACTS_ACTIVITIES: 'Activities',
    SIDEBAR_CONTACTS_OTHER_COMPANY: 'Other Company',
    SIDEBAR_CONTACTS_OTHER_STAKEHOLDER: 'Other Stakeholder',
    SIDEBAR_CHAT: 'Chat',
    SIDEBAR_MISSIONS: 'Missions',
    SIDEBAR_MISSIONS_REQUEST: 'Mission Requests',
    NAVBAR_PROFILE: 'Profile',
    NAVBAR_TASKS: 'Tasks',
    NAVBAR_ALERTS: 'Alerts and Reminders',
    NAVBAR_IMPORT_TASKS: 'Import tasks',
    NAVBAR_MESSAGES: 'Messages',
    NAVBAR_CALENDAR: 'Calendar',
    NAVBAR_LOGOUT: 'Logout',
    MEMBERSHIP: 'membership',
    ADD_MEMBER_CHAT: 'You have been added to a group conversation.',
    MESSAGE_REACTION: ' reacted to your message.',
    DELETED_MEMBER_CHAT: 'you have been deleted from a group conversation.',
    LEFT_MEMBER_CHAT: 'left a group conversation.',
    NEW_MEMBER_CHAT: 'added a member to a group conversation.',
    DELETE_MEMBER_CHAT: ' deleted a member from a group conversation.',
    SIDEBAR_GRANTS: 'Grants',
    SIDEBAR_GRANTS_LIST: 'List of Grants',
    SIDEBAR_GRANTS_STATUS: 'Status of Grants',
    SIDEBAR_GRANTS_PROJECT: 'Projects',
    SIDEBAR_GRANTS_COMPANY_LIST: 'Grant Company List',
    GRANT_STATUS: 'Status of Grants',
    GRANTS: 'Grants',
    PROJECTS: 'Projects',
    GRANTS_IMPORT_HISTORY: 'Data Consumption History',
  };
  static ENG_MCP_HOME_componentName = {
    VALUE_CREATION_PLAN: 'Value Creation Plans',
    SEND_EMAIL: 'Send Email',
    ADD_RELATION: 'Add relation',
    CURRENT_INVESTORS: 'Current investors',
    VEHICLES: 'Vehicles',
    INVESTORS_PROSPECTOR: 'Prospective investors',
    DEAL_DETAILS: 'Deal Details',
    FUNDS: 'Funds',
    INVESTOR: 'Investor',
    INVESTORS: 'Investors',
    CALENDAR: 'Calendar',
    PARAMETERS: 'Parameters',
    ACTIVITIES: 'Activities',
    COMPANY_PORTAL: 'Company portal management',
    NEW_COMPANY_AND_DEAL: 'Add New Deal',
    PORTFOLIO: 'Portfolio',
    CAPITAL_CALLS_AND_DISTRIBUTIONS: 'Capital Calls And Distributions',
    DEAD_DEALS: 'Dead Deals',
    VALUATION: 'Valuation',
    TASKS: 'Tasks',
    NOTIFICATIONS_ALERTS: 'Alerts',
    IMPORT_TASKS: 'Import Tasks',
    ESG_ACTION_PLANS: 'ESG Action Plans',
    IMPACT_DATA: 'Impact Data',
    RECEIVABLES_AND_PAYABLES: 'Receivables And Payables',
    RECEIVABLES: 'Receivables',
    ALL_DOCUMENTS: 'All Documents',
    ADD_CONTACT: 'Add Contact',
    EDIT_CONTACT: 'Edit Contact',
    FEES: 'Fees',
    FUNDRAISING_EVENT: 'FundRaising Event',
    WATCH_LIST: 'Watch List',
    CONFIGURATIONS_LIST: 'Configurations List',
    FINANCIALS_COMPARATOR: 'Financials Comparator',
    DASHBOARD_MINUTES: 'Dashboard Minutes',
    COMPANIES: 'Companies',
    COMPANY_PROFILE: 'Company Profile',
    USER_PROFILE: 'User Profile',
    DELIVERABLE_TASKS: 'Deliverable Tasks',
    METRICS: 'Metrics',
    METRICS_MONITORING: 'Metrics Monitoring',
    OTHER_TEAM: 'Other Team',
    LOANS: 'Loans',
    BANK_ACCOUNT: 'Bank Account',
    FUND_TEAM: 'Fund Team',
    DEAL_SNAPSHOTS_BY_STATUS: 'Deal snapshots by status',
    DEAL_FLOW_COMPANIES: 'Deal flow companies',
    PORTFOLIO_COMPANIES: 'Portfolio Companies',
    OTHER_COMPANY: 'Other Company',
    OTHER_STAKEHOLDER: 'Other Stakeholder',
    USERS: 'Users',
    ROLES: 'Roles',
    USER_ROLE: 'User Role',
    INVESTOR_PORTAL_MANAGEMENT: 'Investor portal management',
    COMPANY_PORTAL_MANAGEMENT: 'Company portal management',
    ADD_ACTION: 'Add Action',
    ADD_ACTIVITY: 'Add activity',
    ADD_OTHER_COMPANY: 'Add Other Company',
    EDIT_ACTION: 'Edit Action',
    EDIT_ACTIVITY: 'Edit activity',
    ADD_COINVESTOR: 'Add Co-Investor',
    ADD_DOCUMENT: 'Add Document',
    NEW_CONTACT: 'New Contact',
    ADD_AFFILIATES: 'Add Affiliates',
    ADD_USER_PROFILE: 'Add User Profile',
    ADD_CAPTABLE_INFO: 'Add CapTable Info',
    EDIT_CAPTABLE_NAME: 'Edit CapTable Name',
    ADD_OPERATIONS: 'Add operations',
    ADD_SHAREHOLDER: 'Add shareholder',
    EDIT_DOCUMENT: 'Edit Document',
    EDIT_COINVESTOR: 'Edit Co-Investor',
    ADD_AFFILIATE: 'Add affiliate',
    EDIT_AFFILIATE: 'Edit affiliate',
    ADD_COMPANY: 'Add Company',
    ADD_RECEIVABLE: 'Add Receivable/Payable',
    ADD_FINANCIAL: 'Add Financial',
    ADD_NEW_METRIC: 'Add new Metric',
    ADD_METRIC: 'Add Metric',
    EDIT_METRIC: 'Edit Metric',
    ADD_INCIDENT_ACCIDENT: 'Add incidents | accidents',
    EDIT_INCIDENT: 'Edit Incident',
    ADD_VISIT_HISTORY: 'Add visit/History',
    EDIT_VISIT_HISTORY: 'Edit visit/History',
    ADD_ENHANCEMENT: 'Add enhancement',
    EDIT_ENHANCEMENT: 'Edit enhancement',
    ADD_RISK_RATING: 'Add  Risk Rating',
    EDIT_RISK_RATING: 'Edit  Risk Rating',
    ADD_CERTIFICATION: 'Add  Certification',
    EDIT_CERTIFICATION: 'Edit  Certification',
    ADD_SITE: 'Add Site',
    EDIT_SITE: 'Edit Site',
    ADD_ACTION_PLAN: 'Add action plan',
    EDIT_ACTION_PLAN: 'Edit Action Plan',
    ADD_ROLE: 'Add Role',
    ADD_ROLES: 'Add Roles',
    ADD_CATEGORY: 'Add Category',
    ADD_FUND: 'Add Fund',
    NEW_FUND: 'New Fund',
    ADD_NEW_CAPIAL: 'Add new Capital Call & Dist',
    EDIT_CAPIAL: 'Edit Capital Call & dist',
    ADD_NEW_VALUATION: 'add new valuation',
    ADD_VALUATION: 'Add Valuation',
    EDIT_VALUATION: 'Edit Valuation',
    CASHFLOW_LIST: 'Cashflows List',
    EXIT_TERMS: 'Exit Terms',
    VALUATION_LIST: 'Valuations List',
    ADD_FUND_CASHFLOW: 'Add Fund Cashflow',
    EDIT_FUND_CASHFLOW: 'Edit Fund Cashflow',
    ADD_CASHFLOW: 'Add Cashflow',
    NO_CASHFLOW_FOUND: 'No Funds Cashflows Found',
    NO_EXIT_TERMS_FOUND: 'Exit Terms Not Found',
    NO_VALUATION_FOUND: 'No Valuation Found',
    ADD_FUNDRAISING: 'Add FundRaising Opportunity',
    ADD_FUND_MEETING: 'Add Fund Meeting',
    EDIT_FUND_MEETING: 'Edit Fund Meeting',
    ADD_NOTICE: 'Add Notice',
    EDIT_NOTICE: 'Edit Notice',
    NOTICE: 'Notice',
    DOWNLOAD_NOTICE: 'Download Notice',
    NOTICE_PDF: 'Notice PDF',
    NOTICE_REPORT_CONFIGURATION: 'Notice Report Configuration',
    NOTICE_REPORT: 'Notice Report Config',
    ADD_DRAWDOWN_DISTRIBUTION: 'Add Drawdown/Distribution',
    EDIT: 'Edit',
    ADD: 'Add',
    CONFIGURATION_PER_YEAR: 'Configuration Per Year',
    ADD_STAKEHOLDER: ' Add stakeholder',
    EDIT_STAKEHOLDER: 'Edit stakeholder',
    ADD_COMPANY_DEAL: 'Add Company Deal',
    ADD_COMPANY_INVESTOR: 'Add Company Investor',
    ADD_FOLLOW_ON_DEAL: 'Add Follow-On Deal',
    ADD_INDICATOR: 'Add Indicator',
    OVERVIEW_INDICATOR: 'Overview Indicators',
    ADD_MEETING: 'Add Meeting',
    EDIT_MEETING: 'Edit Meeting',
    ADD_LOAN: 'Add Loan',
    EDIT_LOAN: 'Edit Loan',
    ADD_SECTION_NAME: 'Add Section name',
    EDIT_SECTION_NAME: 'Edit section name',
    ADD_SUB_SECTION_NAME: 'Add Subsection name',
    ADD_NEW_TEMPLATE: 'Add new template',
    EDIT_NEW_TEMPLATE: 'Edit new template',
    CLONE_TEMPLATE: 'Clone template',
    ADD_FEES: 'Add Fees',
    EDIT_FEES: 'Edit Fees',
    ADD_COMMITTEE: 'Add Committee',
    ADD_FEES_HISTORY: 'Add fees history',
    IMPACT_DATA_COMPARATOR: 'Impact Data Comparator',
    ADD_NEW_COLUMN: 'Add new column',
    ADD_IMPACT: 'Add Impact',
    ADD_CLASSIC_IMPACT: 'Add Classic Impact',
    EDIT_CLASSIC_IMPACT: 'Edit Classic Impact',
    EDIT_IMPACT_ACCIDENT: 'Edit impact accident',
    ADD_IMPACT_ACCIDENT: 'Add impact accident',
    EDIT_IMPACT_INDICATOR: 'Edit impact indicator',
    ADD_IMPACT_INDICATOR: 'Add impact indicator',
    FINANCIAL_CONFIGURATION_LIST: 'Financial configuration list',
    IMPACT_DATA_CONFIGURATION_LIST: 'Impact Data configuration list',
    SIDEBAR_DELIVERABLES_CONFIGURATION_CATALOG: 'Catalogue',
    EDIT_ROLE: 'Edit role',
    EDIT_USER: 'Edit User',
    ADD_USER: 'Add User',
    USER_LOG: 'User Log',
    ADD_USER_PORTAL: 'Add Investor Portal Management',
    EDIT_USER_PORTAL: 'Edit Investor Portal Management',
    EDIT_COMPANY_PROFILE: 'Edit Company Profile',
    ADD_COMPANY_PROFILE: 'Add Company Profile',
    EDIT_USER_PROFILE: 'Edit User Profile',
    ADD_COMPANY_PORTAL_MANAGEMENT: 'Add Company Portal Management',
    EDIT_COMPANY_PORTAL_MANAGEMENT: 'Edit Company Portal Management',
    ADD_TEAM_GROUP: 'Add Team Group',
    EDIT_TEAM_LABEL: 'Edit team label',
    ADD_TEAM: 'Add Team',
    EDIT_TEAM: 'Edit Team',
    ADD_WORKFLOW_DEFINITION: 'Add Workflow Definition',
    ADD_CUSTOM_WORKFLOW: 'Add new custom workflow',
    ADD_STATUS: 'Add Status',
    SELECT_CHECKLIST: 'Select a checklist',
    ADD_CHECKLIST: 'Add checklist',
    SELECTED_CHECKLIST: 'Selected checklist: ',
    ADD_PROCESS: 'Add a process',
    PLANNED_PROCESS: 'Planned Process',
    ADD_TASK: 'Add task',
    EDIT_TASK: 'Edit task',
    ALERTS: 'Alerts And Reminders',
    EDIT_OTHER_COMPANY: 'Edit Other Company',
    ADD_FUNDRAISING_EVENT: 'Add FundRaising Event',
    EDIT_FUNDRAISING_EVENT: 'Edit FundRaising Event',
    SHOW_INVESTOR_AND_CONTACT: 'Show Investor & Contact tables',
    INVESTORS_CONTACTS_LIST: 'Investors & Contacts list',
    ADD_EVENT: 'Add Event',
    ADD_FUNDRAISING_ACTIVITY: 'Add fundRaising activity',
    EDIT_FUNDRAISING_ACTIVITY: 'Edit fundRaising activity',
    FUNDRAISING: 'FundRaising',
    CHAT: 'Chat',
    ADD_MISSION_REQUEST: 'Add Request',
    SIDEBAR_GRANTS_HISTORY_IMPORT: 'Data Consumption History',
    CHECKLIST_BUILDER: 'Checklist Builder',
    COMPANY_STATUS: 'Company status',
  };
  static FR_MCP_HOME_translationData = {
    SEARCH: 'Rechercher...',
    USERMANAGEMENT_MENU_QUICK_ADD: 'Ajout rapide',
    USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW: "Flux d'affaires & CRM",
    USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW_NEW_DEAL: 'Nouveau Contrat',
    USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW_NEW_CONTACT: 'Nouveau Contact',
    USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW_NEW_ACTIVITY: 'Nouvelle Activité',
    USERMANAGEMENT_MENU_FUNDRAISING: 'Collecte de fonds',
    USERMANAGEMENT_MENU_FUNDRAISING_NEW_FUND_OPPORTUNITY: 'Nouvelle opportunité de collecte de fonds',
    USERMANAGEMENT_MENU_FUNDRAISING_NEW_INVESTOR: 'Nouvel investisseur',
    USERMANAGEMENT_MENU_FUNDRAISING_NEW_FUND: 'Nouveau fonds',
    USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING: 'Suivi de portefeuille',
    USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING_NEW_FUND_CASHFLOW: 'Nouveau fonds de cash-flow',
    USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING_NEW_ALERT: 'Nouvelle Alerte',
    USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING_NEW_RECEIVABLE: 'Nouvelle Créance',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES: 'Importer des modèles',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_DEALFLOW: "Flux d'affaires",
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_COMPANIES: 'Entreprises',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_FUNDS: 'Fonds',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_INVESTORS: 'Investisseurs',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_CONTACTS: 'Contacts',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_PORTFOLIO_CASHFLOWS: 'Cash-Flows de portefeuille',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_PORTFOLIO_LOANS: 'Prêts de portefeuille',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_CAP_TABLES: 'Tableaux des plafonds',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_CAPITAL_CALLS: 'Appels de capitaux & Dist',
    USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_NOTICE: 'Notice',
    USERMANAGEMENT_MENU_REPORTING: 'Rapporter',
    USERMANAGEMENT_MENU_REPORTING_DEALS: 'Deals',
    USERMANAGEMENT_MENU_REPORTING_FUNDRAISING: 'Collecte de fonds',
    USERMANAGEMENT_MENU_REPORTING_INVESTMENT_CASHFLOWS: 'Investissement de cash-flows',
    USERMANAGEMENT_MENU_REPORTING_INVESTOR_CASHFLOWS: "Cash-flows de l'investisseur",
    USERMANAGEMENT_MENU_REPORTING_ESG_ACTION_PLANS: "ESG plans d'action",
    USERMANAGEMENT_MENU_REPORTING_VARIOUS_DASHBOARDS: 'Tableau de bord divers',
    USERMANAGEMENT_MENU_REPORTING_FINANCIALS: 'Finances',
    USERMANAGEMENT_MENU_REPORTING_DASHBOARDS_LIST: 'Liste des tableaux de bord',
    USERMANAGEMENT_MENU_REPORTING_MASS_MAILING: 'Envoi des e-mails en masse',
    USERMANAGEMENT_MENU_ADMINISTRATION: 'Administration',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT: 'Gestion des accès',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS: 'Comptes',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS_ERP: 'ERP',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS_INVESTOR_PORTAL: 'Portail des investisseurs',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS_COMPANY_PORTAL: "Portail d'entreprise",
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ROLES: 'Rôles',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ROLES_ROLES_LIST: 'Liste des rôles',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ROLES_USER_ASSIGNMENT: "Affectation d'utilisateur",
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PROFILES: 'Profils',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PROFILES_COMPANY_PROFILE: 'Profil de la société',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PROFILES_USER_PROFILE: "Profil de l'utilisateur",
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_SETTINGS: 'Réglages',
    USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_IP_ADDRESS: "Restrictions d'adresse IP",
    USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS: 'Paramètres',
    USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS_PARAMETERS_LIST: 'Liste des paramètres',
    USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS_FIELDS_VISIBILITY: 'Visibilité des champs',
    USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS_DISPLAY_CONFIGURATION: "CONFIGURATION DE L'AFFICHAGE",

    USERMANAGEMENT_MENU_ADMINISTRATION_PLUGINS: 'Plugins',
    USERMANAGEMENT_MENU_ADMINISTRATION_PLUGINS_OUTLOOK_PLUGIN: 'Outlook Plugin',
    USERMANAGEMENT_MENU_ADMINISTRATION_PLUGINS_AFFINITY_PLUGIN: "Plugin d'affinité",
    USERMANAGEMENT_MENU_ADMINISTRATION_FUND_TEAMS: 'Équipes de fonds',
    USERMANAGEMENT_MENU_ADMINISTRATION_FUND_TEAMS_TEAM_STRUCTURE: "Structure de l'équipe",
    USERMANAGEMENT_MENU_ADMINISTRATION_FUND_TEAMS_TEAM_EMAIL: "Emails de l'équipe",
    USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS: 'Workflow',
    USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS_WORKFLOW_EDITOR: 'Éditeur de Workflow',
    USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS_WORKFLOW_MANAGEMENT_BUILDER: 'Générateur de gestion de Workflow',
    USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS_PROCESS_BUILDER: 'Générateur de processus',
    USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS_CHECKLIST_BUILDER: 'Générateur de liste de contrôle',
    USERMANAGEMENT_MENU_ADMINISTRATION_FORM_BUILDER: 'Form Builder',
    USERMANAGEMENT_MENU_ADMINISTRATION_MAILING_TEMPLATE_LIST: 'Envoi postal',
    USERMANAGEMENT_MENU_ADMINISTRATION_COMPANY_STATUS: 'Status de la société',
    SIDEBAR_CONTACTS: 'Contacts',
    SIDEBAR_PIPELINE: 'Pipeline',
    SIDEBAR_PIPELINE_PER_STATUS: 'Pipeline par statut',
    SIDEBAR_PIPELINE_ALL_DEALS: 'Toutes deals',
    SIDEBAR_PIPELINE_NEW_DEAL: 'Nouveau Deal',
    SIDEBAR_PIPELINE_ACTIVE_DEALS: 'Offres actives',
    SIDEBAR_PIPELINE_DEAD_DEALS: 'Offres mortes',
    SIDEBAR_COMMITTEE: 'Comité',
    SIDEBAR_COMMITTEE_LIST: 'Liste des comités',
    SIDEBAR_COMMITTEE_FOLLOW_UP: 'Suivre',
    SIDEBAR_COMPANIES: 'Entreprises',
    SIDEBAR_PORTFOLIO: 'Portefeuille',
    SIDEBAR_PORTFOLIO_ALL_INVESTMENTS: 'Investissements',
    SIDEBAR_PORTFOLIO_PORTFOLIO_DEALS: 'Deals en Portefeuille',
    SIDEBAR_PORTFOLIO_EXITED_DEALS: 'Deals terminées',
    SIDEBAR_PORTFOLIO_SPV: 'SPV',
    SIDEBAR_PORTFOLIO_WATCHLIST: 'Liste de surveillance',
    SIDEBAR_PORTFOLIO_FINANCIALS: 'Finances',
    SIDEBAR_PORTFOLIO_FINANCIAL_CONFIGURATIONS_LIST: 'Liste des configurations financières',
    SIDEBAR_PORTFOLIO_ESG_ACTION_PLANS: "Plans d'action ESG",
    SIDEBAR_PORTFOLIO_VALUE_CREATION_PLAN: 'Plans de création de valeur',
    SIDEBAR_PORTFOLIO_IMPACT_DATA: "Données d'impact",
    SIDEBAR_PORTFOLIO_DASHBOARD_MINUTES: 'Minutes du Dashboard',
    SIDEBAR_PORTFOLIO_ALERTS: 'Alerts And Reminders',
    SIDEBAR_PORTFOLIO_RECEIVABLES_PAYABLES: 'Créances et dettes',
    SIDEBAR_PORTFOLIO_RECEIVABLES: 'Créances',
    SIDEBAR_PORTFOLIO_FEES: 'Frais',
    SIDEBAR_PORTFOLIO_EXITS_STARTED: 'Sorties démarrées',
    SIDEBAR_PORTFOLIO_IMPACTDATA_COMPARATOR: 'Comparateur ImpactData',
    SIDEBAR_PORTFOLIO_IMPACTDATA_COMPARATOR_CONFIGURATIONS_LIST: "Liste des configurations de données d'impact",
    SIDEBAR_PORTFOLIO_VALUATION: 'Évaluation',
    SIDEBAR_FUNDS: 'Fonds',
    SIDEBAR_FUNDS_ACTIVE_FUND: 'Fonds actif',
    SIDEBAR_FUNDS_PORTFOLIO: 'Portefeuille',
    SIDEBAR_FUNDS_CAPITAL_CALLS: 'Appels de capitaux et Dist',
    SIDEBAR_FUNDS_CASHFLOWS: 'Flux de trésorerie',
    SIDEBAR_FUNDS_LOANS: 'Prêts',
    SIDEBAR_FUNDS_LOANS_LIST: 'Liste des prêts',
    SIDEBAR_FUNDS_LOANS_CONFIG: 'Configuration des prêts',
    SIDEBAR_FUNDS_LOANS_VALUATION: 'Évaluation',
    SIDEBAR_FUNDS_BANK_ACCOUNTS: 'Comptes bancaires',
    SIDEBAR_FUNDS_FUND_DOCUMENTS: 'Documents de fonds',
    SIDEBAR_FUNDRAISING: 'Collecte de fonds',
    SIDEBAR_FUNDRAISING_DASHBOARD: 'Dashboard',
    SIDEBAR_FUNDRAISING_OPPORTUNITIES: 'Opportunités de collecte de fonds',
    SIDEBAR_FUNDRAISING_ACTIVITIES: 'Activités',
    SIDEBAR_FUNDRAISING_EVENTS: 'Événements',
    SIDEBAR_INVESTORS: 'Investisseurs',
    SIDEBAR_INVESTORS_CURRENT: 'Investisseurs actuels',
    SIDEBAR_INVESTORS_PROSPECTOR: 'Investisseurs potentiels',
    SIDEBAR_VEHICLES: 'Véhicules',
    SIDEBAR_CALENDAR: 'Calendrier',
    SIDEBAR_TIME_SHEET: 'Emploi du temps',
    SIDEBAR_TIME_SHEET_TIME_SHEET: 'Emploi du temps',
    SIDEBAR_TIME_SHEET_REPORTING: 'Rapports',
    SIDEBAR_DELIVERABLES: 'Livrables',
    SIDEBAR_DELIVERABLES_TASKS: 'Tâches',
    SIDEBAR_DELIVERABLES_CONFIGURATION: 'Configuration',
    SIDEBAR_DELIVERABLES_CONFIGURATION_CATALOG: 'Catalogue',
    SIDEBAR_DELIVERABLES_CONFIGURATION_TEMPLATE_EDITOR: 'Éditeur de modèles',
    SIDEBAR_DELIVERABLES_CONFIGURATION_DELIVERABLES_SETTINGS: 'Paramètres des livrables',
    SIDEBAR_DELIVERABLES_METRICS: 'Métriques',
    SIDEBAR_DELIVERABLES_MONITORING: 'Surveillance',
    SIDEBAR_DELIVERABLES_DOCUMENTS: 'Documents',
    SIDEBAR_CONTACTS_INVESTORS: 'Investisseurs',
    SIDEBAR_CONTACTS_CONTACT_DEAL_FLOW_COMPANIES: 'Contacter les entreprises de deal flow',
    SIDEBAR_CONTACTS_DEAL_FLOW_COMPANIES: 'Entreprises de flux de transactions',
    SIDEBAR_CONTACTS_PROSPECTS: 'Perspectives',
    SIDEBAR_CONTACTS_PORTFOLIO_COMPANIES: 'Sociétés du portefeuille',
    SIDEBAR_CONTACTS_ACTIVITIES: 'Activités',
    SIDEBAR_CONTACTS_OTHER_COMPANY: 'Autre entreprise',
    SIDEBAR_CONTACTS_OTHER_STAKEHOLDER: 'Autre partie prenante',
    SIDEBAR_CHAT: 'Discussions',
    SIDEBAR_MISSIONS: 'Missions',
    SIDEBAR_MISSIONS_REQUEST: 'Demandes des Missions',
    NAVBAR_PROFILE: 'Profil',
    NAVBAR_TASKS: 'Tâches',
    NAVBAR_IMPORT_TASKS: "Tâches d'importation",
    NAVBAR_MESSAGES: 'Messages',
    NAVBAR_ALERTS: 'Alerts et Rappels',

    NAVBAR_CALENDAR: 'Calendrier',
    NAVBAR_LOGOUT: 'Se déconnecter',
    ADD_MEMBER_CHAT: 'Vous avez été ajouté à une conversation de groupe.',
    MESSAGE_REACTION: ' a réagi a ton message.',
    DELETED_MEMBER_CHAT: "Vous avez été supprimé d'une conversation de groupe.",
    LEFT_MEMBER_CHAT: ' a quitté une conversation de groupe.',
    NEW_MEMBER_CHAT: ' a ajouté un membre à une conversation de groupe.',
    DELETE_MEMBER_CHAT: " a retiré un membre  d'uune conversation de groupe.",
    MEMBERSHIP: 'Adhésion',
    SIDEBAR_GRANTS: 'Primes',
    SIDEBAR_GRANTS_LIST: 'Liste des Primes',
    SIDEBAR_GRANTS_STATUS: 'Statut des Primes',
    SIDEBAR_GRANTS_PROJECT: 'Projets',
    GRANT_STATUS: 'Statut des primes',
    GRANTS: 'Primes',
    PROJECTS: 'Projets',
    GRANTS_IMPORT_HISTORY: 'Historique de consommation des données',
    SIDEBAR_GRANTS_COMPANY_LIST: 'Liste des entreprises de catégorie prime',
  };
  static FR_MCP_HOME_componentName = {
    VALUE_CREATION_PLAN: 'Plans de création de valeur',
    SEND_EMAIL: 'Envoyer un E-mail',
    ADD_RELATION: 'Ajouter Relation',
    CURRENT_INVESTORS: 'Investisseurs Actuels',
    VEHICLES: 'Vehicules',
    INVESTORS_PROSPECTOR: 'Investisseurs Potentiels',
    DEAL_DETAILS: 'Details Deal',
    FUNDS: 'Fonds',
    INVESTOR: 'Investisseur',
    INVESTORS: 'Investisseurs',
    CALENDAR: 'Calendrier',
    PARAMETERS: 'Paramètres',
    ACTIVITIES: 'Activités',
    COMPANY_PORTAL: 'Gestion de portail d’entreprise',
    NEW_COMPANY_AND_DEAL: "Ajout d'un nouveau deal",
    PORTFOLIO: 'Portefeuille',
    CAPITAL_CALLS_AND_DISTRIBUTIONS: 'Appels de Capital et Distributions',
    DEAD_DEALS: 'Deals Finis',
    VALUATION: 'Évaluations',
    TASKS: 'Tasks',
    IMPORT_TASKS: "Tâches d'importation",
    ESG_ACTION_PLANS: 'ESG Action Plans',
    IMPACT_DATA: "Données d'Impact",
    RECEIVABLES_AND_PAYABLES: 'Créances et Dettes',
    RECEIVABLES: 'Créances',
    ALL_DOCUMENTS: 'Tous les documents',
    ADD_CONTACT: 'Ajouter Contact',
    EDIT_CONTACT: 'Modifier Contact',
    FEES: 'Frais',
    FUNDRAISING_EVENT: 'Collecte de Fonds',
    WATCH_LIST: 'Liste de Surveillance',
    CONFIGURATIONS_LIST: 'Liste des Configurations',
    DASHBOARD_MINUTES: 'Minutes du Dashboard',
    COMPANIES: 'Entreprises',
    COMPANY_PROFILE: "Profile de l'Entreprise",
    USER_PROFILE: "Profile d'Utilisateur",
    DELIVERABLE_TASKS: 'Tâches Livrables',
    METRICS: 'Metriques',
    METRICS_MONITORING: 'Suivi des Metriques ',
    OTHER_TEAM: 'Autre Équipe',
    LOANS: 'Prêts',
    BANK_ACCOUNT: 'Bank Account',
    FUND_TEAM: 'Équipe du Fond',
    DEAL_SNAPSHOTS_BY_STATUS: 'Deals Instantanés Par Statut',
    DEAL_FLOW_COMPANIES: 'Les Entreprises De Deal Flow',
    'PORTFOLIO COMPANIES': 'Sociétés de Portefeuille',
    OTHER_COMPANY: 'Autre Compagnie',
    OTHER_STAKEHOLDER: 'Autre Intervenant',
    USERS: 'Utilisateurs',
    ROLES: 'Rôles',
    USER_ROLE: "Rôle d'Utilisateur",
    INVESTOR_PORTAL_MANAGEMENT: 'Gestion de Portail Investisseurs',
    COMPANY_PORTAL_MANAGEMENT: 'Gestion de portail d’entreprise',
    ADD_ACTION: 'Ajouter Action',
    ADD_ACTIVITY: 'Ajouter Activité',
    ADD_OTHER_COMPANY: 'Ajouter Autre Compagnie',
    EDIT_ACTION: 'Modifier Action',
    EDIT_ACTIVITY: 'Modifier Activité',
    ADD_COINVESTOR: 'Ajouter Co-Investisseur',
    ADD_DOCUMENT: 'Ajouter Document',
    NEW_CONTACT: 'Nouveau Contact',
    ADD_AFFILIATES: 'Ajouter des sociétés affiliées',
    ADD_USER_PROFILE: 'Ajouter un profil d’utilisateur',
    ADD_COMPANY_PROFILE: 'Ajouter un Profil d’Entreprise',
    ADD_CAPTABLE_INFO: 'Ajouter des informations sur CapTable',
    EDIT_CAPTABLE_NAME: 'Modifier le nom de CapTable',
    ADD_OPERATIONS: 'Ajouter des operations',
    ADD_SHAREHOLDER: 'Ajouter un Actionnaire',
    EDIT_DOCUMENT: 'Modifier Document',
    EDIT_COINVESTOR: 'Modifier Co-Investisseur',
    ADD_AFFILIATE: 'Ajouter une sociétés affiliée',
    EDIT_AFFILIATE: 'Modifier Sociétés Affiliée',
    ADD_COMPANY: 'Ajouter Entreprise',
    ADD_RECEIVABLE: 'Ajouter Créance/Dette',
    ADD_FINANCIAL: 'Ajouter des Renseignements financiers',
    ADD_NEW_METRIC: 'Ajouter  Nouvelle Métrique',
    ADD_METRIC: 'Ajouter Métrique',
    EDIT_METRIC: 'Modifier Métrique',
    ADD_INCIDENT_ACCIDENT: 'Ajouter des incidents | accidents',
    EDIT_INCIDENT: 'Modifier Incident',
    ADD_VISIT_HISTORY: 'Ajouter Historique de Visite',
    EDIT_VISIT_HISTORY: 'Modifier Historique de Visite',
    ADD_ENHANCEMENT: 'Ajouter Amélioration',
    EDIT_ENHANCEMENT: 'Modifier Amélioration',
    ADD_RISK_RATING: 'Ajouter une cote de risque',
    EDIT_RISK_RATING: 'Modifier la cote de risque',
    ADD_CERTIFICATION: 'Ajouter Certification',
    EDIT_CERTIFICATION: 'Modifier Certification',
    ADD_SITE: 'Ajouter Site',
    EDIT_SITE: 'Modifier Site',
    ADD_ACTION_PLAN: "Ajouter Plan d'Action",
    EDIT_ACTION_PLAN: "Modifier Plan d'Action",
    ADD_ROLE: 'Ajouter Rôle',
    ADD_ROLES: 'Ajouter Rôles',
    ADD_CATEGORY: 'Ajouter Catégorie',
    ADD_FUND: 'Ajouter Fond',
    NEW_FUND: 'Nouveau Fund',
    ADD_NEW_CAPIAL: 'Ajouter un nouveau Appel de CapitaL et Distribution',
    EDIT_CAPIAL: 'Modifier Appel de CapitaL et Distribution',
    ADD_NEW_VALUATION: 'Ajouter nouvelle évaluation',
    ADD_VALUATION: 'Ajouter évaluation',
    EDIT_VALUATION: 'Modifier évaluation',
    CASHFLOW_LIST: 'Liste des flux de trésorerie',
    EXIT_TERMS: 'Conditions de Sortie',
    VALUATION_LIST: 'Liste des évaluations',
    ADD_FUND_CASHFLOW: 'Ajouter un flux de trésorerie au fonds',
    EDIT_FUND_CASHFLOW: 'Modifier le flux de trésorerie du fonds',
    ADD_CASHFLOW: 'Ajouter un flux de trésorerie',
    NO_CASHFLOW_FOUND: 'Aucun Flux de Trésorerie Trouvé',
    NO_EXIT_TERMS_FOUND: 'Aucun Conditions de Sortie Trouvé',
    NO_VALUATION_FOUND: 'Aucun Évaluation Trouvé',
    ADD_FUNDRAISING: 'Ajouter une Opportunité de Collecte de Fonds',
    ADD_FUND_MEETING: 'Ajouter une Réunion de Fonds',
    EDIT_FUND_MEETING: 'Modifier Réunion de Fonds',
    ADD_NOTICE: 'Ajouter un Avis',
    EDIT_NOTICE: 'Modifier Avis',
    NOTICE: 'Avis',
    DOWNLOAD_NOTICE: 'Télécharger Avis',
    NOTICE_PDF: 'Avis PDF',
    NOTICE_REPORT_CONFIGURATION: "Configuration du Rapport d'Avis",
    NOTICE_REPORT: "Configuration du Rapport d'Avis",
    ADD_DRAWDOWN_DISTRIBUTION: 'Ajouter Prélèvement/Distribution',
    EDIT: 'Modifier',
    ADD: 'Ajouter',
    CONFIGURATION_PER_YEAR: 'Configuration par An',
    ADD_STAKEHOLDER: 'Ajouter un  Intervenant',
    EDIT_STAKEHOLDER: "Modifier l'intervenant",
    ADD_COMPANY_DEAL: 'Ajouter Deal & entreprise',
    ADD_COMPANY_INVESTOR: 'Ajouter investisseur & entreprise',
    ADD_FOLLOW_ON_DEAL: 'AJouter Follow-On Deal',
    ADD_INDICATOR: 'Ajouter un indicateur',
    OVERVIEW_INDICATOR: 'Aperçu Indicateurs',
    ADD_MEETING: 'Ajouter une réunion',
    EDIT_MEETING: 'Modifier réunion',
    ADD_LOAN: 'Ajouter Prêt',
    EDIT_LOAN: 'Modifier Prêt',
    ADD_SECTION_NAME: 'Ajouter Nom Section',
    EDIT_SECTION_NAME: 'Modifier Nom Section',
    ADD_SUB_SECTION_NAME: 'Ajouter Nom  Sous-Section',
    ADD_NEW_TEMPLATE: 'Ajouter Nouveau Modèle',
    EDIT_NEW_TEMPLATE: 'Modifier Modèle',
    CLONE_TEMPLATE: 'Cloner Modèle',
    ADD_FEES: 'Ajouter Frais',
    EDIT_FEES: 'Modifier Frais',
    ADD_COMMITTEE: 'Ajouter un Comité',
    ADD_FEES_HISTORY: "Ajouter l'historique des frais",
    FINANCIALS_COMPARATOR: 'Comparateur financier',
    IMPACT_DATA_COMPARATOR: "Comparateur de Données d'Impact",
    ADD_NEW_COLUMN: 'Ajouter une nouvelle colonne',
    ADD_IMPACT: 'Ajouter Impact',
    ADD_CLASSIC_IMPACT: 'Ajouter Impact Classique',
    EDIT_CLASSIC_IMPACT: 'Modifier Impact Classique',
    EDIT_IMPACT_ACCIDENT: "Modifier Accident d'Impact",
    ADD_IMPACT_ACCIDENT: "Ajouter Accident d'Impact",
    EDIT_IMPACT_INDICATOR: "Modifier Indicateur d'Impact",
    ADD_IMPACT_INDICATOR: "Ajouter Indicateur d'Impact",
    FINANCIAL_CONFIGURATION_LIST: 'Liste de Configuration Financière',
    IMPACT_DATA_CONFIGURATION_LIST: "Liste de Configuration des Données d'Impact",
    EDIT_ROLE: 'Modifier Rôle',
    EDIT_USER: 'Modifier User',
    ADD_USER: 'Ajouter Utilisateur',
    USER_LOG: "Journal de l'utilisateur",
    ADD_USER_PORTAL: 'Ajouter la gestion du portail des investisseurs',
    EDIT_USER_PORTAL: 'Editer la gestion du portail des investisseurs',
    EDIT_COMPANY_PROFILE: "Modifier le Profil de l'Entreprise",
    EDIT_USER_PROFILE: "Modifier le Profil de l'Utilisateur",
    ADD_COMPANY_PORTAL_MANAGEMENT: "Ajouter la Gestion du Portail de l'Entreprise",
    EDIT_COMPANY_PORTAL_MANAGEMENT: "Modifier la gestion du portail de l'entreprise",
    ADD_TEAM_GROUP: "Ajouter un groupe d'équipe",
    EDIT_TEAM_LABEL: "Modifier Label de l'équipe",
    ADD_TEAM: 'Ajouter une équipe',
    EDIT_TEAM: "Modifier L'équipe",
    ADD_WORKFLOW_DEFINITION: 'Ajouter une définition de Workflow',
    ADD_CUSTOM_WORKFLOW: 'Ajouter un nouveau Workflow personnalisé',
    ADD_STATUS: 'Ajouter un Statut',
    SELECT_CHECKLIST: 'Choisir liste de contrôle',
    ADD_CHECKLIST: 'Ajouter une liste de Contrôle',
    SELECTED_CHECKLIST: 'Liste de contrôle sélectionnée: ',
    ADD_PROCESS: 'Ajouter un Processus',
    PLANNED_PROCESS: 'Processus Planifié',
    ADD_TASK: 'Ajouter Tâche',
    EDIT_TASK: 'Modifier Tâche',
    ALERTS: 'Alertes et et rappels',
    EDIT_OTHER_COMPANY: 'Modifier Autre Société',
    ADD_FUNDRAISING_EVENT: 'Ajouter un événement de collecte de fonds',
    EDIT_FUNDRAISING_EVENT: "Editer l'événement de collecte de fonds",
    SHOW_INVESTOR_AND_CONTACT: 'Afficher les tableaux des Investisseurs & Contacts',
    INVESTORS_CONTACTS_LIST: 'Liste des Investisseurs & Contacts ',
    ADD_EVENT: 'Ajouter Événement ',
    ADD_FUNDRAISING_ACTIVITY: 'Ajouter Activité de Collecte de Fonds',
    EDIT_FUNDRAISING_ACTIVITY: "Modifier l'Activité de Collecte de Fonds",
    FUNDRAISING: 'Collecte de Fonds',
    MEMBERSHIP: 'Adhésion',
    CHAT: 'Discussions',
    ADD_MISSION_REQUEST: 'Ajouter une demande',
    SIDEBAR_GRANTS_HISTORY_IMPORT: 'Historique de consommation des données',
    SIDEBAR_GRANTS_COMPANY_LIST: 'Liste des entreprises de type prime',
    CHECKLIST_BUILDER: 'Générateur de liste de contrôle',
    COMPANY_STATUS: 'Status de la société',
  };
  @ViewChild('component', { read: ViewContainerRef, static: true })
  component: ViewContainerRef;
  @ViewChild('menu', { read: ViewContainerRef, static: true }) menu: MenubarSub;
  @ViewChild(DashboardsListComponent)
  dashboardListComponent: DashboardsListComponent;
  filter: Subject<any> = new Subject<any>();
  itemSplit: MenuItem[];
  items: MenuItem[];
  profileItems: MenuItem[];
  sideBarItems: MenuItem[];
  selectedDesktop: any = {};
  initialSuggestions: any[] = [''];
  filteredContacts: any[] = [''];
  filteredInvestors: any[] = [''];
  filteredFunds: any[] = [''];
  filteredFundRaisings: any[] = [''];
  filteredDeals: any[] = [''];
  filteredOtherCompanies: any[] = [''];
  filteredSPV: any[] = [''];
  filteredCompanies: any[] = [''];
  user: UserManagement = new UserManagement();
  text: string;
  login: string;
  notifSize: number = 0;
  alertSize: number = 0;
  msgSize: number = 0;
  chatMessagesSize: number = 0;
  chatMentionsSize: number = 0;
  answersForum: number = 0;
  list: any[] = [];
  word: string = '';
  userManagementMenu: MenuItem[];
  reportingMenuItems: MenuItem[];
  @ViewChild('reportingMenu', { static: true }) reportingMenu: OverlayPanel;
  tasksNumber: number = 0;
  msgNumber: number = 0;
  alertNotificationsCount: number = 0;
  importByType: Map<string, any> = new Map();
  notificationSubscription: Subscription;
  processLabel: string;
  blockedSpinner: boolean = false;
  prospectLabel: string = 'Prospects';
  committeeOperations: any[] = [];
  isFullScreen: boolean = false;
  translationData: any;
  componentName: any;
  currentUser: any;
  currentMember: any;
  countUnreadConversations: number;
  visibility: any = this.questConfigService.visiblityData;
  visibilityData: any;
  quickAddDisplay: boolean = false;
  administrationDisplay: boolean = false;
  sideMenuItems: MenuItem[];
  showDesktopList: boolean = false;
  notificationMenuItems: MenuItem[];
  notificationMenuItemsBar: MenuItem[];
  searchableEntities: CustomSearchEntityEnum[] = Object.values(CustomSearchEntityEnum);
  version: string = '';
  collapsedSideBar: boolean = false;
  private countTask: Subscription;
  private countMsg: Subscription;
  private countChatMessages: Subscription;
  metricsCategoriesList = [];
  metricsSubMenuSideBar = [];
  constructor(
    @Inject(DOCUMENT) private document: Document,
    private windowService: WindowService,
    private fundRaisingOpportunityService: FundRaisingOpportunityService,
    private searchService: SearchService,
    private pipelineService: PipelineService,
    private globalMessageService: GlobalMessageService,
    private pushNotificationService: PushNotificationService,
    private permissionService: PermissionService,
    private notificationService: NotificationService,
    private windowConfigService: WindowConfigService,
    private router: Router,
    private moduleLoadService: ModuleLoadService,
    private taskService: TasksService,
    private templateImportService: ImportTemplateService,
    private dashboardLayoutService: DashboardLayoutService,
    private parametersService: ParametersService,
    public featureToggleService: FeatureToggleService,
    private otherCompanyService: OtherCompanyService,
    private committeService: CommitteeService,
    public roleService: RolesService,
    private overviewService: DealCompanyOverviewService,
    private confirmationDialogService: ConfirmationDialogService,
    private fullScreenService: FullScreenUtilsService,
    private translate: TranslateService,
    private reportingEventService: ReportingEventsService,
    private displayConfigService: DisplayConfigService,
    private spvService: SpvService,
    private companyService: CompanyService,
    private cashflowsService: InvestmentCashflowsService,
    private dialogService: DialogService,
    private conversationService: ConversationService,
    private imgUtilsService: ImgUtilsService,
    private parameterStorageService: ParameterStorageService,
    public darkModeService: DarkModeService,
    private http: HttpClient,
    private questConfigService: QuestConfigService,
    private versionService: VersionService,
    private userService: UsersService,
    private templateService: TemplateService,
    private screenLockService: ScreenLockService,
    private route: ActivatedRoute,
    private metricInstanceService: MetricInstanceService,
  ) {}

  static getTemplateVersion(relatedTo: string) {
    if (relatedTo == 'CapTables') {
      return 'xlsx';
    }
    return 'xls';
  }

  ngAfterViewInit() {
    autoDisplayMenuItems();
    this.darkModeService.init();
  }

  ngOnInit() {
    this.translationData = this.translate.instant('HOME');
    this.componentName = this.translate.instant('COMPONENT_NAME');
    this.visibilityData = this.visibility;
    this.versionService.getVersion().subscribe((res) => (this.version = res['version']));

    this.fullScreenService.isFullScreen.subscribe((isFullScreen) => {
      if (isFullScreen) {
        this.isFullScreen = true;
      } else {
        this.isFullScreen = false;
      }
    });

    this.menu.autoDisplay = true;
    this.initCommitteeOperations();
    this.initUnseenTasks();
    this.initUnseenMsg();
    this.initUnseenChatMessage();
    this.initPushNotification();
    this.initParameters();
    this.preLoadMetricsCategories();
    this.filter
      .pipe(
        debounceTime(500),
        map((event: Event) => (<HTMLInputElement>event.target).value),
        distinctUntilChanged(),
        switchMap((event) => this.searchService.getGlobalSearchResults(event, true)),
      )
      .subscribe((searchResult) => {
        this.initialSuggestions = [];
        this.filteredContacts = [];
        this.filteredInvestors = [];
        this.filteredFunds = [];
        this.filteredFundRaisings = [];
        this.filteredDeals = [];
        this.filteredOtherCompanies = [];
        this.filteredSPV = [];
        this.filteredCompanies = [];
        this.initialSuggestions.push('');

        !isNil(searchResult.CONTACT) && searchResult.CONTACT.length != 0
          ? (this.filteredContacts = searchResult.CONTACT)
          : (this.filteredContacts = []);

        !isNil(searchResult.DEAL) && searchResult.DEAL.length != 0
          ? searchResult.DEAL.map((deal) => {
              deal.type = 'DEAL';
              this.filteredDeals.push(deal);
            })
          : (this.filteredDeals = []);

        !isNil(searchResult.INVESTOR) && searchResult.INVESTOR.length != 0
          ? (this.filteredInvestors = searchResult.INVESTOR)
          : (this.filteredInvestors = []);

        !isNil(searchResult.FUND) && searchResult.FUND.length != 0
          ? (this.filteredFunds = searchResult.FUND)
          : (this.filteredFunds = []);

        !isNil(searchResult.FUNDRAISING) && searchResult.FUNDRAISING.length != 0
          ? (this.filteredFundRaisings = searchResult.FUNDRAISING)
          : (this.filteredFundRaisings = []);

        !isNil(searchResult.OTHER_COMPANY) && searchResult.OTHER_COMPANY.length != 0
          ? (this.filteredOtherCompanies = searchResult.OTHER_COMPANY)
          : (this.filteredOtherCompanies = []);

        !isNil(searchResult.SPV) && searchResult.SPV.length != 0
          ? (this.filteredSPV = searchResult.SPV)
          : (this.filteredSPV = []);

        !isNil(searchResult.COMPANY) && searchResult.COMPANY.length != 0
          ? (this.filteredCompanies = searchResult.COMPANY)
          : (this.filteredCompanies = []);
      });
    this.processLabel = this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOW_PROCESS_BUILDER;
    this.openMaximizedDealSnapshots();
    if (!isNil(sessionStorage.getItem('redirectUrl')) && !isNil(sessionStorage.getItem('dealId'))) {
      this.router.navigate([sessionStorage.getItem('redirectUrl')], {
        queryParams: { id: sessionStorage.getItem('dealId') },
      });
      sessionStorage.clear();
    }
    this.tasksNumber = this.notificationService.tasksSize;
    this.notifSize = this.notificationService.size;
    this.msgSize = this.notificationService.msgSize;
    this.chatMessagesSize = this.notificationService.chatMessageSize;
    this.alertSize = this.notificationService.alertNotificationsSize;
    // this.list = this.notificationService.notificationList;
    this.itemSplit = [
      {
        label: this.translationData.NAVBAR_PROFILE,
        visible: this.visibilityData.HOME.NAVBAR_PROFILE,
        command: (event) => {
          this.show('profile');
        },
      },
      {
        label: this.translationData.NAVBAR_TASKS,
        visible: this.visibilityData.HOME.NAVBAR_TASKS,

        command: (event) => {
          this.show('tasks');
        },
      },
      {
        label: this.translationData.NAVBAR_IMPORT_TASKS,
        visible: this.visibilityData.HOME.NAVBAR_IMPORT_TASKS,
        command: (event) => {
          this.show('importTasks');
        },
      },
      {
        label: this.translationData.NAVBAR_MESSAGES,
        visible: this.visibilityData.HOME.NAVBAR_MESSAGES,

        command: (event) => {
          this.show('messages');
        },
      },
      {
        label: this.translationData.NAVBAR_CALENDAR,
        visible: this.visibilityData.HOME.NAVBAR_CALENDAR,

        command: (event) => {
          this.show('calendar');
        },
      },
      {
        label: 'Switch Mode',
        command: (event) => {
          this.show(this.darkModeService.toggleDarkMode());
        },
      },
      {
        label: this.translationData.NAVBAR_LOGOUT,
        visible: this.visibilityData.HOME.NAVBAR_LOGOUT,

        command: (event) => {
          this.logout();
        },
      },
    ];
    this.profileItems = [
      {
        label: this.constructConnectedUserFullName(),
        items: this.itemSplit,
      },
    ];

    this.notificationMenuItems = [
      {
        label: this.translationData.NAVBAR_TASKS,
        visible: this.visibilityData.HOME.NAVBAR_TASKS,
        command: (event) => {
          this.show('tasks');
        },
        icon: 'fa fa-calendar',
      },
      {
        label: this.translationData.NAVBAR_MESSAGES,
        visible: this.visibilityData.HOME.NAVBAR_MESSAGES,
        command: (event) => {
          this.show('messages');
        },
        icon: 'fas fa-envelope',
      },
      {
        label: this.translationData.NAVBAR_ALERTS,
        visible: this.visibilityData.HOME.NAVBAR_ALERTS,
        command: (event) => {
          this.show('Alerts_menu');
        },
        icon: 'fas fa-flag',
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_REPORTING,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING,
        command: (event) => {
          this.reportingMenu.toggle(event);
        },
        icon: 'fas fa-flag',
      },
    ];

    /////

    this.notificationMenuItemsBar = [
      {
        label: '',
        icon: 'pi pi-th-large',
        items: [
          {
            label: `${this.translationData.NAVBAR_TASKS} ${
              this.tasksNumber > 0 ? `<span class="menu-item-badge">${this.tasksNumber}</span>` : ''
            }`,

            visible: this.visibilityData.HOME.NAVBAR_TASKS,
            command: (event) => {
              this.show('tasks');
            },
            icon: 'fa fa-calendar',
            escape: false,
          },
          {
            label: this.translationData.NAVBAR_MESSAGES,
            visible: this.visibilityData.HOME.NAVBAR_MESSAGES,
            command: (event) => {
              this.show('messages');
            },
            icon: 'fas fa-envelope',
          },
          {
            label: this.translationData.NAVBAR_ALERTS,
            visible: this.visibilityData.HOME.NAVBAR_ALERTS,
            command: (event) => {
              this.show('Alerts_menu');
            },
            icon: 'fas fa-flag',
            escape: false, // Allow HTML in the label
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_REPORTING,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING,
            icon: 'pi pi-chart-bar',
            items: [
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_DEALS,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_DEALS,
                command: (event) => {
                  this.show('deals reporting');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_FUNDRAISING,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_FUNDRAISING,
                command: (event) => {
                  this.show('fund raising reporting');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_INVESTMENT_CASHFLOWS,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_INVESTMENT_CASHFLOWS,
                command: (event) => {
                  this.show('investment cashflows reporting');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_INVESTOR_CASHFLOWS,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_INVESTOR_CASHFLOWS,

                command: (event) => {
                  this.show('investor cashflows reporting');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_ESG_ACTION_PLANS,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_ESG_ACTION_PLANS,
                command: (event) => {
                  this.show('ESGActionPlan reporting');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_VARIOUS_DASHBOARDS,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_VARIOUS_DASHBOARDS,

                command: (event) => {
                  this.show('various dashboards');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_FINANCIALS,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_FINANCIALS,
                command: (event) => {
                  this.show('financials reporting');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_DASHBOARDS_LIST,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_DASHBOARDS_LIST,
                command: (event) => {
                  this.show('dashboard');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_MASS_MAILING,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_MASS_MAILING,

                command: (event) => {
                  this.show('mass mailing reporting');
                },
              },
            ],
          },
          {
            label: this.componentName.DASHBOARD,
            visible: this.visibilityData.COMPONENT_NAME.DASHBOARD,
            command: (event) => {
              this.show('power_BI');
            },
            icon: 'fas fa-chart-line',
          },
        ],
      },
    ];

    this.reportingMenuItems = [
      {
        label: this.translationData.USERMANAGEMENT_MENU_REPORTING_DEALS,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_DEALS,
        command: (event) => {
          this.show('deals reporting');
        },
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_REPORTING_FUNDRAISING,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_FUNDRAISING,
        command: (event) => {
          this.show('fund raising reporting');
        },
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_REPORTING_INVESTMENT_CASHFLOWS,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_INVESTMENT_CASHFLOWS,

        command: (event) => {
          this.show('investment cashflows reporting');
        },
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_REPORTING_INVESTOR_CASHFLOWS,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_INVESTOR_CASHFLOWS,
        command: (event) => {
          this.show('investor cashflows reporting');
        },
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_REPORTING_ESG_ACTION_PLANS,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_ESG_ACTION_PLANS,

        command: (event) => {
          this.show('ESGActionPlan reporting');
        },
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_REPORTING_VARIOUS_DASHBOARDS,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_VARIOUS_DASHBOARDS,
        command: (event) => {
          this.show('various dashboards');
        },
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_REPORTING_FINANCIALS,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_FINANCIALS,
        command: (event) => {
          this.show('financials reporting');
        },
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_REPORTING_DASHBOARDS_LIST,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_DASHBOARDS_LIST,
        command: (event) => {
          this.show('dashboard');
        },
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_REPORTING_MASS_MAILING,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_MASS_MAILING,

        command: (event) => {
          this.show('mass mailing reporting');
        },
      },
    ];
    ////

    this.userManagementMenu = [
      {
        label: this.translationData.USERMANAGEMENT_MENU_REPORTING,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING,
        items: [
          {
            label: this.translationData.USERMANAGEMENT_MENU_REPORTING_DEALS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_DEALS,
            command: (event) => {
              this.show('deals reporting');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_REPORTING_FUNDRAISING,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_FUNDRAISING,
            command: (event) => {
              this.show('fund raising reporting');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_REPORTING_INVESTMENT_CASHFLOWS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_INVESTMENT_CASHFLOWS,

            command: (event) => {
              this.show('investment cashflows reporting');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_REPORTING_INVESTOR_CASHFLOWS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_INVESTOR_CASHFLOWS,
            command: (event) => {
              this.show('investor cashflows reporting');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_REPORTING_ESG_ACTION_PLANS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_ESG_ACTION_PLANS,

            command: (event) => {
              this.show('ESGActionPlan reporting');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_REPORTING_VARIOUS_DASHBOARDS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_VARIOUS_DASHBOARDS,
            command: (event) => {
              this.show('various dashboards');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_REPORTING_FINANCIALS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_FINANCIALS,
            command: (event) => {
              this.show('financials reporting');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_REPORTING_DASHBOARDS_LIST,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_DASHBOARDS_LIST,
            command: (event) => {
              this.show('dashboard');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_REPORTING_MASS_MAILING,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_MASS_MAILING,

            command: (event) => {
              this.show('mass mailing reporting');
            },
          },
        ],
      },
    ];

    this.prospectLabel = this.translationData.SIDEBAR_CONTACTS_PROSPECTS;

    this.sideBarItems = [
      {
        label: this.translationData.SIDEBAR_CONTACTS,
        icon: 'crm-icon',
        visible: this.hasPermission('showContactModule') && this.visibilityData.HOME.SIDEBAR_CONTACTS,
        items: this.getContactItems(),
      },
      {
        label: this.translationData.SIDEBAR_PIPELINE,
        icon: 'Pipeline',
        visible: this.hasPermission('showPipelineModule') && this.visibilityData.HOME.SIDEBAR_PIPELINE,
        items: [
          {
            label: 'Pipeline',
            styleClass: 'sub-menu-header',
          },
          {
            label: this.translationData.SIDEBAR_PIPELINE_ALL_DEALS,
            command: (event) => {
              this.show('All deals');
            },
          },
          {
            label: this.translationData.SIDEBAR_PIPELINE_PER_STATUS,
            visible: this.visibilityData.HOME.SIDEBAR_PIPELINE_PER_STATUS,
            command: (event) => {
              this.show('Deal Snapshots');
            },
          },

          {
            visible: this.hasPermission('addDeal') && this.visibilityData.HOME.SIDEBAR_PIPELINE_NEW_DEAL,
            label: this.translationData.SIDEBAR_PIPELINE_NEW_DEAL,
            command: (event) => {
              this.show('New Deal');
            },
          },
          // {
          //   label: 'Active Deals',
          //   command: (event) => { this.show('Active deals') },
          // },
          // {
          //   label: 'Dead Deals',
          //   command: (event) => { this.show('Dead deals') }
          // }
          {
            label: this.translationData.SIDEBAR_PIPELINE_ACTIVE_DEALS,
            visible: this.visibilityData.HOME.SIDEBAR_PIPELINE_ACTIVE_DEALS,
            command: (event) => {
              this.show('Active deals');
            },
          },
          {
            label: this.translationData.SIDEBAR_PIPELINE_DEAD_DEALS,
            visible: this.visibilityData.HOME.SIDEBAR_PIPELINE_DEAD_DEALS,
            command: (event) => {
              this.show('Dead deals');
            },
          },

          {
            label: this.translationData.SIDEBAR_HOME_PIPELINE,
            visible: this.featureToggleService.isVisible('HOME.SIDEBAR_HOME_PIPELINE'),
            command: (event) => {
              this.show('Task Opportunity History');
            },
          },
        ],
      },
      {
        label: this.translationData.SIDEBAR_COMMITTEE,
        visible: this.visibilityData.HOME.SIDEBAR_COMMITTEE && this.hasPermission('showCommitteeModule'),
        icon: 'committee-icon',
        items: [
          {
            label: this.translationData.SIDEBAR_COMMITTEE_LIST,
            visible: this.visibilityData.HOME.SIDEBAR_COMMITTEE_LIST,
            command: (event) => {
              this.show('committee-list');
            },
          },
          {
            label: this.translationData.SIDEBAR_COMMITTEE_FOLLOW_UP,
            visible: this.visibilityData.HOME.SIDEBAR_COMMITTEE_FOLLOW_UP,
            command: (event) => {
              this.show('committee-followUp-topic');
            },
          },
        ],
      },

      {
        label: this.translationData.SIDEBAR_COMPANIES,
        visible: this.visibilityData.HOME.SIDEBAR_COMPANIES && this.hasPermission('showCompanyModule'),
        icon: 'company-icon',
        items: [
          {
            label: 'Companies',
            styleClass: 'sub-menu-header',
          },
          {
            label: this.translationData.SIDEBAR_ENTREPRISES,
            command: (event) => {
              this.show('Companies');
            },
          },
          {
            label: this.translationData.SIDEBAR_COMPANIES_DEAL,
            visible: this.visibilityData.HOME.SIDEBAR_COMPANIES_DEAL,
            command: (event) => {
              this.show('deal-company-list');
            },
            items: [
              {
                label: this.translationData.SIDEBAR_DEAL_INVESTMENT_FUND_COMPANIES,
                visible: this.visibilityData.HOME.SIDEBAR_DEAL_INVESTMENT_FUND_COMPANIES,
                command: (event) => {
                  this.show('deal-investment-fund-company-list');
                },
              },
              {
                label: this.translationData.SIDEBAR_DEAL_MANAGEMENT_COMPANIES,
                visible: this.visibilityData.HOME.SIDEBAR_DEAL_MANAGEMENT_COMPANIES,
                command: (event) => {
                  this.show('deal-management-company-list');
                },
              },
              {
                label: this.translationData.SIDEBAR_DEAL_DIRECT_INVESTMENT_COMPANIES,
                visible: this.visibilityData.HOME.SIDEBAR_DEAL_DIRECT_INVESTMENT_COMPANIES,
                command: (event) => {
                  this.show('deal-direct-investment-company-list');
                },
              },
            ],
          },
          {
            label: this.translationData.SIDEBAR_COMPANIES_INVESTOR,
            visible: this.visibilityData.HOME.SIDEBAR_COMPANIES_INVESTOR,
            command: (event) => {
              this.show('investor-company-list');
            },
          },
          {
            label: 'Prime',
            command: (event) => {
              this.show('prime-company-list');
            },
            visible: this.featureToggleService.isApplicable('GRANTS_ACTIVE.YES'),
          },
          {
            label: this.translationData.SIDEBAR_COMPANIES_OTHER,
            visible: this.visibilityData.HOME.SIDEBAR_COMPANIES_OTHER,
            command: (event) => {
              this.show('other-company-list');
            },
          },
        ],
      },
      {
        label: this.translationData.SIDEBAR_PORTFOLIO,
        icon: 'portfolio-icon',
        visible: this.hasPermission('showPortfolioModule') && this.visibilityData.HOME.SIDEBAR_PORTFOLIO,
        items: [
          {
            label: 'Portfolio',
            styleClass: 'sub-menu-header',
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_ALL_INVESTMENTS,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_ALL_INVESTMENTS,
            command: (event) => {
              this.show('Portfolio');
            },
            items: [
              {
                label: this.translationData.SIDEBAR_PORTFOLIO_PORTFOLIO_DEALS,
                visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_PORTFOLIO_DEALS,
                command: (event) => {
                  this.show('Portfolio Deals');
                },
              },
              {
                label: this.translationData.SIDEBAR_PORTFOLIO_EXITED_DEALS,
                visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_EXITED_DEALS,
                command: (event) => {
                  this.show('Exited Deals');
                },
              },
            ],
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_SPV,

            command: (event) => {
              this.show('SPV');
            },
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_SPV,
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_METRICS,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_METRICS,

            command: (event) => {
              this.show('metrics-sub');
            },
            items: this.metricsSubMenuSideBar,
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_WATCHLIST,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_WATCHLIST,
            command: (event) => {
              this.show('Watch list');
            },
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_FINANCIALS,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_FINANCIALS,
            items: [
              {
                label: this.translationData.SIDEBAR_PORTFOLIO_FINANCIAL_CONFIGURATIONS_LIST,
                visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_FINANCIAL_CONFIGURATIONS_LIST,
                command: (event) => {
                  this.show('Configurations list');
                },
              },
            ],
            command: (event) => {
              this.show('Comparator');
            },
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_ESG_ACTION_PLANS,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_ESG_ACTION_PLANS,

            command: (event) => {
              this.show('ESGActionPlan');
            },
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_VALUE_CREATION_PLAN,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_VALUE_CREATION_PLAN,
            command: (event) => {
              this.show('ValueCreationPlan');
            },
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_IMPACT_DATA,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_IMPACT_DATA,
            command: (event) => {
              this.show('impact data');
            },
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_DASHBOARD_MINUTES,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_DASHBOARD_MINUTES,

            command: (event) => {
              this.show('DashboardCompanies');
            },
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_ALERTS,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_ALERTS,

            command: (event) => {
              this.show('Alerts');
            },
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_FEES,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_FEES,

            command: (event) => {
              this.show('Fees');
            },
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_EXITS_STARTED,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_EXITS_STARTED,

            command: (event) => {
              this.show('Exits started');
            },
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_IMPACTDATA_COMPARATOR,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_IMPACTDATA_COMPARATOR,
            items: [
              {
                label: this.translationData.SIDEBAR_PORTFOLIO_IMPACTDATA_COMPARATOR_CONFIGURATIONS_LIST,
                command: (event) => {
                  this.show('Impact data configurations list');
                },
              },
            ],
            command: (event) => {
              this.show('ImpactDataComparator');
            },
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_VALUATION,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_VALUATION,
            command: (event) => {
              this.show('Portfolio Valuation');
            },
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_INSTRUMENT,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_INSTRUMENT,

            command: (event) => {
              this.show('Instruments');
            },
          },
        ],
        command: (event) => {},
      },
      {
        label: this.translationData.SIDEBAR_FUNDS,
        icon: 'fund-icon',
        visible: this.hasPermission('showFundModule') && this.visibilityData.HOME.SIDEBAR_FUNDS,
        items: [
          {
            label: 'Fund',
            styleClass: 'sub-menu-header',
          },
          {
            label: this.translationData.SIDEBAR_FUNDS_ACTIVE_FUND,
            visible: this.visibilityData.HOME.SIDEBAR_FUNDS_ACTIVE_FUND,
            command: (event) => {
              this.show('ActiveFunds');
            },
          },
          {
            label: this.translationData.SIDEBAR_FUNDS_PORTFOLIO,
            visible: this.visibilityData.HOME.SIDEBAR_FUNDS_PORTFOLIO,
            command: (event) => {
              this.show('Portfolio');
            },
          },
          {
            label: this.translationData.SIDEBAR_FUNDS_CAPITAL_CALLS,
            visible: this.visibilityData.HOME.SIDEBAR_FUNDS_CAPITAL_CALLS,
            command: (event) => {
              this.show('CapitalCallsAndDist');
            },
          },
          {
            label: this.translationData.SIDEBAR_FUNDS_CASHFLOWS,
            visible: this.visibilityData.HOME.SIDEBAR_FUNDS_CASHFLOWS,
            command: (event) => {
              this.show('Cashflows');
            },
          },
          {
            label: this.translationData.SIDEBAR_FUNDS_LIBERATIONS,
            visible: this.visibilityData.HOME.SIDEBAR_FUNDS_LIBERATIONS,
            command: (event) => {
              this.show('Liberations');
            },
          },
          {
            label: this.translationData.SIDEBAR_PORTFOLIO_RECEIVABLES_PAYABLES,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_RECEIVABLES_PAYABLES,

            command: (event) => {
              this.show('Receivables');
            },
          },
          {
            label: this.translationData.SIDEBAR_FUNDS_LOANS,
            visible: this.visibilityData.HOME.SIDEBAR_FUNDS_LOANS,
            items: [
              {
                label: this.translationData.SIDEBAR_FUNDS_INVESTORS_LOANS_LIST,
                visible: this.visibilityData.HOME.SIDEBAR_FUNDS_LOANS_LIST,
                command: (event) => {
                  this.show('Loans', 'INVESTORS');
                },
              },
              {
                label: this.translationData.SIDEBAR_FUNDS_PORTFOLIO_LOANS_LIST,
                visible: this.visibilityData.HOME.SIDEBAR_FUNDS_PORTFOLIO_LOANS_LIST,
                command: (event) => {
                  this.show('Loans', 'PORTFOLIO');
                },
              },
              {
                label: this.translationData.SIDEBAR_FUNDS_LOANS_CONFIG,
                visible: this.visibilityData.HOME.SIDEBAR_FUNDS_LOANS_CONFIG,
                command: (event) => {
                  this.show('LoansConfiguration');
                },
              },
            ],
            command: (event) => {
              this.show('Loans', 'ALL');
            },
          },
          {
            label: this.translationData.SIDEBAR_FUNDS_LOANS_VALUATION,
            visible: this.visibilityData.HOME.SIDEBAR_FUNDS_LOANS_VALUATION,
            command: (event) => {
              this.show('Valuation');
            },
          },
          {
            label: this.translationData.SIDEBAR_FUNDS_BANK_ACCOUNTS,
            visible: this.visibilityData.HOME.SIDEBAR_FUNDS_BANK_ACCOUNTS,
            command: (event) => {
              this.show('Bank Account');
            },
          },
          {
            label: this.translationData.SIDEBAR_FUNDS_FUND_DOCUMENTS,
            visible: this.visibilityData.HOME.SIDEBAR_FUNDS_FUND_DOCUMENTS,
            command: (event) => {
              this.show('documents');
            },
          },
        ],
        command: (event) => {},
      },
      {
        label: this.translationData.SIDEBAR_FUNDRAISING,
        icon: 'Fundraising-icon',
        visible: this.hasPermission('showFundRaisingModule') && this.visibilityData.HOME.SIDEBAR_FUNDRAISING,
        items: [
          {
            label: 'Fundraising',
            styleClass: 'sub-menu-header',
          },
          {
            label: this.translationData.SIDEBAR_FUNDRAISING_OPPORTUNITIES,
            command: (event) => {
              this.show('FundRaisingOpportunities');
            },
          },
          {
            label: this.translationData.SIDEBAR_FUNDRAISING_DASHBOARD,
            visible: this.visibilityData.HOME.SIDEBAR_FUNDRAISING_DASHBOARD,
            command: (event) => {
              this.show('Fund Raising Snapshots');
            },
          },

          {
            label: this.translationData.SIDEBAR_FUNDRAISING_ACTIVITIES,
            visible: this.visibilityData.HOME.SIDEBAR_FUNDRAISING_ACTIVITIES,
            command: (event) => {
              this.show('FundRaisingActivities');
            },
          },
          {
            label: this.translationData.SIDEBAR_FUNDRAISING_EVENTS,
            visible: this.visibilityData.HOME.SIDEBAR_FUNDRAISING_EVENTS,
            command: (event) => {
              this.show('FundRaisingEvents');
            },
          },
        ],
        command: (event) => {},
      },
      {
        label: this.translationData.SIDEBAR_GRANTS,
        icon: 'grants-icon',
        visible: this.featureToggleService.isApplicable('GRANTS_ACTIVE.YES'),
        command: (event) => {
          this.show('grants list');
        },
        items: [
          {
            label: this.translationData.SIDEBAR_GRANTS_LIST,
            command: (event) => {
              this.show('grants list');
            },
          },
          {
            label: this.translationData.SIDEBAR_GRANTS_STATUS,
            command: (event) => {
              this.show('grants status');
            },
          },
          {
            label: this.translationData.SIDEBAR_GRANTS_PROJECT,
            command: (event) => {
              this.show('grants projects');
            },
          },
          {
            label: this.translationData.SIDEBAR_GRANTS_HISTORY_IMPORT,
            command: (event) => {
              this.show('grants import history');
            },
          },
        ],
      },
      {
        label: this.translationData.SIDEBAR_INVESTORS,
        icon: 'investors-icon',
        visible: this.hasPermission('showInvestorModule') && this.visibilityData.HOME.SIDEBAR_INVESTORS,
        command: (event) => {},
        items: [
          {
            label: 'Investors',
            styleClass: 'sub-menu-header',
          },
          {
            label: this.translationData.SIDEBAR_INVESTORS,
            command: (event) => {
              this.show('investors');
            },
          },
          {
            label: this.translationData.SIDEBAR_INVESTORS_CURRENT,
            visible: this.visibilityData.HOME.SIDEBAR_INVESTORS_CURRENT,
            command: (event) => {
              this.show('current investors');
            },
          },
          {
            label: this.translationData.SIDEBAR_INVESTORS_PROSPECTOR,
            visible: this.visibilityData.HOME.SIDEBAR_INVESTORS_PROSPECTOR,
            command: (event) => {
              this.show('prospective investors');
            },
          },
          {
            label: this.translationData.SIDEBAR_VEHICLES,
            visible: this.visibilityData.HOME.SIDEBAR_VEHICLES,
            command: (event) => {
              this.show('vehicles');
            },
          },
        ],
      },

      {
        label: this.translationData.SIDEBAR_CALENDAR,
        icon: 'calender-icon',
        visible: this.hasPermission('showCalendarModule') && this.visibilityData.HOME.SIDEBAR_CALENDAR,
        command: (event) => {},
        items: [
          {
            label: this.translationData.SIDEBAR_CALENDAR,
            command: (event) => {
              this.show('calendar');
            },
          },
        ],
      },
      {
        label: this.translationData.SIDEBAR_TIME_SHEET,
        icon: 'calender-icon',
        visible: this.visibilityData.HOME.SIDEBAR_TIME_SHEET,
        command: (event) => {
          this.show('timesheet');
        },
        items: [
          {
            label: this.translationData.SIDEBAR_TIME_SHEET_TIME_SHEET,
            visible: this.visibilityData.HOME.SIDEBAR_TIME_SHEET_TIME_SHEET,
            command: (event) => {
              this.show('timesheet');
            },
          },
          {
            label: this.translationData.SIDEBAR_TIME_SHEET_REPORTING,
            visible: this.visibilityData.HOME.SIDEBAR_TIME_SHEET_REPORTING,
            command: (event) => {
              this.show('timesheetReporting');
            },
          },
        ],
      },
      {
        label: this.translationData.SIDEBAR_DELIVERABLES,
        icon: 'fund-r-icon',
        visible: this.visibilityData.HOME.SIDEBAR_DELIVERABLES && this.hasPermission('showModuleDeliverable'),
        command: (event) => {},
        items: [
          {
            label: 'Deliverables',
            styleClass: 'sub-menu-header',
          },
          {
            label: this.translationData.SIDEBAR_DELIVERABLES_TASKS,
            visible: this.visibilityData.HOME.SIDEBAR_DELIVERABLES_TASKS,
            command: (event) => {
              this.show('DeliverableTasks');
            },
          },
          {
            label: this.translationData.SIDEBAR_DELIVERABLES_CONFIGURATION,
            visible:
              this.visibilityData.HOME.SIDEBAR_DELIVERABLES_CONFIGURATION && this.hasPermission('manageConfiguration'),
            items: [
              {
                label: this.translationData.SIDEBAR_DELIVERABLES_CONFIGURATION_CATALOG,
                visible: this.visibilityData.HOME.SIDEBAR_DELIVERABLES_CONFIGURATION_CATALOG,
                command: (event) => {
                  this.show('Catalog');
                },
              },
              {
                label: this.translationData.SIDEBAR_DELIVERABLES_CONFIGURATION_TEMPLATE_EDITOR,
                visible: this.visibilityData.HOME.SIDEBAR_DELIVERABLES_CONFIGURATION_TEMPLATE_EDITOR,

                command: (event) => {
                  this.show('TemplatesComponent');
                },
              },
              {
                label: this.translationData.SIDEBAR_DELIVERABLES_CONFIGURATION_DELIVERABLES_SETTINGS,
                visible: this.visibilityData.HOME.SIDEBAR_DELIVERABLES_CONFIGURATION_DELIVERABLES_SETTINGS,
                command: (event) => {
                  this.show('MetricConfiguration');
                },
              },
            ],
          },
          {
            label: this.translationData.SIDEBAR_DELIVERABLES_METRICS,
            visible: this.visibilityData.HOME.SIDEBAR_DELIVERABLES_METRICS,
            command: (event) => {
              this.show('Metrics');
            },
          },
          {
            label: this.translationData.SIDEBAR_DELIVERABLES_MONITORING,
            visible: this.visibilityData.HOME.SIDEBAR_DELIVERABLES_MONITORING,
            command: (event) => {
              this.show('MetricsMonitoring');
            },
          },
        ],
      },
      {
        label: this.translationData.SIDEBAR_DELIVERABLES_DOCUMENTS,
        visible: this.visibilityData.HOME.SIDEBAR_DELIVERABLES_DOCUMENTS,
        icon: 'Documents-icon',
        command: (event) => {},
        items: [
          {
            label: 'Quest Documents',
            command: (event) => {
              this.show('Quest Documents');
            },
          },
        ],
      },
      {
        label: this.translationData.SIDEBAR_COMPLIANCE,
        icon: 'compliance-icon',
        visible: this.visibilityData.HOME.SIDEBAR_COMPLIANCE && this.hasPermission('showCompliance'),
        command: (event) => {},
        items: [
          {
            label: 'Compliance',
            styleClass: 'sub-menu-header',
          },

          {
            label: this.translationData.SIDEBAR_COMPLIANCE_RULES,
            visible: this.visibilityData.HOME.SIDEBAR_COMPLIANCE_RULES,
            command: (event) => {
              this.show('Rules');
            },
          },
          {
            label: this.translationData.SIDEBAR_COMPLIANCE_ALERTS,
            visible: this.visibilityData.HOME.SIDEBAR_COMPLIANCE_ALERTS,
            command: (event) => {
              this.show('Compliance Alerts');
            },
          },
        ],
      },
      {
        label: this.translationData.SIDEBAR_CHAT,
        icon: 'chat-icon',
        visible: this.visibilityData.HOME.SIDEBAR_CHAT,
        command: (event) => {
          this.show('Chat');
        },
      },
      {
        label: this.translationData.SIDEBAR_MISSIONS,
        visible: this.visibilityData.HOME.SIDEBAR_MISSIONS,
        icon: 'crm-icon',
        items: [
          {
            label: 'Missions',
            styleClass: 'sub-menu-header',
          },

          {
            label: this.translationData.SIDEBAR_MISSIONS_LIST,
            command: (event) => {
              this.show('missions');
            },
          },
          {
            label: this.translationData.SIDEBAR_MISSIONS_REQUEST,
            visible: this.visibilityData.HOME.SIDEBAR_MISSIONS_REQUEST,
            command: (event) => {
              this.show('mission request');
            },
          },
        ],
      },
      {
        label: this.translationData.SIDEBAR_FORUM,
        visible: this.visibilityData.HOME.SIDEBAR_FORUM,
        icon: 'forum-icon',
        command: (event) => {},
        items: [
          {
            label: this.translationData.SIDEBAR_FORUM,
            command: (event) => {
              this.show('Forum');
            },
          },
        ],
      },
    ];
    if (this.visibilityData.HOME.SIDEBAR_COMMITTEE_LIST) {
      let committeeTypes: MenuItem[] = [
        {
          label: 'Committee',
          styleClass: 'sub-menu-header',
        },
        {
          label: this.translationData.SIDEBAR_COMMITTEE_LIST,
          visible: this.hasPermission('showCommitteeModule') && this.visibilityData.HOME.SIDEBAR_COMMITTEE_LIST,
          command: (event) => {
            this.show('committee-list');
          },
        },
        {
          label: this.translationData.SIDEBAR_COMMITTEE_FOLLOW_UP,
          visible:
            this.visibilityData.HOME.SIDEBAR_COMMITTEE_FOLLOW_UP && this.hasPermission('showCommitteeFollowUpTopic'),
          command: (event) => {
            this.show('committee-followUp-topic');
          },
        },
      ];

      this.committeService.getCommitteMemberTypesParameters().subscribe((res) => {
        if (res.length > 0) {
          res.map((type) => {
            let committeeType: MenuItem = {
              label: `${type.value}-${this.translationData.MEMBERSHIP}`,
              visible: this.getCommitteeOperationVisibility(type.id) && this.visibilityData.HOME.MEMBERSHIP,
              command: (event) => {
                this.show('Committee-Member', type.value);
              },
            };
            committeeTypes.push(committeeType);
          });
        }
        this.sideBarItems[2].items = [...committeeTypes];
        this.sideBarItems = [...this.sideBarItems];
      });
    }
    this.conversationService.getCurrentMember().subscribe((data) => {
      this.currentMember = data;
      this.conversationService.getCountUnReadConversations(this.currentMember.id).subscribe((unReadConversations) => {
        this.countUnreadConversations = unReadConversations;
      });
    });
    this.userService.getCurrentUser().subscribe((data) => {
      this.currentUser = data;
      this.setCurrentUserProfilePicture(this.currentUser);
    });
  }
  preLoadMetricsCategories() {
    this.getMetricsCategories()
      .toPromise()
      .then((res) => {
        this.metricsCategoriesList = [{ label: 'All', value: null }];
        if (res != null) {
          res.map((catg) => this.metricsCategoriesList.push({ label: catg.value, value: catg }));
          this.metricsSubMenuSideBar = [
            {
              label: this.translationData.SIDEBAR_PORTFOLIO_METRICS_ALL,
              visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_METRICS_ALL,
              command: (event) => {
                this.show('metrics-all');
              },
            },
          ];
          if (res && res.length > 0) {
            res.forEach((catg) => {
              this.metricsSubMenuSideBar.push({
                label: `${catg.value}`,
                visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_METRICS_CATEGORIES ?? true,
                command: () => this.show('metrics-category', { category: catg.value }),
              });
            });
          }
          this.metricsSubMenuSideBar.push({
            label: this.translationData.SIDEBAR_PORTFOLIO_METRICS_COMPARATOR,
            visible: this.visibilityData.HOME.SIDEBAR_PORTFOLIO_METRICS_COMPARATOR,
            command: (event) => {
              this.show('metrics-comparator');
            },
          });
        }
        this.updateMetricsSubMenu();
      });
  }
  updateMetricsSubMenu() {
    const portfolioMenu = this.sideBarItems.find((item) => item.label === this.translationData.SIDEBAR_PORTFOLIO);
    if (portfolioMenu?.items) {
      const metricsMenu = portfolioMenu.items.find(
        (subItem) => subItem.label === this.translationData.SIDEBAR_PORTFOLIO_METRICS,
      );
      if (metricsMenu) {
        metricsMenu.items = [...this.metricsSubMenuSideBar];
      }
    }
    this.sideBarItems = [...this.sideBarItems];
  }

  getMetricsCategories() {
    return this.metricInstanceService.getMetricsCategories().pipe(tap((res) => {}));
  }
  setCurrentUserProfilePicture(user: any) {
    if (user?.image?.id != null) {
      this.currentUser.image = this.imgUtilsService.getSideImageFromService(user.image.id);
    } else if (user?.imageDto?.id != null) {
      this.currentUser.image = this.imgUtilsService.getSideImageFromService(user.imageDto.id);
    } else {
      this.currentUser.image = null;
    }
  }

  getCommitteeOperationVisibility(parameterId: number): boolean {
    let rslt: boolean;
    this.committeeOperations
      .filter((op) => op.committeeMeetingType.id == parameterId)
      .map((result) => {
        rslt = this.hasPermission(result.operation);
      });
    return rslt;
  }

  getContactItemsOrder(): any[] {
    return [
      {
        label: this.translationData.SIDEBAR_CONTACTS,
        commandItem: 'contacts',
      },
      {
        label: this.translationData.SIDEBAR_CONTACTS_INVESTORS,
        commandItem: 'crmInvestors',
        visible: this.visibilityData.HOME.SIDEBAR_CONTACTS_INVESTORS,
      },
      { label: this.prospectLabel, commandItem: 'crmProspects' },
      {
        label: this.translationData.SIDEBAR_CONTACTS_PORTFOLIO_COMPANIES,
        commandItem: 'crmPortfolioCompanies',
        visible: this.visibilityData.HOME.SIDEBAR_CONTACTS_PORTFOLIO_COMPANIES,
      },
      {
        label: this.translationData.SIDEBAR_CONTACTS_ACTIVITIES,
        commandItem: 'crmActivities',
        visible: this.visibilityData.HOME.SIDEBAR_CONTACTS_ACTIVITIES,
      },
    ];
  }

  getContactItems(): MenuItem[] {
    let items: MenuItem[] = [];
    items.push({
      label: 'Contacts',
      styleClass: 'sub-menu-header',
    });
    this.getContactItemsOrder().map((item) => {
      let contactItem: MenuItem = {
        label: item.label,
        visible: item.visible ?? true,
        command: (event) => {
          this.show(item.commandItem);
        },
      };
      console.log('from HOME', item.visible, item.visible);
      items.push(contactItem);
    });
    return items;
  }

  markNotificationsAsSeen() {
    this.notificationService
      .getPartialUnseenNotifications()
      .pipe(
        tap((res) => {
          this.list = [...res];
        }),
        switchMap(() => this.notificationService.markNotificationsAsSeen()),
      )
      .subscribe((result) => {
        this.notifSize = 0;
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
      });
  }

  markMessagesAsSeen() {
    this.notificationService.markMessagesAsSeen().subscribe((result) => {
      this.msgSize = 0;
      if (document.title.indexOf(')') > 0) {
        document.title = document.title.substring(document.title.indexOf(')') + 2);
      }
    });
  }

  markChatMessagesAsSeen() {
    this.notificationService.markChatMessagesAsSeen().subscribe((result) => {
      this.chatMessagesSize = 0;
      this.countUnreadConversations = 0;
      if (document.title.indexOf(')') > 0) {
        document.title = document.title.substring(document.title.indexOf(')') + 2);
      }
    });
  }

  initCommitteeOperations() {
    this.roleService.getCommitteeOperations().subscribe((res) => {
      this.committeeOperations = [...res];
    });
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  show(component, param?) {
    this.windowService.setViewContainer(this.component);
    switch (component) {
      case 'mainPageConfiguration': {
        let windowConf = { ...SMALL };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.mainPageConfiguration;
        this.windowService.openWindowDeprecated(
          MainPageConfigComponent,
          null,
          this.windowConfigService.createConfig(windowConf, 'Main Page Configuration'),
        );
        break;
      }
      case 'timesheet': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.timesheet;
        this.windowService.openWindowDeprecated(
          TimeSheetComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.TIME_SHEET),
        );
        break;
      }
      case 'timesheetReporting': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.timesheetReporting;
        this.windowService.openWindowDeprecated(
          TimeSheetReportingComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.TIME_SHEET_REPORTING),
        );
        break;
      }
      case 'contacts': {
        let data: any = {};
        data.contactType = ContactTypesEnum.CONTACTS;
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_CONTACT.listContacts;
        this.windowService.openWindowDeprecated(
          ContactWindowComponent,
          data,
          this.windowConfigService.createConfig(windowConf, 'Contacts'),
        );
        break;
      }
      case 'crmInvestors': {
        let data: any = {};
        data.contactType = ContactTypesEnum.INVESTORS;
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_CONTACT.listContactsInvestor;
        this.windowService.openWindowDeprecated(
          ContactWindowComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.INVESTORS),
        );
        break;
      }
      case 'missions': {
        let data: any = {};

        this.windowService.openWindowDeprecated(
          MissionsComponent,
          data,
          this.windowConfigService.createConfig(LARGE, 'Mission'),
        );
        break;
      }
      case 'mission request': {
        let data: any = {};

        this.windowService.openWindowDeprecated(
          MissionRequestWindowComponent,
          data,
          this.windowConfigService.createConfig(LARGE, 'Mission Request'),
        );
        break;
      }

      case 'crmInvestorsProspect': {
        let data: any = {};
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_CONTACT.listContacts;
        data.contactType = ContactTypesEnum.INVESTORS;
        this.windowService.openWindowDeprecated(
          ContactWindowComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.INVESTORS),
        );
        break;
      }
      case 'crmPortfolioCompanies': {
        let data: any = {};
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_CONTACT.listContactsPortfolio;
        data.contactType = ContactTypesEnum.PORTFOLIO_COMPANIES;
        this.windowService.openWindowDeprecated(
          ContactWindowComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.PORTFOLIO_COMPANIES),
        );
        break;
      }
      case 'crmProspects': {
        let data: any = {};
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_CONTACT.listContactsDealFlow;
        data.contactType = ContactTypesEnum.PROSPECTS;
        this.windowService.openWindowDeprecated(
          ContactWindowComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.prospectLabel),
        );
        break;
      }
      case 'crmActivities': {
        let data = {};
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_CONTACT.activities;
        this.windowService.openWindowDeprecated(
          ActivitiesWindowComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.ACTIVITIES),
        );
        break;
      }
      case 'dashboard': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.dashbordList;
        this.windowService.openWindowDeprecated(DashboardsListComponent, null, windowConf);
        break;
      }
      case 'oldDashboard': {
        this.windowService.openWindowDeprecated(DashboardComponent, null, LARGE);
        break;
      }
      case 'users': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.users;
        this.windowService.openWindowDeprecated(
          UsersComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.USERS),
        );
        break;
      }
      case 'roles': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.roles;
        this.windowService.openWindowDeprecated(
          RoleOverviewComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.ROLES),
        );
        break;
      }
      case 'userRole': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.userRole;
        this.windowService.openWindowDeprecated(
          UserRoleComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.USER_ROLE),
        );
        break;
      }
      case 'profile': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.Profile;
        this.moduleLoadService.originModule = 'UserManagementModule';
        this.windowService
          .openWindow(
            ProfileComponent,
            null,
            this.windowConfigService.createConfig(windowConf, this.componentName.PROFILE),
          )
          .then((window) => {
            window.onDataChange.subscribe((user) => {
              if (user == 'USERNAME_CHANGE') this.logout();
              if (user.event == 'IMAGE_CHANGE') this.setCurrentUserProfilePicture(user.user);
            });
          });
        break;
      }
      case 'investorPortal': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.investorPortal;
        this.windowService.openWindowDeprecated(
          InvestorportalmanagementComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.INVESTOR_PORTAL_MANAGEMENT),
        );
        break;
      }
      case 'companyPortal': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.companyPortal;
        this.windowService.openWindowDeprecated(
          CompanyportalmanagementComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.COMPANY_PORTAL_MANAGEMENT),
        );
        break;
      }
      case 'FundRaisingOpportunities': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.listFundRaising;
        this.windowService.openWindowDeprecated(
          FundRaisingListComponent,
          { fundRaisingRelated: true },
          this.windowConfigService.createConfig(windowConf, this.componentName.FUNDRAISING),
        );
        break;
      }
      case 'FundRaisingActivities': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.listFundRaisingActivities;
        this.windowService.openWindowDeprecated(
          FundRaisingActivitiesComponent,
          { fundRaisingRelated: true },
          this.windowConfigService.createConfig(windowConf, this.componentName.ACTIVITIES),
        );
        break;
      }
      case 'FundRaisingEvents': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.listFundRaisingEvents;
        this.windowService.openWindowDeprecated(
          EventsOverviewComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.FUNDRAISING_EVENT),
        );
        break;
      }
      case 'parameter': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.parameter;
        this.windowService.openWindowDeprecated(
          ParameterNewComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.PARAMETERS),
        );
        break;
      }
      case 'parametersConfiguration': {
        let windowConf = { ...PARAMETER_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.parametersConfiguration;
        this.windowService.openWindowDeprecated(
          ComponentConfigurationTabsComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.CONFIGURATION_VISIBILITY),
        );
        break;
      }
      case 'calendar': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.calendar;
        this.windowService.openWindowDeprecated(
          CalendarComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.CALENDAR),
        );
        break;
      }
      case 'investors': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.listInvestors;
        let data: any = {};
        data.ruleRelated = false;
        data.investorType = InvestorTypes.ALL_INVESTORS;
        this.windowService.openWindowDeprecated(
          InvestorsComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.INVESTOR),
        );
        break;
      }
      case 'current investors': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.listCurrentInvestors;
        let data: any = {};
        data.ruleRelated = false;
        data.investorType = InvestorTypes.CURRENT_INVESTORS;
        this.windowService.openWindowDeprecated(
          InvestorsComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.CURRENT_INVESTORS),
        );
        break;
      }
      case 'prospective investors': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.listProspectiveInvestors;
        let data: any = {};
        data.ruleRelated = false;
        data.investorType = InvestorTypes.PROSPECTIVE_INVESTORS;
        this.windowService.openWindowDeprecated(
          InvestorsComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.INVESTORS_PROSPECTOR),
        );
        break;
      }
      case 'vehicles': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.listInvestorVehicles;
        this.windowService.openWindowDeprecated(
          InvestorVehiclesComponent,
          {},
          this.windowConfigService.createConfig(windowConf, this.componentName.VEHICLES),
        );
        break;
      }
      case 'ActiveFunds': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_FUND.listFunds;
        let data: any = {};
        data.ruleRelated = false;
        this.windowService.openWindowDeprecated(
          ActiveFundComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.FUNDS),
        );
        break;
      }
      case 'New Deal': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addDeal;
        this.windowService
          .openWindowDeprecated(
            AddNewDealComponent,
            null,
            this.windowConfigService.createConfig(windowConf, this.componentName.NEW_COMPANY_AND_DEAL),
          )
          .then((editWindow) => {
            editWindow.onDataChange.subscribe((res) => {});
          });
        break;
      }
      case 'All deals': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.listDeals;
        let data: any = {};
        data.dealType = DealTypes.ALL_DEALS;
        data.ruleRelated = false;
        this.windowService.openWindowDeprecated(
          DealsComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.DEALS),
        );
        break;
      }
      case 'Active deals': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.listActiveDeals;
        let data: any = {};
        data.dealType = DealTypes.ACTIVE_DEALS;
        this.windowService.openWindowDeprecated(
          DealsComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.translationData.SIDEBAR_PIPELINE_ACTIVE_DEALS),
        );
        break;
      }
      case 'Dead deals': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.deadDeals;
        let data: any = {};
        data.dealType = DealTypes.DEAD_DEALS;
        this.windowService.openWindowDeprecated(
          DealsComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.DEAD_DEALS),
        );
        break;
      }
      case 'Deal details': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editDeal;
        let data: any = {};
        data.operation = 'Dead details';
        this.windowService.openWindowDeprecated(
          DealDetailsComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.DEAL_DETAILS),
        );
        break;
      }
      case 'Portfolio': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.Portfolio;
        this.windowService.openWindowDeprecated(
          PortfolioListComponent,
          { isGlobal: true, portfolioType: 'all' },
          this.windowConfigService.createConfig(windowConf, this.componentName.PORTFOLIO),
        );
        break;
      }
      case 'Portfolio Deals': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.Portfolio;
        this.windowService.openWindowDeprecated(
          PortfolioListComponent,
          { isGlobal: true, portfolioType: 'inPortfolio' },
          this.windowConfigService.createConfig(windowConf, this.componentName.PORTFOLIO),
        );
        break;
      }
      case 'Exited Deals': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.Portfolio;
        this.windowService.openWindowDeprecated(
          PortfolioListComponent,
          { isGlobal: true, portfolioType: 'exited' },
          this.windowConfigService.createConfig(windowConf, this.componentName.PORTFOLIO),
        );
        break;
      }
      case 'CapitalCallsAndDist': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_FUND.capitalCallsAndDistributions;
        this.windowService.openWindowDeprecated(
          CapitalCallsDistributionsComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.CAPITAL_CALLS_AND_DISTRIBUTIONS),
        );
        break;
      }
      case 'Cashflows': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_FUND.transactionList;
        this.windowService.openWindowDeprecated(
          CashflowsListComponent,
          { isGlobal: true },
          this.windowConfigService.createConfig(windowConf, this.translationData.SIDEBAR_FUNDS_CASHFLOWS),
        );
        break;
      }
      case 'Liberations': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_FUND.releaseList;
        this.windowService.openWindowDeprecated(
          FundLiberationComponent,
          { isGlobal: true },
          this.windowConfigService.createConfig(windowConf, this.translationData.SIDEBAR_FUNDS_LIBERATIONS),
        );
        break;
      }
      case 'Valuation': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_FUND.valuationList;
        this.windowService.openWindowDeprecated(
          ValuationsListComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.VALUATION),
        );
        break;
      }
      case 'SPV': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.SPV;
        this.windowService.openWindowDeprecated(
          SpvComponent,
          null,
          this.windowConfigService.createConfig(windowConf, 'SPV '),
        );
        break;
      }
      case 'Exits started': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.Exits;
        this.windowService.openWindowDeprecated(
          ExitsStartedComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.translationData.SIDEBAR_PORTFOLIO_EXITS_STARTED),
        );
        break;
      }
      case 'Watch list': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.watchList;
        this.windowService.openWindowDeprecated(
          WatchListComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.WATCH_LIST),
        );
        break;
      }
      case 'tasks': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.Task;
        this.windowService.openWindowDeprecated(
          TasksComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.TASKS),
        );
        break;
      }
      case 'importTasks': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.Task;
        this.windowService.openWindowDeprecated(
          ImportTasksComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.IMPORT_TASKS),
        );
        break;
      }
      case 'messages': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_MEDIA.messages;
        this.windowService.openWindowDeprecated(
          ChatRoomComponent,
          null,
          this.windowConfigService.createConfig(windowConf, 'MESSAGES'),
        );
        break;
      }
      case 'FinancialsComparator': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.FinancialComparator;
        let data: any = { type: 'financial' };
        this.windowService.openWindowDeprecated(
          ComparatorComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.Financials_Comparator),
        );
        break;
      }
      case 'Configurations list': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.configuration;
        this.moduleLoadService.originModule = 'DeliverablesModule';
        this.windowService.openWindowDeprecated(
          ConfigurationsListComponent,
          { category: 'Financial' },
          this.windowConfigService.createConfig(windowConf, this.componentName.CONFIGURATIONS_LIST),
        );
        break;
      }

      case 'ESGActionPlan': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.ESGActionPlan;
        let data: any = {};
        data.isGlobal = true;
        data.isEsgActionPlan = true;
        this.windowService.openWindowDeprecated(
          ActionPlanComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.ESG_ACTION_PLANS),
        );
        break;
      }
      case 'ValueCreationPlan': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.valuecreateplan;
        let data: any = {};
        data.isGlobal = true;
        this.windowService.openWindowDeprecated(
          ActionPlanComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.VALUE_CREATION_PLAN),
        );
        break;
      }
      case 'impact data': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.Impact;
        let data: any = {};
        data.operationOrigin = 'portfolio';
        this.windowService.openWindowDeprecated(
          ImpactDataComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.IMPACT_DATA),
        );
        break;
      }
      case 'DashboardCompanies': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.DashboardCompanies;
        this.windowService.openWindowDeprecated(
          DashboardCompanyComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.DASHBOARD_MINUTES),
        );
        break;
      }
      case 'Alerts': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.Alerts;
        let data: any = {};
        data.isGlobal = true;
        this.windowService.openWindowDeprecated(
          AlertsComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.ALERTS),
        );
        break;
      }
      case 'Receivables': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.Receivables;
        let data: any = {};
        data.isGlobal = true;
        this.windowService.openWindowDeprecated(
          ReceivablesComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.RECEIVABLES_AND_PAYABLES),
        );
        break;
      }
      case 'ImpactDataComparator': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.ImpactDataComparator;
        let data: any = { type: 'Impact Data' };
        this.windowService.openWindowDeprecated(
          DeliverableComparatorComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.IMPACT_DATA_COMPARATOR),
        );
        break;
      }
      case 'Impact data configurations list': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.configurationList;
        this.moduleLoadService.originModule = 'DeliverablesModule';
        this.windowService.openWindowDeprecated(
          ConfigurationsListComponent,
          { category: 'Impact Data' },
          this.windowConfigService.createConfig(windowConf, this.componentName.CONFIGURATIONS_LIST),
        );
        break;
      }
      case 'documents': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_DOCUMENT.document;
        let data = {
          documentLinkedToEnums: [DocumentLinkedToEnum.FUND],
        };
        this.windowService.openWindowDeprecated(
          QuestDocumentsComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.ALL_DOCUMENTS),
        );
        break;
      }
      case 'New Contact': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addContact;
        this.windowService.openWindowDeprecated(
          ContactDetailsComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.ADD_CONTACT),
        );
        break;
      }
      case 'New Activity': {
        let windowConf = { ...ADD_ACTIVITY_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addActivity;
        let data: any = { readOnly: false };
        this.windowService.openWindowDeprecated(AddActivityComponent, data, windowConf);
        break;
      }
      case 'New FR opportunity': {
        let windowConf = { ...FUND_RAISING_OPPORTUNITY_DIALOG_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.addFROpportunity;
        let data: any = {};
        data.fundRaisingRelated = true;
        this.windowService.openWindowDeprecated(FundRaisingDialogComponent, data, windowConf);
        break;
      }
      case 'New Investor': {
        let windowConf = { ...ADD_INVESTOR_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.addInvestor;
        this.windowService.openWindowDeprecated(AddInvestorComponent, null, windowConf);
        break;
      }
      case 'New Fund': {
        let windowConf = { ...FUND_DETAILS_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_FUND.addFund;
        this.windowService.openWindowDeprecated(FundProfileComponent, { hasUpdateAccess: true }, windowConf);
        break;
      }
      case 'New Financial': {
        console.log('new financial');
        let financialTemp: Financial = new Financial();
        this.windowService.openWindowDeprecated(AddFinancialComponent, financialTemp, FINANCIALS_DETAILS_CONFIG);
        break;
      }
      /* case 'New Impact Data': {
                  this.windowService.openWindow(???, null, ADD_DEAL_CONFIG);
                  break;
                } */
      case 'New Fund Cashflow': {
        let windowConf = { ...CASHFLOWS_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_FUND.addFundCashflow;
        let data: any = {};
        data.cashflow = null;
        data.isAddMode = true;
        data.dealRelated = false;
        this.windowService.openWindowDeprecated(CashflowDialogComponent, data, windowConf).then((addWindow) => {
          addWindow.onDataChange.subscribe((res) => {
            this.saveCashflow(res);
          });
        });
        break;
      }
      case 'New Alert': {
        let windowConf = { ...ADD_ALERT_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addAlert;
        let data: any = {};
        data.isGlobal = true;
        data.isAddMode = true;
        this.windowService.openWindowDeprecated(AddAlertComponent, data, windowConf);
        break;
      }
      case 'New Receivable': {
        let windowConf = { ...ADD_RECEIVABLE_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.Receivable;
        let data: any = {};
        data.isGlobal = true;
        data.isAddMode = true;
        this.windowService.openWindowDeprecated(AddReceivableComponent, data, windowConf);
        break;
      }
      case 'Companies': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMPANY.listCompanies;
        let data: any = {};
        data.ruleRelated = false;
        this.windowService.openWindowDeprecated(
          NewCompaniesListComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.ALL_COMPANIES),
        );
        break;
      }
      /** new Companies */
      case 'deal-company-list': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMPANY.listCompanies;
        let data: any = {};
        data.ruleRelated = false;
        data.companyCategory = 'deal';
        this.windowService.openWindowDeprecated(
          NewCompaniesListComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.DEAL_COMPANIES),
        );
        break;
      }
      case 'deal-direct-investment-company-list': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMPANY.listCompanies;
        let data: any = {};
        data.ruleRelated = false;
        data.companyCategory = 'deal';
        data.companyType = 'Direct Investment Company';
        this.windowService.openWindowDeprecated(
          NewCompaniesListComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.DEAL_DIRECT_INVESTMENT_COMPANIES),
        );
        break;
      }
      case 'deal-investment-fund-company-list': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMPANY.listCompanies;
        let data: any = {};
        data.ruleRelated = false;
        data.companyCategory = 'deal';
        data.companyType = 'Investment Fund';
        this.windowService.openWindowDeprecated(
          NewCompaniesListComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.DEAL_INVESTMENT_FUND_COMPANIES),
        );
        break;
      }
      case 'deal-management-company-list': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMPANY.listCompanies;
        let data: any = {};
        data.ruleRelated = false;
        data.companyCategory = 'deal';
        data.companyType = 'Management Company';
        this.windowService.openWindowDeprecated(
          NewCompaniesListComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.DEAL_MANAGEMENT_COMPANIES),
        );
        break;
      }
      case 'investor-company-list': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMPANY.listCompanies;
        let data: any = {};
        data.ruleRelated = false;
        data.companyCategory = 'investor';
        this.windowService.openWindowDeprecated(
          NewCompaniesListComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.INVESTOR_COMPANIES),
        );
        break;
      }
      case 'prime-company-list': {
        let data: any = {};
        data.ruleRelated = false;
        data.companyCategory = 'prime';
        this.windowService.openWindowDeprecated(
          GrantCompanyListComponent,
          data,
          this.windowConfigService.createConfig(LARGE, this.translationData.SIDEBAR_GRANTS_COMPANY_LIST),
        );
        break;
      }
      case 'other-company-list': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMPANY.listCompanies;
        let data: any = {};
        data.ruleRelated = false;
        data.companyCategory = 'other';
        this.windowService.openWindowDeprecated(
          NewCompaniesListComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.OTHER_COMPANIES),
        );
        break;
      }
      case 'Deal Snapshots': {
        let windowConf = { ...DEAL_SNAPSHOT_CONFIG };
        windowConf.title = this.componentName.DEAL_SNAPSHOTS_BY_STATUS;
        windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.snapshotsByStatus;
        let data: any = {};
        data.dealRelated = true;
        this.windowService.openWindowDeprecated(SnapshotsComponent, data, windowConf);
        break;
      }
      case 'Fund Raising Snapshots': {
        let windowConf = { ...FUNDRAISING_SNAPSHOT_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.snapshotFundraising;
        let data: any = {};
        data.FrRelated = true;
        this.windowService.openWindowDeprecated(SnapshotsComponent, data, windowConf);
        break;
      }
      case 'outlook': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.outlook;
        this.windowService.openWindowDeprecated(
          ConflictedContactComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.OUTLOOK_PORTAL),
        );
        break;
      }
      case 'affinity': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.affinity;
        this.windowService.openWindowDeprecated(
          AffinityProfileComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.TRACKED_LIST),
        );
        break;
      }
      case 'Fees': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.Fees;
        let data: any = { isGlobal: true, isByDeal: false, deal: null };
        this.windowService.openWindowDeprecated(
          FeesComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.FEES),
        );
        break;
      }

      case 'Instruments': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.Instruments;
        this.windowService.openWindow(
          InstrumentListComponent,
          null,
          this.windowConfigService.createConfig(windowConf, 'Instruments'),
        );
        break;
      }

      case 'deals reporting': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.dashbord;
        this.blockedSpinner = true;
        this.dashboardLayoutService.setReportingData().subscribe((res) => {
          this.blockedSpinner = false;
          this.windowService.openWindowDeprecated(
            DashboardLayoutComponent,
            { reportingType: ReportingTypes.DEAL },
            this.windowConfigService.createConfig(windowConf, this.componentName.DASHBOARD),
          );
        });
        break;
      }
      case 'TemplatesComponent': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.template;
        this.windowService.openWindowDeprecated(
          TemplatesComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.TEMPLATE),
        );
        break;
      }
      case 'CompanyProfile': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.CompanyProfile;
        this.windowService.openWindowDeprecated(
          CompanyProfileComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.COMPANY_PROFILE),
        );
        break;
      }
      case 'UserProfile': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.userProfile;
        this.windowService.openWindowDeprecated(
          UserProfileComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.USER_PROFILE),
        );
        break;
      }
      case 'Catalog': {
        let windowConf = { ...FULL_SCREEN };
        windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.Catalog;
        let data = { isEditable: true, selectedMetrics: [] };
        this.windowService.openWindowDeprecated(
          CatalogListComponent,
          data,
          this.windowConfigService.createConfig(
            windowConf,
            this.componentName.SIDEBAR_DELIVERABLES_CONFIGURATION_CATALOG,
          ),
        );
        break;
      }
      case 'DeliverableTasks': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.Task;
        this.windowService.openWindowDeprecated(
          DeliverableTasksListComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.DELIVERABLE_TASKS),
        );
        break;
      }
      case 'Metrics': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.Metric;
        this.windowService.openWindowDeprecated(
          MetricTemplateInstanceListComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.METRICS),
        );
        break;
      }
      case 'metrics-all': {
        let windowConf = { ...LARGE };
        let data = { isNotPorfolioSubMenu: false };
        windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.Metric;
        this.windowService.openWindowDeprecated(
          MetricTemplateInstanceListComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.METRICS),
        );
        break;
      }
      case 'metrics-category': {
        let windowConf = { ...LARGE };
        let preselectedCategory = this.setPreselectedCategory(param?.category);
        let data = { isNotPorfolioSubMenu: false, preselectedCategory };
        windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.Metric;
        this.windowService.openWindowDeprecated(
          MetricTemplateInstanceListComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.METRICS),
        );
        break;
      }

      case 'metrics-comparator': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.configurationList;
        this.moduleLoadService.originModule = 'DeliverablesModule';
        this.windowService.openWindowDeprecated(
          ConfigurationsListComponent,
          { category: 'Impact Data' },
          this.windowConfigService.createConfig(windowConf, this.componentName.CONFIGURATIONS_LIST),
        );
        break;
      }
      case 'MetricsMonitoring': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.metricsMonitoring;
        this.windowService.openWindowDeprecated(
          MainTableComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.METRICS_MONITORING),
        );
        break;
      }
      case 'Matcher': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.matcher;
        this.windowService.openWindowDeprecated(
          TemplateMatchingListComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.TEMPLATE_MATCHING_LISTE),
        );
        break;
      }
      case 'Comparator': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.FinancialComparator;
        let data: any = { type: 'Financial' };
        this.windowService.openWindowDeprecated(
          DeliverableComparatorComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.FINANCIALS_COMPARATOR),
        );
        break;
      }
      case 'Other Team': {
        let windowConf = { ...OTHER_TEAM };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.otherTeam;
        this.windowService.openWindowDeprecated(
          OtherTeamComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.OTHER_TEAM),
        );
        break;
      }
      case 'workflowConfig': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.workflowConfig;
        this.windowService.openWindowDeprecated(
          CustomWorkflowListComponent,
          null,
          this.windowConfigService.createConfig(windowConf, 'All Workflows Definition'),
        );
        break;
      }
      case 'workflowRules': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.workflowRules;
        this.windowService.openWindowDeprecated(
          WorkflowRulesListComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.DEFAULT_WORKFLOW_RULES),
        );
        break;
      }
      case 'formBuilderConfig': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.formBuilder;
        console.log('open form builder');
        this.windowService.openWindow(
          FormBuilderComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.FORM_BUILDER),
        );
        break;
      }
      case 'formBuilderNewConfig': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.formBuilder;
        console.log('open form builder');
        this.windowService.openWindow(
          FormBuilderNewComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.FORM_BUILDER),
        );
        break;
      }
      case 'customizedMailingTemplateList': {
        this.windowService.openWindow(
          TemplateListComponent,
          null,
          this.windowConfigService.createConfig(MEDIUM, this.componentName.MAILING_TEMPLATE_LIST),
        );
        break;
      }
      case 'notificationMailingTemplateList': {
        this.windowService.openWindow(
          TemplateGalleryComponent,
          'NOTIFICATION',
          this.windowConfigService.createConfig(LARGE, this.componentName.MAILING_TEMPLATE_LIST),
        );
        break;
      }
      case 'imapConfiguration': {
        this.windowService.openWindow(
          ImapConfigurationsComponent,
          'NOTIFICATION',
          this.windowConfigService.createConfig(LARGE, this.componentName.MAILING_IMAP_CONFIG),
        );
        break;
      }
      case 'companyProfileMetricConfiguration': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMPANY.companyProfileMetricConfiguration;
        this.windowService.openWindowDeprecated(
          CompanyProfileMetricConfigComponent,
          null,
          this.windowConfigService.createConfig(windowConf, 'Configurations'),
        );
        break;
      }
      // case 'Process Builder': {
      //    this.windowService.openWindow(ProcessUploadTaskComponent,null,
      //        this.windowConfigService.extendWithDynamicTitle(MEDIUM_WINDOW, "Upload Task"));
      //    // this.windowService.openWindow(ProcessDefinitionListComponent,null,
      //    //     this.windowConfigService.extendWithDynamicTitle(MEDIUM_WINDOW, "Process Builder"));
      // }
      // // case 'Process Builder': {
      // //   this.windowService.openWindow(ProcessDefinitionDetailsComponent,null,
      // //       this.windowConfigService.extendWithDynamicTitle(MEDIUM_WINDOW, "Process Builder"));
      // // }
      case 'MetricConfiguration': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.crossFormula;
        this.windowService.openWindow(
          MetricGlobalConfigComponent,
          null,
          this.windowConfigService.createConfig(windowConf, 'Configurations'),
        );
        break;
      }

      case 'committee-list': {
        let windowConf = { ...COMMITTEECONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_COMMITEE.committeeList;
        this.windowService.openWindowDeprecated(
          CommitteeListComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.translationData.SIDEBAR_COMMITTEE_LIST),
        );
        break;
      }
      case 'committee-followUp-topic': {
        let windowConf = { ...COMMITTEETOPICCONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_COMMITEE.committeeFollowUp;
        this.windowService.openWindowDeprecated(
          CommitteeFollowUpTopicComponent,
          null,
          this.windowConfigService.createConfig(windowConf, 'Follow up'),
        );
        break;
      }
      case 'Committee-Member': {
        let windowConf = { ...INVESTMENT_MEMBERSHIP_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_COMMITEE.committeeMember;
        let data: any = { committeeType: param };
        this.windowService.openWindowDeprecated(
          CommitteeMembershipComponent,
          data,
          this.windowConfigService.createConfig(windowConf, `${param} ${this.translationData.MEMBERSHIP}`),
        );
        break;
      }

      case 'fund raising reporting': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.dashbord;
        this.windowService.openWindowDeprecated(
          DashboardLayoutComponent,
          { reportingType: ReportingTypes.FUND_RAISING },
          this.windowConfigService.createConfig(windowConf, this.componentName.DASHBOARD),
        );
        break;
      }
      case 'investment cashflows reporting': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.dashbord;
        this.windowService.openWindowDeprecated(
          DashboardLayoutComponent,
          { reportingType: ReportingTypes.INVESTMENT_CASHFLOW },
          this.windowConfigService.createConfig(windowConf, this.componentName.DASHBOARD),
        );
        break;
      }
      case 'investor cashflows reporting': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.dashbord;
        this.windowService.openWindowDeprecated(
          DashboardLayoutComponent,
          { reportingType: ReportingTypes.INVESTOR_CASHFLOW },
          this.windowConfigService.createConfig(windowConf, this.componentName.DASHBOARD),
        );
        break;
      }
      case 'ESGActionPlan reporting': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.dashbord;
        this.windowService.openWindowDeprecated(
          DashboardLayoutComponent,
          { reportingType: ReportingTypes.ESG_ACTION_PLANS },
          this.windowConfigService.createConfig(windowConf, this.componentName.DASHBOARD),
        );
        break;
      }
      case 'financials reporting': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.dashbord;
        this.windowService.openWindowDeprecated(
          DashboardLayoutComponent,
          { reportingType: ReportingTypes.FINANCIALS },
          this.windowConfigService.createConfig(windowConf, this.componentName.DASHBOARD),
        );
        break;
      }
      case 'investment cashflows reporting': {
        this.windowService.openWindowDeprecated(
          DashboardLayoutComponent,
          { reportingType: ReportingTypes.INVESTMENT_CASHFLOW },
          this.windowConfigService.createConfig(LARGE, this.componentName.DASHBOARD),
        );
        break;
      }
      case 'investor cashflows reporting': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.dashbord;
        this.windowService.openWindowDeprecated(
          DashboardLayoutComponent,
          { reportingType: ReportingTypes.INVESTOR_CASHFLOW },
          this.windowConfigService.createConfig(windowConf, this.componentName.DASHBOARD),
        );
        break;
      }
      // case 'Process Builder': {
      //    this.windowService.openWindow(ProcessUploadTaskComponent,null,
      //        this.windowConfigService.extendWithDynamicTitle(MEDIUM_WINDOW, "Upload Task"));
      //    // this.windowService.openWindow(ProcessDefinitionListComponent,null,
      //    //     this.windowConfigService.extendWithDynamicTitle(MEDIUM_WINDOW, "Process Builder"));
      // }
      // // case 'Process Builder': {
      // //   this.windowService.openWindow(ProcessDefinitionDetailsComponent,null,
      // //       this.windowConfigService.extendWithDynamicTitle(MEDIUM_WINDOW, "Process Builder"));
      // // }

      case 'Process Builder': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.ProcessBuilder;
        //this.windowService.openWindow(InstanceTaskUploaderComponent,null,
        //  this.windowConfigService.extendWithDynamicTitle(MEDIUM_WINDOW, "Upload Task"));
        this.windowService.openWindowDeprecated(
          ProcessDefinitionListComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.processLabel),
        );
        break;
      }
      case 'CHECKLIST_BUILDER': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.CheckListBuilder;
        this.windowService.openWindowDeprecated(
          ChecklistsComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.CHECKLIST_BUILDER),
        );
        break;
      }
      case 'Loans': {
        let data: any = { isGlobal: true };
        data.loansType = param;
        this.windowService.openWindowDeprecated(
          LoansListComponent,
          data,
          this.windowConfigService.createConfig(LARGE, this.componentName.LOANS),
        );
        break;
      }
      case 'LoansConfiguration': {
        let windowConf = { ...LOANS_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_FUND.loansConfiguration;
        this.windowService.openWindowDeprecated(
          LoansConfigurationComponent,
          null,
          this.windowConfigService.createConfig(windowConf, 'Configuration'),
        );
        break;
      }
      // case 'Process Builder': {
      //    this.windowService.openWindow(ProcessUploadTaskComponent,null,
      //        this.windowConfigService.extendWithDynamicTitle(MEDIUM_WINDOW, "Upload Task"));
      //    // this.windowService.openWindow(ProcessDefinitionListComponent,null,
      //    //     this.windowConfigService.extendWithDynamicTitle(MEDIUM_WINDOW, "Process Builder"));
      // }
      // // case 'Process Builder': {
      // //   this.windowService.openWindow(ProcessDefinitionDetailsComponent,null,
      // //       this.windowConfigService.extendWithDynamicTitle(MEDIUM_WINDOW, "Process Builder"));
      // // }
      case 'Bank Account': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_FUND.bankAccountList;
        let data: any = { isGlobal: true };
        this.windowService.openWindowDeprecated(
          BankAccountsComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.BANK_ACCOUNT),
        );
        break;
      }
      case 'Portfolio Valuation': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.Valuation;
        this.windowService.openWindowDeprecated(
          CashflowsListComponent,
          { isGlobal: true, isPortfolioValuation: true },
          this.windowConfigService.createConfig(windowConf, this.componentName.DASHBOARD),
        );
        break;
      }
      case 'Fund Team': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.FundTeam;
        this.windowService.openWindowDeprecated(
          TeamsComponent,
          { isGlobalFundConfiguration: true },
          this.windowConfigService.createConfig(windowConf, this.componentName.FUND_TEAM),
        );
        break;
      }
      case 'Quest Documents': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_DOCUMENT.document;
        this.windowService.openWindowDeprecated(
          HomeDocumentsComponent,
          null,
          this.windowConfigService.createConfig(windowConf, 'Quest Documents'),
        );
        break;
      }
      case 'Behavioral Configuration': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.Configuration;
        this.windowService.openWindowDeprecated(
          DeleteConfigurationComponent,
          null,
          this.windowConfigService.createConfig(windowConf, 'Behavioral Configuration'),
        );
        break;
      }
      case 'Password Policy Settings': {
        let windowConf = { ...SMALL };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.Configuration;
        this.windowService.openWindowDeprecated(
          PasswordPolicyComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.PASSWORD_POLICY_SETTINGS),
        );
        break;
      }
      case 'IP Adress Restrictions': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.Restrictions;
        this.windowService.openWindowDeprecated(
          IpAddressRestrictionsComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.IP_ADRESS_RESTRICTIONS),
        );
        break;
      }
      case 'Deleted Entity': {
        let windowConf = { ...MEDIUM };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.DeletedEntity;
        this.windowService.openWindowDeprecated(
          DeletedEntityComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.DELETED_ENTITIES),
        );
        break;
      }
      case 'Rules': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMPLIANCE.complianceRulesList;
        this.moduleLoadService.loadModule(MetricTemplateInstanceListComponent).then(() => {
          this.windowService.openWindow(
            RuleListComponent,
            null,
            this.windowConfigService.createConfig(windowConf, this.componentName.RULES_LIST),
          );
        });
        break;
      }
      case 'Compliance Alerts': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMPLIANCE.complianceAlertsList;
        this.moduleLoadService.loadModule(MetricTemplateInstanceListComponent).then(() => {
          this.windowService.openWindow(
            ComplianceAlertListComponent,
            null,
            this.windowConfigService.createConfig(windowConf, this.translationData.SIDEBAR_COMPLIANCE_ALERTS_LIST),
          );
        });
        break;
      }
      case 'Access Rights': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_COMPLIANCE.complianceAlertsList;
        this.moduleLoadService.loadModule(MetricTemplateInstanceListComponent).then(() => {
          this.windowService.openWindow(
            AccessRightsComponent,
            null,
            this.windowConfigService.createConfig(windowConf, 'Access Rights'),
          );
        });
        break;
      }
      case 'mass mailing reporting': {
        this.windowService.openWindow(
          MailJobDisplayComponent,
          null,
          this.windowConfigService.createConfig(MEDIUM, this.componentName.MASS_MAILING),
        );
        break;
      }
      case 'various dashboards': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.dashbord;
        this.dashboardLayoutService.setReportingData().subscribe((res) => {
          this.blockedSpinner = false;
          this.windowService.openWindow(
            DashboardLayoutComponent,
            { reportingType: ReportingTypes.VARIOUS_DASHBOARDS },
            this.windowConfigService.createConfig(windowConf, this.componentName.DASHBOARD),
          );
        });
        break;
      }
      case 'displayConfiguration': {
        let windowConf = { ...SMALL };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.mainPageConfiguration;
        this.windowService.openWindow(
          MainPageConfigComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.DISPLAY_CONFIGURATION),
        );
        break;
      }
      case 'Versions List': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.releaseNote;
        this.windowService.openWindowDeprecated(
          VersionsListComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.RELEASE_NOTES),
        );
        break;
      }
      case 'Forum': {
        let windowConf = { ...LARGE };
        windowConf.tutoInfo = INTRO_CONFIG_MEDIA.forum;
        this.windowService.openWindowDeprecated(
          PostListComponent,
          null,
          this.windowConfigService.createConfig(windowConf, 'Forum'),
        );
        break;
      }
      case 'external-Calendars': {
        this.windowService.openWindowDeprecated(
          ExternalCalendarsAccountListComponent,
          null,
          this.windowConfigService.createConfig(MEDIUM, 'Google External Calendars'),
        );
        break;
      }
      case 'Google-configurations-steps': {
        this.windowService.openWindowDeprecated(
          GoogleApiConfigurationStepsComponent,
          null,
          this.windowConfigService.createConfig(MEDIUM, this.componentName.GOOGLE_CONFIGURATION_STEPS),
        );
        break;
      }
      case 'Microsoft-configurations-steps': {
        this.windowService.openWindowDeprecated(
          MicrosoftApiConfigurationStepsComponent,
          null,
          this.windowConfigService.createConfig(MEDIUM, this.componentName.MICROSOFT_CONFIGURATION_STEPS),
        );
        break;
      }
      case 'Zoom-configurations-steps': {
        this.windowService.openWindowDeprecated(
          ZoomApiConfigurationStepsComponent,
          null,
          this.windowConfigService.createConfig(MEDIUM, this.componentName.ZOOM_CONFIGURATION_STEPS),
        );
        break;
      }
      case 'unlayer-configurations-steps': {
        this.windowService.openWindowDeprecated(
          UnlayerConfigurationStepsComponent,
          null,
          this.windowConfigService.createConfig(MEDIUM, this.componentName.UNLAYER_CONFIGURATION_STEPS),
        );
        break;
      }
      case 'Alerts_menu': {
        this.windowService
          .openWindowDeprecated(
            AlertNotificationComponent,
            null,
            this.windowConfigService.createConfig(MEDIUM, this.componentName.NOTIFICATIONS_ALERTS),
          )
          .then(() => {
            this.alertNotificationsCount = 0;
            this.refreshNotificationMenuItem();
          });

        break;
      }
      case 'power_BI': {
        this.windowService.openWindowDeprecated(
          PowerBiDashboardComponent,
          null,
          this.windowConfigService.createConfig(FULL_SCREEN, 'Dashboard'),
        );

        break;
      }
      case 'grants list': {
        this.windowService.openWindowDeprecated(
          GrantListComponent,
          null,
          this.windowConfigService.createConfig(LARGE, this.translationData.GRANTS),
        );
        break;
      }
      case 'grants status': {
        this.windowService.openWindowDeprecated(
          GrantStatusComponent,
          null,
          this.windowConfigService.createConfig(MEDIUM, this.translationData.GRANT_STATUS),
        );
        break;
      }
      case 'grants projects': {
        this.windowService.openWindowDeprecated(
          GrantProjectListComponent,
          null,
          this.windowConfigService.createConfig(LARGE, this.translationData.PROJECTS),
        );
        break;
      }
      case 'grants import history': {
        this.windowService.openWindowDeprecated(
          GrantImportHistoryComponent,
          null,
          this.windowConfigService.createConfig(LARGE, this.translationData.GRANTS_IMPORT_HISTORY),
        );
        break;
      }
      case 'Task Opportunity History': {
        this.windowService.openWindowDeprecated(
          TaskOpportunityHistoryComponent,
          null,
          this.windowConfigService.createConfig(LARGE, this.componentName.INVESTMENT_OPPORTUNITIES_HISTORY),
        );
        break;
      }
      case 'companyStatus': {
        this.windowService.openWindowDeprecated(
          CompanyStatusComponent,
          null,
          this.windowConfigService.createConfig(LARGE, this.componentName.COMPANY_STATUS),
        );
        break;
      }
      default: {
        break;
      }
    }
  }

  setPreselectedCategory(preselectedCategory) {
    let category = null;
    if (preselectedCategory) {
      category = this.metricsCategoriesList.find(
        (c) =>
          c.label === preselectedCategory ||
          c.value?.name === preselectedCategory ||
          c.value?.id === preselectedCategory,
      );
      if (category) {
        return category.value;
      }
      return null;
    }
  }
  getDesktops(): any[] {
    return this.windowService.desktops;
  }

  changeDesktop(): void {
    this.windowService.changeDesktop(this.selectedDesktop);
  }

  openChat() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_MEDIA.Chat;
    this.windowService.openWindow(
      ConversationComponent,
      null,
      this.windowConfigService.createConfig(windowConf, 'Conversations'),
    );
  }

  search(event, isPartial) {
    this.word = event.query;
    this.searchService.getGlobalSearchResults(event.query, isPartial);
  }

  async showSearchItem(selectedItem) {
    this.windowService.setViewContainer(this.component);
    console.log(selectedItem);
    let selectedComponent = selectedItem.category ?? selectedItem.type;
    switch (selectedComponent) {
      case 'OTHER': {
        this.companyService.getCompany(selectedItem.id).subscribe((company) => {
          this.windowService.openWindowDeprecated(
            CompanyDetailsComponent,
            company,
            this.windowConfigService.createConfig(COMPANY_DEAL_CONFIG, company.shortName),
          );
        });
        break;
      }
      case 'INVESTOR': {
        this.windowService.openWindowDeprecated(
          InvestorDetailsComponent,
          selectedItem,
          this.windowConfigService.createConfig(LARGE, selectedItem.name),
        );
        break;
      }
      case 'DEAL': {
        let title: string = `${selectedItem.companyName}_${selectedItem.fundShortName}`;
        selectedItem.operation = 'profile';
        await this.overviewService
          .checkDealVisibility(selectedItem.id)
          .toPromise()
          .then((res) => {
            selectedItem.visibility = res.visibility;
          });
        if (selectedItem.visibility == DealVisibility.NONE) {
          this.confirmationDialogService.displayAlertModal('Sorry, you do not have permission to view details');
          return;
        }
        this.windowService.openWindowDeprecated(
          DealDetailsComponent,
          selectedItem,
          this.windowConfigService.createConfig(LARGE, title),
        );
        break;
      }
      case 'FUND': {
        this.windowService.openWindowDeprecated(
          FundDetailsComponent,
          { fund: selectedItem },
          this.windowConfigService.createConfig(FUND_DETAILS_CONFIG, selectedItem.name),
        );
        break;
      }
      case 'CONTACT': {
        this.pipelineService.getContactById(selectedItem.id).subscribe((crm) => {
          this.windowService.openWindowDeprecated(
            ContactDetailsComponent,
            crm,
            this.windowConfigService.createConfig(LARGE, `${crm.firstName} ${crm.lastName}`),
          );
        });
        break;
      }
      case 'FUNDRAISING': {
        let windowConf = { ...FUND_RAISING_OPPORTUNITY_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.addFROpportunity;
        this.fundRaisingOpportunityService.getFundRaisingById(selectedItem.id).subscribe((fr) => {
          fr.fundRaisingRelated = true;
          fr.fundRelated = true;
          fr.editMode = true;
          this.windowService.openWindowDeprecated(
            FundRaisingOverviewComponent,
            fr,
            this.windowConfigService.createConfig(windowConf, fr.fundName.name),
          );
        });
        break;
      }
      case 'SPV': {
        let windowConf = { ...SPV_DETAILS_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.editSPV;
        this.spvService.getSvpDetails(selectedItem.id).subscribe((spv) => {
          this.windowService.openWindowDeprecated(
            SpvDetailsComponent,
            spv,
            this.windowConfigService.createConfig(windowConf, spv.shortName),
          );
        });
        break;
      }
    }
  }

  openAllNotification() {
    this.windowService.setViewContainer(this.component);
    this.windowService.openWindowDeprecated(
      NotificationsListComponent,
      null,
      this.windowConfigService.createConfig(LARGE, 'Notifications'),
    );
  }

  delete(item: any) {
    var index = this.list.indexOf(item);
    this.list.splice(index, 1);
    this.notificationService.deleteNotifications(item.id).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Notification deleted',
      );
    });
  }

  constructConnectedUserFullName() {
    return this.notificationService.constructUsername();
  }

  logout() {
    let client: string = '';
    this.route.queryParams.subscribe((params) => {
      if (params['client']) {
        client = params['client'];
        console.log('Client détectéé :', client);
      }
    });
    var form = document.createElement('form');
    form.setAttribute('method', 'post');
    form.setAttribute('action', `${AppConstants.AUTH_BASE_URL}/logout-ws`);

    console.log(client);
    // Créer un champ hidden pour le paramètre "client"
    const clientInput = document.createElement('input');
    clientInput.setAttribute('type', 'hidden');
    clientInput.setAttribute('name', 'client');
    clientInput.setAttribute('value', client);
    form.appendChild(clientInput);

    document.body.appendChild(form);

    form.submit();
  }

  openMaximizedDealSnapshots() {
    this.windowService.setViewContainer(this.component);
    let data: any = {};
    let windowConf = { ...FULL_SCREEN };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.snapshotsByStatus;
    data.dealRelated = true;
    setTimeout(() => {
      this.windowService.openWindowDeprecated(
        SnapshotsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.DEAL_SNAPSHOTS_BY_STATUS),
      );
    }, 200);
  }

  exportTemplate(relatedTo: string) {
    ImportTemplateMap.TEMPLATE_MAP(this.templateImportService)
      .get(relatedTo)
      .pipe(switchMap((doc: Document) => this.templateImportService.downloadFile(doc.id)))
      .subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, `${relatedTo}.${HomeComponent.getTemplateVersion(relatedTo)}`);
      });
  }

  ngOnDestroy() {
    this.countTask.unsubscribe();
    this.notificationSubscription.unsubscribe();
  }

  downloadNoticeTemplate() {
    this.windowService
      .openWindowDeprecated(
        NoticeImportTemplateConfigurationComponent,
        null,
        this.windowConfigService.createConfig(NOTICE_TEMPLATE_CONFIG, 'Notice Template Configuration'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res: NoticeTemplateImportConfiguration) => {
          //res.fundId = this.data.fund.id;
          this.downloadNoticeTemplateDocument(res);
        });
      });
  }

  openMaximizedDashboardView(dashboard: DashboardLayout) {
    this.windowService.setViewContainer(this.component);

    this.windowService.openWindowDeprecated(
      DashboardViewComponent,
      { dashboardLayout: dashboard, isAutoOpenedInMainPage: true },
      this.windowConfigService.createConfig(FULL_SCREEN, dashboard.name),
    );
  }

  downloadNoticeTemplateDocument(data) {
    ImportTemplateMap.TEMPLATE_MAP(this.templateImportService, data)
      .get('Notice')
      .pipe(switchMap((doc: Document) => this.templateImportService.downloadFile(doc.id)))
      .subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, `Notice.xls`);
      });
  }

  saveCashflow(cashflow) {
    this.cashflowsService.saveCashflow(cashflow).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Cashflow saved",',
        'Success',
      );
    });
  }

  toggleQuickAdd() {
    this.quickAddDisplay = !this.quickAddDisplay;
    this.administrationDisplay = false;
    if (this.quickAddDisplay) {
      this.initQuickAdd();
    }
    console.log('from home.ts', this.visibilityData);
  }

  toggleAdministration() {
    this.administrationDisplay = !this.administrationDisplay;
    this.quickAddDisplay = false;
    if (this.administrationDisplay) {
      this.initAdministration();
    }
  }

  initQuickAdd() {
    this.sideMenuItems = [
      {
        label: this.translationData.USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW,
        items: [
          {
            label: this.translationData.USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW_NEW_DEAL,
            visible:
              this.hasPermission('addDeal') &&
              this.visibilityData.HOME.USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW_NEW_DEAL,
            command: (event) => {
              this.show('New Deal');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW_NEW_CONTACT,
            visible:
              this.hasPermission('addContact') &&
              this.visibilityData.HOME.USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW_NEW_CONTACT,
            command: (event) => {
              this.show('New Contact');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW_NEW_ACTIVITY,
            visible:
              this.hasPermission('addActivity') &&
              this.visibilityData.HOME.USERMANAGEMENT_MENU_QUICK_ADD_DEAL_FLOW_NEW_ACTIVITY,
            command: (event) => {
              this.show('New Activity');
            },
          },
        ],
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING,
        items: [
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_NEW_FUND_OPPORTUNITY,
            command: (event) => {
              this.show('New FR opportunity');
            },
            visible:
              this.hasPermission('addFundRaising') &&
              this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_NEW_FUND_OPPORTUNITY,
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_NEW_INVESTOR,
            command: (event) => {
              this.show('New Investor');
            },
            visible:
              this.hasPermission('addInvestor') &&
              this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_NEW_INVESTOR,
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_NEW_FUND,
            command: (event) => {
              this.show('New Fund');
            },
            visible: this.hasPermission('addFund') && this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_NEW_FUND,
          },
        ],
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING,
        items: [
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING_NEW_FUND_CASHFLOW,
            command: (event) => {
              this.show('New Fund Cashflow');
            },
            visible:
              this.hasPermission('addFundCashflow') &&
              this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING_NEW_FUND_CASHFLOW,
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING_NEW_ALERT,
            visible:
              this.hasPermission('addAlert') &&
              this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING_NEW_ALERT,
            command: (event) => {
              this.show('New Alert');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING_NEW_RECEIVABLE,
            command: (event) => {
              this.show('New Receivable');
            },
            visible:
              this.hasPermission('addReceivable') &&
              this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_PORTFOLIO_MONITORING_NEW_RECEIVABLE,
          },
        ],
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES,
        items: [
          //{ label: 'Deals & Companies', command: (event) => { this.exportTemplate('DealsAndCompanies') } },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_DEALFLOW,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_DEALFLOW,
            command: (event) => {
              this.exportTemplate('Deals');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_COMPANIES,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_COMPANIES,
            command: (event) => {
              this.exportTemplate('Companies');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_FUNDS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_FUNDS,
            command: (event) => {
              this.exportTemplate('Funds');
            },
          },
          /*           {
                        label: 'Financials', items: [
                          { label: 'Classic Financial', command: (event) => { this.exportTemplate('FinancialClassic') } },
                          { label: 'Banking Financial', command: (event) => { this.exportTemplate('FinancialBanking') } },
                          { label: 'Insurance Financial', command: (event) => { this.exportTemplate('FinancialInsurance') } }
                        ]
                      },
                      {
                        label: 'Impacts', items: [
                          { label: 'Classic Impact', command: (event) => { this.exportTemplate('ImpactClassic') } },
                          { label: 'Banking Impact', command: (event) => { this.exportTemplate('ImpactBanking') } },
                          { label: 'Insurance Impact', command: (event) => { this.exportTemplate('ImpactInsurance') } }
                        ]
                      }, */
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_INVESTORS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_INVESTORS,
            command: (event) => {
              this.exportTemplate('Investors');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_CONTACTS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_CONTACTS,
            command: (event) => {
              this.exportTemplate('Contacts');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_PORTFOLIO_CASHFLOWS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_PORTFOLIO_CASHFLOWS,
            command: (event) => {
              this.exportTemplate('PortfolioCashFlows');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_PORTFOLIO_VALUATIONS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_PORTFOLIO_VALUATIONS,
            command: (event) => {
              this.exportTemplate('PortfolioValuations');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_PORTFOLIO_LOANS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_PORTFOLIO_LOANS,
            command: (event) => {
              this.exportTemplate('PortfolioLoans');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_INVESTOR_LOANS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_INVESTOR_LOANS,
            command: (event) => {
              this.exportTemplate('InvestorLoans');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_CAP_TABLES,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_CAP_TABLES,
            command: (event) => {
              this.exportTemplate('CapTables');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_CAPITAL_CALLS,
            command: (event) => {
              this.exportTemplate('CapitalCallsAndDist');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_FUNDRAISING_IMPORT_TEMPLATES_NOTICE,
            command: (event) => {
              this.downloadNoticeTemplate();
            },
          },
        ],
      },
    ];
  }

  initAdministration() {
    this.sideMenuItems = [
      {
        label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT,
        visible:
          this.hasPermission('showUserManagementModule') &&
          this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT,
        items: [
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS_ERP,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS_ERP,
            command: (event) => {
              this.show('users');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS_INVESTOR_PORTAL,
            visible:
              this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS_INVESTOR_PORTAL,
            command: (event) => {
              this.show('investorPortal');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS_COMPANY_PORTAL,
            visible:
              this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCOUNTS_COMPANY_PORTAL,
            command: (event) => {
              this.show('companyPortal');
            },
          },
        ],
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCESS_RIGHTS,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ACCESS_RIGHTS,
        items: [
          {
            label: this.translationData.SIDEBAR_ACCESS_RIGHTS,
            visible: this.hasPermission('manageAccessRights') && this.visibilityData.HOME.SIDEBAR_ACCESS_RIGHTS,
            command: (event) => {
              this.show('Access Rights');
            },
          },
          // {
          //   label: this.translationData.CUSTOM_RULES,
          //   visible: this.visibilityData.HOME.CUSTOM_RULES,
          //   command: (event) => {
          //     this.show('Rules');
          //   },
          // },
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ROLES,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ROLES,
            items: [
              {
                label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ROLES_ROLES_LIST,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ROLES_ROLES_LIST,
                command: (event) => {
                  this.show('roles');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ROLES_USER_ASSIGNMENT,
                visible:
                  this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_ROLES_USER_ASSIGNMENT,

                command: (event) => {
                  this.show('userRole');
                },
              },
            ],
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PROFILES,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PROFILES,
            items: [
              {
                label:
                  this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PROFILES_COMPANY_PROFILE,
                visible:
                  this.visibilityData.HOME
                    .USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PROFILES_COMPANY_PROFILE,
                command: (event) => {
                  this.show('CompanyProfile');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PROFILES_USER_PROFILE,
                visible:
                  this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PROFILES_USER_PROFILE,
                command: (event) => {
                  this.show('UserProfile');
                },
              },
            ],
          },

          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_SETTINGS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_SETTINGS,

            command: (event) => {
              this.show('Behavioral Configuration');
            },
          },
          {
            label: 'Password Policy Settings',
            visible:
              this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_PASSWORD_POLICY_SETTINGS,

            command: (event) => {
              this.show('Password Policy Settings');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_IP_ADDRESS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_ACCESS_MANAGEMENT_IP_ADDRESS,
            command: (event) => {
              this.show('IP Adress Restrictions');
            },
          },
        ],
      },

      {
        label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS,
        visible:
          this.hasPermission('showParametersModule') &&
          this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS,
        items: [
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS_PARAMETERS_LIST,
            visible:
              this.hasPermission('showParametersModule') &&
              this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS_PARAMETERS_LIST,
            command: (event) => {
              this.show('parameter');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS_FIELDS_VISIBILITY,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS_FIELDS_VISIBILITY,
            command: (event) => {
              this.show('parametersConfiguration');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS_DISPLAY_CONFIGURATION,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_PARAMETERS_DISPLAY_CONFIGURATION,

            command: (event) => {
              this.show('displayConfiguration');
            },
          },
        ],
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_PLUGINS,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_PLUGINS,
        items: [
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_PLUGINS_OUTLOOK_PLUGIN,
            visible:
              this.hasPermission('showOutlookModule') &&
              this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_PLUGINS_OUTLOOK_PLUGIN,
            command: (event) => {
              this.show('outlook');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_PLUGINS_AFFINITY_PLUGIN,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_PLUGINS_AFFINITY_PLUGIN,
            command: (event) => {
              this.show('affinity');
            },
          },
        ],
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_FUND_TEAMS,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_FUND_TEAMS,

        items: [
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_FUND_TEAMS_TEAM_STRUCTURE,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_FUND_TEAMS_TEAM_STRUCTURE,
            command: (event) => {
              this.show('Fund Team');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_FUND_TEAMS_TEAM_EMAIL,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_FUND_TEAMS_TEAM_EMAIL,
            command: (event) => {
              this.show('Other Team');
            },
          },
        ],
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS,
        command: (event) => {},
        items: [
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS_WORKFLOW_EDITOR,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS_WORKFLOW_EDITOR,

            command: (event) => {
              this.show('workflowConfig');
            },
          },
          {
            label: this.processLabel,
            command: (event) => {
              this.show('Process Builder');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS_CHECKLIST_BUILDER,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_WORKFLOWS_CHECKLIST_BUILDER,
            command: (event) => {
              this.show('CHECKLIST_BUILDER');
            },
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_COMPANY_STATUS,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_COMPANY_STATUS,
            command: (event) => {
              this.show('companyStatus');
            },
          },
        ],
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_FORM_BUILDER,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_FORM_BUILDER,

        command: (event) => {
          this.show('formBuilderConfig');
        },
      },
      {
        label: `${this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_FORM_BUILDER_NEW}`,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_FORM_BUILDER_NEW,

        command: (event) => {
          this.show('formBuilderNewConfig');
        },
      },
      {
        label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_MAILING,
        visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_MAILING,
        command: (event) => {},
        items: [
          {
            label: this.translationData.USERMANAGEMENT_MENU_ADMINISTRATION_MAILING_TEMPLATE_LIST,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_MAILING_TEMPLATE_LIST,
            command: (event) => {
              this.show('customizedMailingTemplateList');
            },
          },
          {
            label: 'Notifications Mailing Templates',
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_MAILING_TEMPLATE_LIST,
            command: (event) => {
              this.show('notificationMailingTemplateList');
            },
          },
          {
            label: 'IMAP Configuration',
            visible: true, //this.visibilityData.HOME.USERMANAGEMENT_MENU_ADMINISTRATION_IMAP_CONFIG
            command: (event) => {
              this.show('imapConfiguration');
            },
          },
        ],
      },
      {
        label: this.translationData.AUDIT,
        visible: this.visibilityData.HOME.AUDIT,
        command: (event) => {},
        items: [
          {
            label: this.translationData.DELETED_ENTITIES,
            visible: this.visibilityData.HOME.DELETED_ENTITIES,
            command: (event) => {
              this.show('Deleted Entity');
            },
          },
        ],
      },

      {
        label: this.translationData.EXTERNAL_CALENDAR,
        visible: this.featureToggleService.isVisible('HOME.EXTERNAL_CALENDAR'),
        command: (event) => {
          this.show('external-Calendars');
        },
      },
      {
        label: this.translationData.API_3D_PARTY,
        visible: this.visibilityData.HOME.API_3D_PARTY,
        command: (event) => {},
        items: [
          {
            label: this.translationData.API_THIRD_PARTY.ADD_GOOGLE_ACCOUNT,
            visible: this.featureToggleService.isVisible('HOME.API_THIRD_PARTY.ADD_GOOGLE_ACCOUNT'),
            command: (event) => {
              this.show('Google-configurations-steps');
            },
          },
          {
            label: this.translationData.API_THIRD_PARTY.ADD_MICROSOFT_ACCOUNT,
            visible: this.featureToggleService.isVisible('HOME.API_THIRD_PARTY.ADD_MICROSOFT_ACCOUNT'),
            command: (event) => {
              this.show('Microsoft-configurations-steps');
            },
          },
          {
            label: this.translationData.API_THIRD_PARTY.ADD_ZOOM_ACCOUNT,
            visible: this.featureToggleService.isVisible('HOME.API_THIRD_PARTY.ADD_ZOOM_ACCOUNT'),
            command: (event) => {
              this.show('Zoom-configurations-steps');
            },
          },
          {
            label: 'Add Unlayer Configuraiton',
            visible: true,
            command: (event) => {
              this.show('unlayer-configurations-steps');
            },
          },
        ],
      },
    ];
  }

  closeSideBar() {
    this.quickAddDisplay = false;
    this.administrationDisplay = false;
  }

  initParameters() {
    this.parameterStorageService.updateParameters();
    // setInterval(() => {
    //   this.parameterStorageService.checkForUpdates();
    // }, 30 * 1000);
  }

  toggleSidebar() {
    this.collapsedSideBar = !this.collapsedSideBar;
  }

  refreshNotificationMenuItem() {
    this.notificationMenuItemsBar = [
      {
        label: '',
        icon: 'pi pi-th-large',
        items: [
          {
            label: `${this.translationData.NAVBAR_TASKS} ${
              this.tasksNumber > 0 ? `<span class="menu-item-badge">${this.tasksNumber}</span>` : ''
            }`,

            visible: this.visibilityData.HOME.NAVBAR_TASKS,
            command: (event) => {
              this.show('tasks');
            },
            icon: 'fa fa-calendar',
            escape: false,
          },
          {
            label: `${this.translationData.NAVBAR_MESSAGES} ${
              this.msgNumber > 0 ? `<span class="menu-item-badge">${this.msgNumber}</span>` : ''
            }`,
            visible: this.visibilityData.HOME.NAVBAR_MESSAGES,
            command: (event) => {
              this.show('messages');
            },
            icon: 'fas fa-envelope',
            escape: false,
          },
          {
            label: `${this.translationData.NAVBAR_ALERTS} ${
              this.alertNotificationsCount > 0
                ? `<span class="menu-item-badge">${this.alertNotificationsCount}</span>`
                : ''
            }`,
            visible: this.visibilityData.HOME.NAVBAR_ALERTS,
            command: (event) => {
              this.show('Alerts_menu');
            },
            icon: 'fas fa-flag',
            escape: false, // Allow HTML in the label
          },
          {
            label: this.translationData.USERMANAGEMENT_MENU_REPORTING,
            visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING,
            icon: 'pi pi-chart-bar',
            items: [
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_DEALS,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_DEALS,
                command: (event) => {
                  this.show('deals reporting');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_FUNDRAISING,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_FUNDRAISING,
                command: (event) => {
                  this.show('fund raising reporting');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_INVESTMENT_CASHFLOWS,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_INVESTMENT_CASHFLOWS,
                command: (event) => {
                  this.show('investment cashflows reporting');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_INVESTOR_CASHFLOWS,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_INVESTOR_CASHFLOWS,

                command: (event) => {
                  this.show('investor cashflows reporting');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_ESG_ACTION_PLANS,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_ESG_ACTION_PLANS,
                command: (event) => {
                  this.show('ESGActionPlan reporting');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_VARIOUS_DASHBOARDS,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_VARIOUS_DASHBOARDS,

                command: (event) => {
                  this.show('various dashboards');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_FINANCIALS,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_FINANCIALS,
                command: (event) => {
                  this.show('financials reporting');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_DASHBOARDS_LIST,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_DASHBOARDS_LIST,
                command: (event) => {
                  this.show('dashboard');
                },
              },
              {
                label: this.translationData.USERMANAGEMENT_MENU_REPORTING_MASS_MAILING,
                visible: this.visibilityData.HOME.USERMANAGEMENT_MENU_REPORTING_MASS_MAILING,

                command: (event) => {
                  this.show('mass mailing reporting');
                },
              },
            ],
          },
          {
            label: this.componentName.DASHBOARD,
            visible: this.visibilityData.COMPONENT_NAME.DASHBOARD,
            command: (event) => {
              this.show('power_BI');
            },
            icon: 'fas fa-chart-line',
          },
        ],
      },
    ];
  }

  lockScreen() {
    this.screenLockService.triggerScreenLock();
  }

  aiChatModule() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_MEDIA.Chat;
    this.windowService.openWindow(
      UploadSectionComponent,
      null,
      this.windowConfigService.createConfig(windowConf, 'ASK ME ABOUT YOUR DOCUMENT'),
    );
  }

  aiChartModule() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_MEDIA.Chat;
    this.windowService.openWindow(
      ChartSectionComponent,
      null,
      this.windowConfigService.createConfig(windowConf, 'AI CHART GENERATOR'),
    );
  }
  aiAssistantModule() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_MEDIA.Chat;
    this.windowService.openWindow(
      AssistantSectionComponent,
      null,
      this.windowConfigService.createConfig(windowConf, 'QUEST AI ASSISTANT'),
    );
  }

  aiReportingModule() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_MEDIA.Chat;
    this.windowService.openWindow(
      ReportingSectionComponent,
      null,
      this.windowConfigService.createConfig(windowConf, 'QUEST AI REPORTING'),
    );
  }

  private initPushNotification() {
    const serverEventHandler = (message) => {
      switch (message.type) {
        case 'newTask': {
          this.newTaskHandler(message);
          break;
        }
        case 'Import Notification': {
          this.importNotificationHandler(message);
          break;
        }
        case 'MailNotification': {
          this.mailNotificationHandler(message);
          break;
        }
        case 'Grant Import Notification': {
          this.importGrantNotificationHandler(message);
          break;
        }
        case 'New Message': {
          this.msgNotificationHandler(message);
          break;
        }
        case 'AlertNotification': {
          this.alertNotificationHandler(message);
          break;
        }
        case 'MonitoringAlert': {
          this.monitoringAlertNotificationHandler(message);
          break;
        }
        case 'ReminderNotification': {
          this.reminderNotificationHandler(message);
          break;
        }
        case 'NewMessage': {
          this.newChatMessageNotificationHandler(message);
          break;
        }
        case 'NewUserMentionGroupChat': {
          this.newMentionChatNotificationHandler(message);
          break;
        }
        case 'NewCommentForum': {
          this.newAnswerForumNotificationHandler(message);
          break;
        }
        case 'NewUserMentionForum': {
          this.newUserMentionForumNotificationHandler(message);
          break;
        }
        case 'newMessageReaction': {
          this.newMessageReactionNotification(message);
          break;
        }
        case 'NewAddedMemberNotification': {
          this.newAddedMemberNotification(message);
          break;
        }
        case 'NewDeleteMemberNotification': {
          this.newDeleteMemberNotification(message);
          break;
        }
        case 'NewDeletedMemberNotification': {
          this.newDeletedMemberNotification(message);
          break;
        }
        case 'NewLeftMemberNotification': {
          this.newLeftMemberNotification(message);
          break;
        }
        case 'NewMessageDeleted': {
          this.newChatMessageDeletedNotificationHandler(message);
          break;
        }
        case 'NewMemberNotification': {
          this.newMemberNotification(message);
          break;
        }
        case 'NewTaskNotification': {
          this.newTaskNotification(message);
          break;
        }
        default: {
          break;
        }
      }
    };
    this.pushNotificationService.listen(serverEventHandler);
    this.refreshNotificationMenuItem();
  }

  private alertNotificationHandler(message) {
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data,
      'Alert Notification',
    );
    this.alertNotificationsCount++;
    this.refreshNotificationMenuItem();
  }

  private reminderNotificationHandler(message) {
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data,
      'Reminder Notification',
    );
    this.alertNotificationsCount++;
    this.refreshNotificationMenuItem();
  }

  private monitoringAlertNotificationHandler(message) {
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data,
      'Monitoring Alert',
    );
    this.notificationService.getUnseenNotificationCount().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.tasksNumber + size}) ${document.title}`;
        this.notifSize = size;
      }
    });
  }

  private importNotificationHandler(message) {
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data,
      'Import Notification',
    );
    this.notificationService.getUnseenNotificationCount().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.tasksNumber + size}) ${document.title}`;
        this.notifSize = size;
      }
    });
  }

  private mailNotificationHandler(message) {
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data,
      'Mail Notification',
    );
    this.notifSize++;
  }

  private importGrantNotificationHandler(message) {
    console.log(message);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data.replace(/�/g, 'é'),
      'Importation du dossier',
    );
    this.notificationService.getUnseenNotificationCount().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.tasksNumber + size}) ${document.title}`;
        this.notifSize = size;
      }
    });
  }

  private msgNotificationHandler(message) {
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data,
      'New Message',
    );
    this.notificationService.getUnseenMessageCount().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.msgNumber + size}) ${document.title}`;
        this.msgSize = size;
      }
    });
  }

  private newChatMessageNotificationHandler(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      'New message Received',
      'New Message',
    );
    this.notificationService.getUnseenChatMessageCount().subscribe((size: number) => {
      if (size > 0) {
        this.countUnreadConversations = size;
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.chatMessagesSize + size}) ${document.title}`;
        this.chatMessagesSize = size;
      }
    });
    this.refreshNotificationMenuItem();
  }

  private newChatMessageDeletedNotificationHandler(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data,
      'New Message Deleted',
    );
    this.notificationService.getUnseenChatMessageCount().subscribe((size: number) => {
      if (size > 0) {
        this.countUnreadConversations = size;
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.chatMessagesSize + size}) ${document.title}`;
        this.chatMessagesSize = size;
      }
    });
  }

  private newMentionChatNotificationHandler(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      'You had mentioned on group discussion',
      'New Mention',
    );
    this.notificationService.getUnseenChatMentionCount().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.chatMentionsSize + size}) ${document.title}`;
        this.chatMentionsSize = size;
      }
    });
  }

  private newTaskHandler(message) {
    this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Info, message.data, 'New Task');
    this.taskService.getNewTasksCount().subscribe((newTaskCount: number) => {
      if (newTaskCount > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${newTaskCount + this.notifSize}) ${document.title}`;
        this.tasksNumber = newTaskCount;
        this.refreshNotificationMenuItem();
      }
    });
  }

  private initUnseenTasks() {
    this.countTask = this.notificationService.getTasksNumber().subscribe((tasksNumber) => {
      this.tasksNumber = tasksNumber;
      this.refreshNotificationMenuItem();
      if (document.title.indexOf(')') > 0) {
        document.title = document.title.substring(document.title.indexOf(')') + 2);
      }
    });
    this.taskService.getNewTasksCount().subscribe((newTaskCount: number) => {
      this.tasksNumber = newTaskCount;
      this.refreshNotificationMenuItem();
    });
  }

  private initUnseenMsg() {
    this.countMsg = this.notificationService.getMsgNumber().subscribe((tasksNumber) => {
      this.msgSize = tasksNumber;
      if (document.title.indexOf(')') > 0) {
        document.title = document.title.substring(document.title.indexOf(')') + 2);
      }
    });
    this.notificationService.getUnseenMessageCount().subscribe((newTaskCount: number) => {
      this.msgSize = newTaskCount;
    });
  }

  private initUnseenChatMessage() {
    this.countChatMessages = this.notificationService.getChatMessagesNumber().subscribe((chatMessagesNumber) => {
      this.chatMessagesSize = chatMessagesNumber;
      this.countUnreadConversations = chatMessagesNumber;
      if (document.title.indexOf(')') > 0) {
        document.title = document.title.substring(document.title.indexOf(')') + 2);
      }
    });
    this.notificationService.getUnseenChatMessageCount().subscribe((newChatMessagesCount: number) => {
      this.chatMessagesSize = newChatMessagesCount;
    });
  }

  private initUnseenChatMentions() {
    this.countChatMessages = this.notificationService.getChatMentionsNumber().subscribe((chatMessagesNumber) => {
      this.chatMentionsSize = chatMessagesNumber;
      if (document.title.indexOf(')') > 0) {
        document.title = document.title.substring(document.title.indexOf(')') + 2);
      }
    });
    this.notificationService.getUnseenChatMentionCount().subscribe((newChatMessagesCount: number) => {
      this.chatMentionsSize = newChatMessagesCount;
    });
  }

  private newAnswerForumNotificationHandler(message) {
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message?.data,
      'New Forum Comment',
    );
    this.notificationService.getNewAnswerCount().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.answersForum + size}) ${document.title}`;
        this.answersForum = size;
      }
    });
  }

  private newUserMentionForumNotificationHandler(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      'New Mention',
      'New mention',
    );
    this.notificationService.getNewUserMentionCount().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.answersForum + size}) ${document.title}`;
        this.answersForum = size;
      }
    });
  }

  private newMessageReactionNotification(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data + this.translationData.MESSAGE_REACTION,
      'Notification',
    );
    this.notificationService.getChatMessagesNumber().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.chatMessagesSize + size}) ${document.title}`;
        this.chatMessagesSize = size;
      }
    });
  }

  private newAddedMemberNotification(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      this.translationData.ADD_MEMBER_CHAT,
      'Notification',
    );
    this.notificationService.getChatMessagesNumber().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.chatMessagesSize + size}) ${document.title}`;
        this.chatMessagesSize = size;
      }
    });
  }

  private newDeletedMemberNotification(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      this.translationData.DELETED_MEMBER_CHAT,
      'Notification',
    );
    this.notificationService.getChatMessagesNumber().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.chatMessagesSize + size}) ${document.title}`;
        this.chatMessagesSize = size;
      }
    });
  }

  private newDeleteMemberNotification(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data + this.translationData.DELETE_MEMBER_CHAT,
      'Notification',
    );
    this.notificationService.getChatMessagesNumber().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.chatMessagesSize + size}) ${document.title}`;
        this.chatMessagesSize = size;
      }
    });
  }

  private newLeftMemberNotification(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data + this.translationData.LEFT_MEMBER_CHAT,
      'Notification',
    );
    this.notificationService.getChatMessagesNumber().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.chatMessagesSize + size}) ${document.title}`;
        this.chatMessagesSize = size;
      }
    });
  }

  private newTaskNotification(message) {
    this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Info, message.data, 'New Task');
    this.notifSize++;
    if (document.title.indexOf(')') > 0) {
      document.title = document.title.substring(document.title.indexOf(')') + 2);
    }
    document.title = `(${this.notifSize}) ${document.title}`;
  }

  private newMemberNotification(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data + this.translationData.NEW_MEMBER_CHAT,
      'Notification',
    );
    this.notificationService.getChatMessagesNumber().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.chatMessagesSize + size}) ${document.title}`;
        this.chatMessagesSize = size;
      }
    });
  }
}
