import { Injectable } from '@angular/core';
import { TableConfig as CrmConfig } from '../../crm-contact/crm-contacts.config';
import { TranslateService } from '@ngx-translate/core';
import { TableColumnEditorBackendService } from './table-column-editor-backend.service';
import { TableConfig as DealConfig } from '../../deal/deal.config';
import { TableConfig as CommitteeConfig } from '../../committee-meeting/committee-config';
import { TableConfig as CompanyConfig } from '../../company/company.config';
import { TableConfig as FundRaisingConfig } from '../../fund-raising-opportunity/fund-raising-opportunity.config';
import { TableConfig as InvestorConfig } from '../../investors/investors.config';
import { TableConfig as ESGConfig } from '../../esg/components/esg/esg-config';
import { TableConfig as MissionConfig } from '../../mission-request/missionRequest.config';
import { TableConfig as DocumentConfig } from '../../documents/quest-documents-list.config';
import { TableConfig as ReceivableConfig } from '../../receivables/receivable-config';
import { TableConfig as CashFlowConfig } from '../../investment-cashflows/cashflow-config';
import { TableConfig as CapitalConfig } from '../../capital-calls-distributions/capital-call-distribution.config';
import { ComponentIdentifierForVisibilityEnum, TableVisibilityPropertiesDto } from 'models-lib';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';
import { TableConfig as AlertConfig } from '../../alerts/alerts-config';
import { TableConfig as FeesConfig } from '../../fees/fees-config';
import { TableConfig as SPVTableConfig, TableConfig as PortfolioConfig } from '../../portfolio/portfolio.config';
import { TableConfig as LoanConfig } from '../../loans/loans-config';
import { TableConfig as FundConfig } from '../../fund/fund.config';
import { TableConfig as CompanyPortfolio } from '../../portfolio-company/portfolio-company.config';
import { TableColumnEsgInitializer } from '../../esg/services/table-columun-esg-initializer.service';
import { TableColumnProfileService } from '../../profile/services/table-column-profile.service';
import { TableColumnPreValidation } from '../../tasks/services/table-column-pre-validation';
import { TableColumnRoleService } from '../../user-management/services/tableColumnRoleService';
import { TableColumnShareholdingService } from '../../shareholders-and-governance/services/table-column-shareholding.service';
import { TableColumnExitService } from '../../exit/services/table-column-exit.service';
import { TableColumnsProcessBuilderService } from '../../process-builder/services/table-columns-process-builder.service';
import { TableColumnMassMailingService } from '../../crm-mailing/services/template/table-column-mass-mailing.service';
import { TableColumnsTeamsMailsService } from '../../user-management/services/table-columns-teams-mail';
import { TableColumnCheckListBuilder } from '../../custom-checklist-builder/services/table-column-check-list-builder';
import { TableColumnPhaseHistoryService } from '../../pipeline/services/table-column-phase-history.service';
import { TableAssociatedDealService } from '../../pipeline/services/table-column-associated-deal.service';
import { TableColumnTeamStructureService } from '../../workflow/services/table-column-team-structure.service';
import { TableColumnUploadFileService } from '../../../../../ngerp-libraries/projects/utils-lib/src/lib/upload-file/services/table-column-upload-file.service';
import { TableColumnCommitteeService } from '../../shareholders-and-governance/services/table-column-committe.service';
import { TableColumnsWorkflowStatusService } from '../../config-history/services/table-columns-workflow-status.service';
import { QTableConfig } from '../../deliverables/QTableConfig';
import { ConfigHistoryService } from '../../config-history/services/config-history.service';
import { TableColumnOtherAddressService } from '../../utils/services/table-column-other-address.service';
import { TableColumnWorkflowListService } from '../../workflow/services/table-column-workflow-list.service';
import { TableConfig as ValuationConfig } from '../../valuation/valuation-config';
import { TableConfig as EventConfig } from '../../events/events-config';
import { TableConfig as InstrumentConfig } from '../../instruments/instrument-config';
import { TableConfig } from '../../crm-activity/crm-activity.config';
import { CashflowFieldsService } from '../../investment-cashflows/services/cashflow-fields.service';

@Injectable({
  providedIn: 'root',
})
export class TableColumnInitializerService {
  tableColumnInitializer: TableVisibilityPropertiesDto[] = [];

  constructor(
    private translateService: TranslateService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private featureToggleService: FeatureToggleService,
    private cashflowFieldsService: CashflowFieldsService,
  ) {}

  async initAllTableColumns() {
    this.initUploadDocument();
    this.initializeMissionRequestTableColumnConfig();
    this.initializeCapitalCallsTableColumnConfig();
    this.initializeFundRaisingTableColumnConfig();
    this.initializeReceivableTableColumnConfig();
    this.initializeCommitteeTableColumnConfig();
    this.initializeDocumentsTableColumnConfig();
    this.initializeFundDocumentsTableColumnConfig();
    this.initializeCompaniesTableColumnConfig();
    this.initializeInvestorTableColumnConfig();
    this.initializeEsgOtherTableColumnConfig();
    await this.initializeCashFlowTableColumnConfig();
    this.initializeVehicleTableColumnConfig();
    this.initializeContactTableColumnConfig();
    this.initializeMissionTableColumnConfig();
    this.initializeAlertTableColumnConfig();
    this.initializePortfolioColumnConfig();
    this.initializeDealTableColumnConfig();
    this.initializeWatchListColumnConfig();
    this.initializeFeesColumnConfig();
    this.initializeLoanColumnConfig();
    this.initializeFundColumnConfig();
    this.initStableEnhancement();
    this.initStableCertification();
    this.initStableIncidentAccident();
    this.initStableVisitHistory();
    this.initStableUserProfile();
    this.initStableCompanyProfile();
    this.initUserPreValidation();
    this.initCompanyPreValidation();
    this.initRole();
    this.initAffiliate();
    this.initExit();
    this.initProcessBuilder();
    this.initMassMailing();
    this.initTeamsMailing();
    this.initCheckListBuilder();
    this.initPhaseHistory();
    this.initAssociatedDeals();
    this.initTeamStructure();
    this.initCommitteeTableColumns();
    this.initWorkFlowStatus();
    this.initDeliverableTasks();
    this.initWorkflowConfig();
    this.initOtherAddress();
    this.initTableColumnWorkflowList();
    this.initTableColumnForValuation();
    this.initEvents();
    this.initSpv();
    this.initInstruments();
    this.initContactActivities();
    this.initFundRaisingActivities();
    return this.tableColumnEditorBackendService.initAllTableColumns(this.tableColumnInitializer);
  }

  initializeContactTableColumnConfig() {
    let tableColumns = CrmConfig.getContactsTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.CONTACT,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeDealTableColumnConfig() {
    let tableColumns = DealConfig.getDealsTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.DEALS,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeCommitteeTableColumnConfig() {
    let tableColumns = CommitteeConfig.getCommitteeTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.COMMITTEE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeCompaniesTableColumnConfig() {
    let tableColumns = CompanyConfig.getNewCompaniesTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.COMPANIES,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeFundRaisingTableColumnConfig() {
    let tableColumns = FundRaisingConfig.getFundRaisingTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.FUNDRAISING,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeEsgOtherTableColumnConfig() {
    let tableColumns = ESGConfig.getOtherActionPlansTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.ESGACTIONPLANOTHERS,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeInvestorTableColumnConfig() {
    let tableColumns = InvestorConfig.getInvestorsTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.INVESTOR,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeVehicleTableColumnConfig() {
    let tableColumns = InvestorConfig.getInvestorVehiclesTableColumns(this.translateService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.VEHICLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeMissionTableColumnConfig() {
    let tableColumns = MissionConfig.getMissionTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.MISSION,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeMissionRequestTableColumnConfig() {
    let tableColumns = MissionConfig.getMissionRequestTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.MISSIONREQUEST,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeDocumentsTableColumnConfig() {
    let tableColumns = DocumentConfig.getDocumentsTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.DOCUMENT,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initializeFundDocumentsTableColumnConfig() {
    let tableColumns = DocumentConfig.getFundDocumentsTableColumns(this.translateService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.FUNDDOCUMENT,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeReceivableTableColumnConfig() {
    let tableColumns = ReceivableConfig.getReceivableTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.RECEIVABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  async initializeCashFlowTableColumnConfig() {
    let tableColumns = await CashFlowConfig.getCashflowGlobalTable(
      this.featureToggleService,
      this.cashflowFieldsService,
    );
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.CASHFLOW,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeCapitalCallsTableColumnConfig() {
    let tableColumns = CapitalConfig.getCCDTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.CAPITALCALLS,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeAlertTableColumnConfig() {
    let tableColumns = AlertConfig.getAlertsTableColumns(this.translateService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.ALERT,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeFeesColumnConfig() {
    let tableColumns = FeesConfig.getGlobalFeesTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.FEES,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeWatchListColumnConfig() {
    let tableColumns = PortfolioConfig.getWatchListTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.WATCHLIST,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeLoanColumnConfig() {
    let tableColumns = LoanConfig.getLoanTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.LOAN,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializeFundColumnConfig() {
    let tableColumns = FundConfig.getActiveFundsTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.FUND,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initializePortfolioColumnConfig() {
    let tableColumns = CompanyPortfolio.getPortfolioTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.PORTFOLIO,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initStableEnhancement() {
    let tableColumns = TableColumnEsgInitializer.getEnhancementTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.ENHANCEMENT_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initStableCertification() {
    let tableColumns = TableColumnEsgInitializer.getCertificationsTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.CERTIFICATION_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initStableIncidentAccident() {
    let tableColumns = TableColumnEsgInitializer.getIncidentTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.INCIDENT_ACCIDENT_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initStableVisitHistory() {
    let tableColumns = TableColumnEsgInitializer.getVisitHistoryTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.VISIT_HISTORY_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initStableUserProfile() {
    let tableColumns = TableColumnProfileService.getUserTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.USER_PROFILE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initStableCompanyProfile() {
    let tableColumns = TableColumnProfileService.getCompanyTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.COMPANY_PROFILE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initUserPreValidation() {
    let tableColumns = TableColumnPreValidation.getUserTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.USER_PRE_VALIDATION_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initCompanyPreValidation() {
    let tableColumns = TableColumnPreValidation.getCompanyTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.COMPANY_PRE_VALIDATION_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initRole() {
    let tableColumns = TableColumnRoleService.getTableColumnRole();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.ROLE_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initAffiliate() {
    let tableColumns = TableColumnShareholdingService.getAffiliateTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.AFFILIATE_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initExit() {
    let tableColumns = TableColumnExitService.getExitTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.Exit_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initProcessBuilder() {
    let tableColumns = TableColumnsProcessBuilderService.getTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.PROCESS_BUILDER_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initMassMailing() {
    let tableColumns = TableColumnMassMailingService.getMassMailingTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.MASS_MAILING_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initTeamsMailing() {
    let tableColumns = TableColumnsTeamsMailsService.getTableColumnsTeamsMails();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.TEAMS_MAILING_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initCheckListBuilder() {
    let tableColumns = TableColumnCheckListBuilder.getCheckListBuilderTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.CHECK_LIST_BUILDER_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initPhaseHistory() {
    let tableColumns = TableColumnPhaseHistoryService.getPhaseHistoryTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.PHASE_HISTORY_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initAssociatedDeals() {
    let tableColumns = TableAssociatedDealService.getAssociatedDealColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.ASSOCIATED_DEALS_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initTeamStructure() {
    let tableColumns = TableColumnTeamStructureService.getTableColumnTeamStructure();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.TEAM_STRUCTURE_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initUploadDocument() {
    let tableColumns = TableColumnUploadFileService.getTableColumnUploadFileServer();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.DOCUMENT_UPLOAD_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initCommitteeTableColumns() {
    let tableColumns = TableColumnCommitteeService.getCommitteeTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.COMMITTEE_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initWorkFlowStatus() {
    let tableColumns = TableColumnsWorkflowStatusService.getColumnsWorkflowStatus();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.WORKFLOW_STATUS_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initDeliverableTasks() {
    let tableColumns = QTableConfig.getDeliverableTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.DELIVERABLE_TASK,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initWorkflowConfig() {
    let tableColumns = ConfigHistoryService.getTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.WORKFLOW_CONFIG,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initOtherAddress() {
    let tableColumns = TableColumnOtherAddressService.getTableColumnOtherAddress();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.OTHER_DETAILS_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initTableColumnWorkflowList() {
    let tableColumns = TableColumnWorkflowListService.getTableColumns();
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.WORKFLOW_LIST_STABLE,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
  initTableColumnForValuation() {
    let tableColumns = ValuationConfig.getGlobalTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.VALUATION,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initEvents() {
    let tableColumns = EventConfig.getEventTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.EVENTS,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initSpv() {
    let tableColumns = SPVTableConfig.getSpvTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.SPV,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initInstruments() {
    let tableColumns = InstrumentConfig.getInstrumentTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.INSTRUMENTS,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initContactActivities() {
    let tableColumns = TableConfig.getActivityTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.CONTACT_ACTIVITY,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }

  initFundRaisingActivities() {
    let tableColumns = TableConfig.getFundRaisingActivityTableColumns(this.featureToggleService);
    let dynamicTableProperties = this.tableColumnEditorBackendService.getTableColumnTemplateInitializer(
      ComponentIdentifierForVisibilityEnum.FUNDRAISING_ACTIVITIES,
      tableColumns,
    );
    this.tableColumnInitializer.push(dynamicTableProperties);
  }
}
