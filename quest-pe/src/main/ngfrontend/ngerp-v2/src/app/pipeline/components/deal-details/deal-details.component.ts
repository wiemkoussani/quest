import { TranslateService } from '@ngx-translate/core';
import {
  ChangeDetectorRef,
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  ElementRef,
  EventEmitter,
  OnDestroy,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { PipelineService } from '../../services/pipeline.service';
import { ProfileComponent } from 'src/app/pipeline/components/deal-details/profile/profile.component';
import { ExitComponent } from './exit/exit.component';
import { MenuItem } from 'primeng/api';
import { TeamComponent } from '../../../team/components/team/team.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { ConfirmationDialogService, Util, WindowConfigService, WindowService } from 'window-lib';
import { FeesComponent } from '../../../fees/components/fees/fees.component';
import { CashflowsListComponent } from 'src/app/investment-cashflows/components/cashflows-list/cashflows-list.component';
import { Cashflow } from 'src/app/investment-cashflows/models/cashflow';
import { ChecklistsWindowComponent } from 'src/app/checklists/components/checklists-window/checklists-window.component';
import { DealOverview } from 'src/app/pipeline/models/deal-overview';
import { DealShortcut } from '../../models/deal-shortcut';
import { DealProfileActiveViewService } from '../../services/deal-profile-active-view.service';
import { DealOverviewIndicatorsDialogComponent } from './profile/deal-overview-indicators-dialog/deal-overview-indicators-dialog.component';
import { DealProcessComponent } from './deal-process/deal-process.component';
import { CompanyMetricsComponent } from 'src/app/deliverables/components/company-metrics/company-metrics.component';
import { ProcessInstanceService } from '../../services/process-instance.service';
import { Observable, Subject, Subscription } from 'rxjs';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { LoansListComponent } from 'src/app/loans/components/loans-list/loans-list.component';
import { DealCompanyOverviewService } from '../../services/deal-company-overview.service';
import { OverviewFieldsState } from '../../models/overview-fields-state';
import { isNil } from 'lodash';
import {
  AfricinvestEntity,
  CustomModuleFormDetails,
  CustomSectionDetails,
  DealVisibility,
  DocumentLinkedToEnum,
  FieldConfigurationShortcut,
  NotificationStatusEnum,
  OverviewFieldsConfigurationsMap,
} from 'models-lib';
import { DealService } from 'src/app/deal/services/deal.service';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { takeUntil } from 'rxjs/operators';
import { CommitteeListComponent } from 'src/app/committee-meeting/components/committee-list/committee-list.component';
import { OperationByRoleComponent } from 'src/app/role-access-management/components/operation-by-role/operation-by-role.component';
import { DealNameDto } from '../../models/deal-name-dto';
import { AuditComponent, handleSidebarItemsFocus, OverviewFieldsUtilService } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { DealCompanyDashboardComponent } from './profile/deal-company-dashboard/deal-company-dashboard.component';
import { ActionPlanComponent } from '../../../esg/components/esg/action-plan/action-plan.component';
import { FollowUpListComponent } from '../../../committee-meeting/components/profile/follow-up-list/follow-up-list.component';
import { AuditsService } from '../../../utils/services/audits.service';
import { DealDetailsHeaderComponent } from './deal-details-header/deal-details-header.component';
import { DealCompanyOverview } from '../../models/deal-company-overview';
import { CONFIG } from 'src/environments/overviewFieldsConfig';
import { EditMainInformationsComponent } from './profile/overview-sections/edit-main-informations/edit-main-informations.component';
import { ADD_ACTIVITY_CONFIG } from 'src/app/crm-activity/crm-activity.config';
import { ActivitiesMeetingsComponent } from './profile/activities-meetings/activities-meetings.component';
import { StakeholderComponent } from './profile/stakeholder/stakeholder.component';
import { RelatedDealsComponent } from './profile/related-deals/related-deals.component';
import { ShareholdingGovernanceOverviewComponent } from '../../../shareholders-and-governance/components/shareholding-governance-overview/shareholding-governance-overview.component';
import { CoInvestorsComponent } from '../../../co-investors/components/co-investors/co-investors.component';
import { PhaseHistoryComponent } from './profile/phase-history/phase-history.component';
import { DocumentsListComponent } from '../../../documents/components/documents-list/documents-list.component';
import { OVERVIEW_INDICATORS_CONFIG } from '../../pipeline.config';
import { AlertsComponent } from '../../../alerts/components/alerts/alerts.component';
import { ReceivablesComponent } from '../../../receivables/components/receivables/receivables.component';
import { PlannedProcessComponent } from './deal-process/planned-process/planned-process.component';
import { ExtraProcessComponent } from './deal-process/extra-process/extra-process.component';
import { ImpactDataComponent } from '../../../esg/components/esg/impact-data/impact-data.component';
import { EsgWindowComponent } from '../../../esg/components/esg/esg-window/esg-window.component';
import { CompanyMonitoringComponent } from '../../../company/components/company-monitoring/company-monitoring.component';
import { DealKeyContactsComponent } from './profile/deal-key-contacts/deal-key-contacts.component';

import { MenuItemConfig } from '../../../utils/models/menu-item-config';
import { OverviewService } from '../../services/overview.service';
import { DealFinancialStructureComponent } from './profile/deal-financial-structure/deal-financial-structure.component';
import { DealCompanyDashboardSnapComponent } from './profile/deal-company-dashboard-snap/deal-company-dashboard-snap.component';
import { DealCompanyDashboardContainerComponent } from './profile/deal-company-dashboard-container/deal-company-dashboard-container.component';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { PostDetailComponent } from 'src/app/forum/components/post-detail/post-detail.component';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { LoanCategoryEnum } from 'src/app/loans/models/LoanCategoryEnum';
import { InstrumentListComponent } from 'src/app/instruments/components/instrument-list/instrument-list.component';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { CustomDynamicSectionComponent } from 'form-builder-lib';
import { DealFinancialsComponent } from './deal-financials/deal-financials.component';
import { PositionFieldsComponent } from 'src/app/investment-cashflows/components/position-fields/position-fields.component';
import { ActivityFollowUpListComponent } from 'src/app/follow-up/components/follow-up-list/follow-up-list.component';
import { PositionService } from '../../../investment-cashflows/services/position.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { DocumentSourceDto } from 'src/app/documents/models/documentSourceDto';
import { DocumentsService } from 'src/app/documents/services/documents.service';

@Component({
  selector: 'app-dealDetailsComponent',
  templateUrl: './deal-details.component.html',
  styleUrls: ['./deal-details.component.css'],
})
export class DealDetailsComponent extends AuditComponent implements OnInit, OnDestroy {
  @ViewChild('Container', { read: ViewContainerRef, static: false }) container: ViewContainerRef;
  @ViewChild('menu', { read: ElementRef }) menu: ElementRef;

  @Output() closeEvent: EventEmitter<any> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();

  LoadViewByIndexMap: Map<number, any> = new Map();
  workflowHidden: boolean = true;
  dealShortcut: DealShortcut = new DealShortcut();
  deal: DealOverview = new DealOverview();
  workflowDetails: DealOverview;
  subscriptions = new Subscription();
  overviewFieldsByStatus: any[];
  overviewFieldsState: OverviewFieldsState = new OverviewFieldsState();
  overviewFieldsConfiguration: Map<string, string>;
  hasUpdateAccess: boolean = true;
  currentStatusFieldsConfig: FieldConfigurationShortcut[];
  translateDealItems: any;
  translateDeal: any;
  items: MenuItem[] = [];
  selectedItem: MenuItem = null;
  menuItemsMap: Map<string, MenuItemConfig> = new Map<string, MenuItemConfig>();
  activeItem: MenuItem = null;
  refreshDealDetailsEvent = new EventEmitter();
  destroyed$: Subject<{}> = new Subject();
  canDeleteDeal: boolean = false;
  revisionId;
  dealOverview: DealCompanyOverview = new DealCompanyOverview();
  configurableKeyDatesFieldsMap: Map<any, any> = new Map();
  componentName: any;
  keyDates = [];
  accessRightsViewSet: any[] = [];
  accessRightsEditSet: any[] = [];
  permissionLevel: number;
  customFormModuleDetails: CustomModuleFormDetails;
  isOwner: boolean = false;
  esgCustomFormModuleDetails: CustomModuleFormDetails;
  stakeholderCustomFormModuleDetails: CustomModuleFormDetails;
  shareholderCustomFormModuleDetails: CustomModuleFormDetails;
  committeeMemberCustomFormModuleDetails: CustomModuleFormDetails;
  isLoading: boolean = true;
  relatedTo: any;
  documentSources: any[] = [];
  constructor(
    sharedService: SharedAuditService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private windowConfigService: WindowConfigService,
    private pipelineService: PipelineService,
    private cd: ChangeDetectorRef,
    private moduleLoadService: ModuleLoadService,
    private processInstanceService: ProcessInstanceService,
    public featureToggleService: FeatureToggleService,
    public positionService: PositionService,
    private auditsService: AuditsService,
    private overviewFieldsUtilService: OverviewFieldsUtilService,
    private formBuilderService: FormBuilderService,
    public searchService: SearchService,
    public documentService: DocumentsService,
    private confirmationDialogService?: ConfirmationDialogService,
    private overviewActiveService?: DealProfileActiveViewService,
    private windowService?: WindowService,
    private globalMessageService?: GlobalMessageService,
    private dealCompanyOverviewService?: DealCompanyOverviewService,
    private overviewService?: OverviewService,
    public dealService?: DealService,
    public globalDeleteService?: GlobalDeleteService,
    private permissionService?: PermissionService,
    private translateService?: TranslateService,
    private accessRightService?: AccessRightsService,
  ) {
    super(sharedService);
    this.headerComponent = DealDetailsHeaderComponent;

    this.overviewFieldsConfiguration = OverviewFieldsConfigurationsMap.FieldLABELTOPROPERTY;

    translateService.get(['DEAL', 'RECEIVABLE', 'ALERT', 'WORKFLOW', 'ESG']).subscribe((res) => {
      this.translateDealItems = res;
    });
  }

  async ngOnInit() {
    await this.getCustomModulesInfo();
    await this.loadRightAccessConfiguration();
    await this.loadDealOverview().then(() => {
      if (!this.hasRelatedFund() && this.checkIfDealHasInPortfolioConcreteStatus()) {
        this.displayAlertPopUp(this.translateDealItems.ALERT.REQUIRED_FUND_PORTFOLIO);
      }
    });

    await this.getDealDocumentSources();
    const { id } = this.data.operation == 'profile' ? this.data : this.data.deal;
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.loadFirstView(this.data.operation);
    this.populateSideBar();
    this.getDealShortcut();
    await this.dealCompanyOverviewService
      .checkDealOwner(id)
      .toPromise()
      .then((res) => {
        this.isOwner = res.isOwner;
        if (!res.isOwner) {
          this.items.filter((item) => item.label == 'Access Rights').map((itm) => (itm.visible = false));
        }
      });
    await this.dealCompanyOverviewService
      .hasUpdateAccess(id)
      .toPromise()
      .then((res) => {
        this.hasUpdateAccess = res.hasUpdateOperationAccess;
      });
    this.subscriptions.add(this.processInstanceService.$refreshProcess.subscribe(() => this.getWorkflowDetails()));
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.closeEvent.emit();
      });
    handleSidebarItemsFocus();
    MenuItemConfig.openMenu(this.menu);
    await this.initRelatedTo();
  }
  onDealUpdate(updatedDeal) {
    this.dataChangeEvent.emit(updatedDeal);
  }
  getDealDocumentSources() {
    let sourceRelated = new DocumentSourceDto('DEAL', null);
    this.documentService.getDocumentsSources(sourceRelated).subscribe((res) => {
      console.log(res);
      this.documentSources = res;
    });
  }
  initRelatedTo() {
    let ids = [];
    if (this.deal && this.deal.company) ids.push(this.deal?.company?.id);
    if (this.deal && this.deal.fund) ids.push(this.deal?.fund?.id);
    this.searchService.getEntitiesByIds(ids).subscribe((res) => {
      this.relatedTo = res;
    });
  }
  checkIfDealHasInPortfolioConcreteStatus(): boolean {
    const relatedStatus = this.dealOverview?.dealStatusDto?.relatedConcreteStatus.toString();
    return relatedStatus == 'IN_PORTFOLIO';
  }

  displayAlertPopUp(message: string) {
    this.confirmationDialogService.displayAlertModal(message);
  }

  hasRelatedFund(): boolean {
    return !isNil(this.dealOverview?.fund);
  }

  async loadRightAccessConfiguration() {
    if (this.data.viewSet) {
      this.accessRightsViewSet = this.data.viewSet;
      this.accessRightsEditSet = this.data.editSet;
      this.permissionLevel = this.data.level;
    } else {
      let res = await this.getPrivilegeSets().toPromise();
      this.accessRightsViewSet = res.viewSet;
      this.accessRightsEditSet = res.editSet;
      this.permissionLevel = res.level;
    }
  }

  populateSideBar() {
    let profileItems: MenuItemConfig[] = [
      new MenuItemConfig(
        'overviewTab',
        this.translateDealItems.DEAL.DEAL_ITEMS.OVERVIEW,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.OVERVIEW'),
        false,
        '',
        () => this.insertOverviewComponent(),
      ),
      new MenuItemConfig(
        'overviewNewTab',
        this.translateDealItems.DEAL.DEAL_ITEMS.NEW_OVERVIEW,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.NEW_OVERVIEW'),
        false,
        '',
        () => this.insertDealOverviewContainer(),
      ),
      new MenuItemConfig(
        'activitieSTAB',
        this.translateDealItems.DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS'),
        false,
        '',
        () => this.injectActivitiesMeetingComponent(),
      ),
      new MenuItemConfig(
        'ContactSTab',
        this.translateDealItems.DEAL.DEAL_ITEMS.KEY_CONTACT,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.KEY_CONTACT'),
        false,
        '',
        () => this.injectContactComponent(),
      ),
      new MenuItemConfig(
        'stakeholdersTab',
        this.translateDealItems.DEAL.STAKEHOLDERS,
        false,
        this.featureToggleService.isVisible('DEAL.STAKEHOLDERS'),
        false,
        '',
        () => this.injectStakeholdersComponent(),
      ),
      new MenuItemConfig(
        'reltaedDealTab',
        this.translateDealItems.DEAL.RELATED_DEALS_TITLE,
        false,
        this.featureToggleService.isVisible('DEAL.RELATED_DEALS_TITLE'),
        false,
        '',
        () => this.injectRelatedDealsComponent(),
      ),
      new MenuItemConfig(
        'sharholdersTab',
        this.translateDealItems.DEAL.DEAL_ITEMS.SHAREHOLDERS_AND_GOVERNANCE,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.SHAREHOLDERS_AND_GOVERNANCE'),
        false,
        '',
        () => this.injectShareholdersComponent(),
      ),
      new MenuItemConfig(
        'CoInvestorTab',
        this.translateDealItems.DEAL.DEAL_ITEMS.CO_INVESTORS,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.CO_INVESTORS'),
        false,
        '',
        () => this.injectCoInvestorComponent(),
      ),
      new MenuItemConfig(
        'phasehistoryTab',
        this.translateDealItems.DEAL.DEAL_ITEMS.HISTORY,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.HISTORY'),
        false,
        '',
        () => this.injectPhaseHistoryComponent(),
      ),
      new MenuItemConfig(
        'DocumentsTab',
        this.translateDealItems.DEAL.DEAL_ITEMS.DOCUMENTS,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.DOCUMENTS'),
        false,
        '',
        () => this.injectDocumentComponent(),
      ),
    ];
    let alertsItems: MenuItemConfig[] = [
      new MenuItemConfig(
        '',
        this.translateDealItems.RECEIVABLE.PLURAL_ENTITY,
        false,
        this.featureToggleService.isVisible('RECEIVABLE.PLURAL_ENTITY'),
        false,
        '',
        () => this.insertReceivableComponent(),
      ),
      new MenuItemConfig(
        '',
        this.translateDealItems.ALERT.ALERTS.ALERTS,
        false,
        this.featureToggleService.isVisible('ALERT.ALERTS.ALERTS'),
        false,
        '',
        () => this.insertAlertComponent(),
      ),
    ];
    let processItems: MenuItemConfig[] = [
      new MenuItemConfig(
        '',
        this.translateDealItems.WORKFLOW.STANDARD_WORKFLOW,
        false,
        this.featureToggleService.isVisible('WORKFLOW.STANDARD_WORKFLOW'),
        false,
        '',
        () => this.insertPlannedProcessComponent(),
      ),
      new MenuItemConfig(
        '',
        this.translateDealItems.WORKFLOW.EXCEPTIONAL_WORKFLOW,
        false,
        this.featureToggleService.isVisible('WORKFLOW.EXCEPTIONAL_WORKFLOW'),
        false,
        '',
        () => this.insertExtraProcessComponent(),
      ),
    ];
    let esgItems: MenuItemConfig[] = [
      new MenuItemConfig(
        '',
        this.translateDealItems.ESG.ESGFIRSTTAP,
        false,
        this.featureToggleService.isVisible('ESG.ESGFIRSTTAP'),
        false,
        '',
        () => this.createFicheESGComponent(),
      ),
      new MenuItemConfig(
        '',
        this.translateDealItems.ESG.ACTION_PLAN,
        false,
        this.featureToggleService.isVisible('ESG.ACTION_PLAN'),
        false,
        '',
        () => this.createEsgActionPlanComponent(),
      ),
      new MenuItemConfig(
        '',
        this.translateDealItems.ESG.IMPACT_DATA,
        false,
        this.featureToggleService.isVisible('ESG.IMPACT_DATA'),
        false,
        '',
        () => this.createImpactDataComponent(),
      ),
      new MenuItemConfig('', this.translateDealItems.ESG.DOCUMENTS, false, true, false, '', () =>
        this.createDocumentsComponent(),
      ),
    ];

    const DEAL_OVERVIEW_SIDEBAR_SECTIONS = {
      PROFILE: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.PROFILE,
        true,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.PROFILE') && this.isComponentVisible('PIPELINE_PROFILE'),
        false,
        'pi pi-user',
        () => handleSidebarItemsFocus(),
        profileItems,
        null,
        0,
        'DEAL.DEAL_ITEMS.PROFILE',
      ),
      TEAM: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.TEAM,
        false,
        this.isComponentVisible('PIPELINE_TEAM'),
        false,
        'pi pi-users',
        () => this.insertTeamComponent(),
        [],
        null,
        1,
        'DEAL.DEAL_ITEMS.TEAM',
      ),
      ALERTS_AND_RECEIVABLES: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.ALERTS_AND_RECEIVABLES,
        true,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.ALERTS_AND_RECEIVABLES') &&
          this.isComponentVisible('PIPELINE_ALERTS') &&
          this.deal.inPortfolio,
        false,
        'pi pi-flag',
        undefined,
        alertsItems,
        null,
        2,
        'DEAL.DEAL_ITEMS.ALERTS_AND_RECEIVABLES',
      ),
      PROCESS: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.PROCESS,
        true,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.PROCESS') && this.isComponentVisible('PIPELINE_PROCESS'),
        false,
        'pi pi-spinner',
        () => handleSidebarItemsFocus(),
        processItems,
        null,
        3,
        'DEAL.DEAL_ITEMS.PROCESS',
      ),
      FEES: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.FEES,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.FEES') && this.isComponentVisible('PIPELINE_FEES'),
        false,
        'fa fa-exchange',
        () => this.insertFeesComponent(),
        [],
        null,
        4,
        'DEAL.DEAL_ITEMS.FEES',
      ),
      INSTRUMENTS: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.INSTRUMENTS,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.INSTRUMENTS') &&
          this.isComponentVisible('PIPELINE_INSTRUMENTS'),
        false,
        'pi pi-ticket',
        () => this.insertInstrumentComponent(),
        [],
        null,
        5,
        'DEAL.DEAL_ITEMS.INSTRUMENTS',
      ),
      INVESTMENT_AND_CASHFLOW: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.INVESTMENT_AND_CASHFLOW,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.INVESTMENT_AND_CASHFLOW') &&
          this.isComponentVisible('PIPELINE_INVESTMENT_CASHFLOW'),
        false,
        'pi pi-dollar',
        () => this.loadCashflows(),
        [],
        null,
        6,
        'DEAL.DEAL_ITEMS.INVESTMENT_AND_CASHFLOW',
      ),
      VALUATION: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.VALUATION,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.VALUATION') &&
          this.isComponentVisible('PIPELINE_VALUATION'),
        false,
        'fa fa-pencil-square-o',
        () => this.loadValuationCashflows(),
        [],
        null,
        7,
        'DEAL.DEAL_ITEMS.VALUATION',
      ),
      POSITION: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.POSITION,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.POSITION') &&
          this.isComponentVisible('PIPELINE_POSITION') &&
          this.positionService.isPositionActive(),
        false,
        'pi pi-ticket',
        () => this.insertPositionComponent(),
        [],
        null,
        8,
        'DEAL.DEAL_ITEMS.POSITION',
      ),
      COMMITTEE: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.COMMITTEE,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.COMMITTEE') &&
          this.isComponentVisible('PIPELINE_COMMITTEE'),
        false,
        'pi pi-users',
        () => this.loadCommitteeMeeting(),
        [],
        null,
        9,
        'DEAL.DEAL_ITEMS.COMMITTEE',
      ),
      FOLLOWUPS: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.FOLLOW_UP,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.FOLLOW_UP') &&
          this.isComponentVisible('PIPELINE_FOLLOW_UP'),
        this.data == null,
        'pi pi-check-circle',
        () => this.createFollowUpComponent(),
        [],
        null,
        10,
        'DEAL.DEAL_ITEMS.FOLLOW_UP',
      ),
      LOANS: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.LOANS,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.LOANS') && this.isComponentVisible('PIPELINE_LOANS'),
        false,
        'pi pi-dollar',
        () => this.insertLoansComponent(),
        [],
        null,
        11,
        'DEAL.DEAL_ITEMS.LOANS',
      ),
      FINANCIALS: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.FINANCIALS,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.FINANCIALS') &&
          this.isComponentVisible('PIPELINE_FINANCIALS'),
        false,
        'pi pi-money-bill',
        () => this.insertFinancialsComponent(),
        [],
        null,
        12,
        'DEAL.DEAL_ITEMS.FINANCIALS',
      ),
      METRICS: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.METRICS,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.METRICS') && this.isComponentVisible('PIPELINE_METRICS'),
        false,
        'pi pi-chart-bar',
        () => this.insertMetricComponent(),
        [],
        null,
        13,
        'DEAL.DEAL_ITEMS.METRICS',
      ),
      ESG: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.ESG,
        true,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.ESG') && this.isComponentVisible('PIPELINE_ESG'),
        false,
        'fa fa-tree',
        () => handleSidebarItemsFocus(),
        esgItems,
        null,
        14,
        'DEAL.DEAL_ITEMS.ESG',
      ),
      VALUE_CREATION_PLAN: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.VALUE_CREATION_PLAN,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.VALUE_CREATION_PLAN') &&
          this.isComponentVisible('PIPELINE_VALUE_CREATION_PLAN'),
        false,
        'pi pi-dollar',
        () => this.insertValueCreationPlanComponent(),
        [],
        null,
        15,
        'DEAL.DEAL_ITEMS.VALUE_CREATION_PLAN',
      ),
      CHECKLIST: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.CHECKLIST,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.CHECKLIST') &&
          this.isComponentVisible('PIPELINE_CHECKLIST'),
        false,
        'pi pi-check',
        () => this.insertChecklistComponent(),
        [],
        null,
        16,
        'DEAL.DEAL_ITEMS.CHECKLIST',
      ),
      EXIT: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.EXIT,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.EXIT') && this.isComponentVisible('PIPELINE_EXIT'),
        false,
        'pi pi-sign-out',
        () => this.insertExitComponent(),
        [],
        null,
        17,
        'DEAL.DEAL_ITEMS.EXIT',
      ),
      ACCESS_RIGHTS: new MenuItemConfig(
        '',
        this.translateDealItems.DEAL.DEAL_ITEMS.ACCESS_RIGHTS,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.ACCESS_RIGHTS') &&
          this.isComponentVisible('PIPELINE_ACCESS_RIGHTS'),
        false,
        'pi pi-lock-open',
        () => this.insertRoleBasedAccessMgmntComponent(),
        [],
        null,
        18,
        'DEAL.DEAL_ITEMS.ACCESS_RIGHTS',
      ),
      FORUM: new MenuItemConfig(
        '',
        'Forum',
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.FORUM') && this.isComponentVisible('PIPELINE_FORUM'),
        false,
        'pi pi-comments',
        () => this.insertForumComponent(),
        [],
        null,
        19,
        'DEAL.DEAL_ITEMS.FORUM',
      ),
      MONITORING: new MenuItemConfig(
        '',
        'Monitoring',
        false,
        true,
        false,
        'fas fa-satellite-dish',
        () => this.insertMonitoringComponent(),
        [],
        null,
        20,
        'DEAL.DEAL_ITEMS.MONITORING',
      ),
    };

    this.menuItemsMap = new Map<string, MenuItemConfig>();
    Object.keys(DEAL_OVERVIEW_SIDEBAR_SECTIONS).forEach((key) => {
      this.menuItemsMap.set(key, DEAL_OVERVIEW_SIDEBAR_SECTIONS[key]);
    });
    this.items = [...this.menuItemsMap.values()];
  }

  addDynamicSections() {
    this.items = this.items.filter((item: MenuItemConfig) => item.visible);
    const sectionMap = new Map(
      this.customFormModuleDetails.customSections.map((section) => [section.visibilityKey, section.sectionOrder]),
    );

    for (let customSection of this.customFormModuleDetails.customSections) {
      if (customSection.isDynamicSection)
        this.items.push(
          new MenuItemConfig(
            '',
            customSection.sectionName,
            false,
            this.isComponentVisible(customSection.sectionName),
            this.data == null,
            customSection.icon,
            () => this.createDynamicSectionComponent(customSection),
            [],
            null,
            customSection.sectionOrder,
          ),
        );
    }
    this.items.forEach((item: MenuItemConfig) => {
      if (sectionMap.has(item.visibilityKey)) {
        item.order = sectionMap.get(item.visibilityKey)!;
      }
    });
    this.items.sort((a: MenuItemConfig, b: MenuItemConfig) => (a.order ?? 0) - (b.order ?? 0));
    console.log(this.items);
  }

  async loadDealOverview() {
    try {
      if (this.data.readOnly != null) {
        this.dealOverview = await this.getOverview(this.data.id, this.data.revisionId).toPromise();
      } else {
        this.dealOverview = await this.getOverview(this.data.id).toPromise();
      }
    } catch (error) {
      console.error('Error loading deal overview', error);
    }
  }

  loadDealMethod(): Observable<any> {
    if (this.data.readOnly != null) {
      return this.getOverview(this.data.id, this.data.revisionId);
    }
    return this.getOverview(this.data.id);
  }

  refresh() {
    this.loadFirstView(this.data.operation);
  }

  initializeOverviewFieldsConfigurationAndGetCompanyKeyDateParameters() {
    if (this.dealShortcut.dealStatus != null) {
      this.dealCompanyOverviewService
        .getOverviewFieldsByDealCurrentStatus(this.dealShortcut.dealStatus.id)
        .subscribe((res) => {
          this.currentStatusFieldsConfig = res;
          this.getCompanyKeyDateparameters();
          this.overviewFieldsState = new OverviewFieldsState();
          this.currentStatusFieldsConfig.forEach((field) => {
            if (this.overviewFieldsConfiguration.has(field.label)) {
              this.overviewFieldsState[this.overviewFieldsConfiguration.get(field.label)].mandatory = field.mandatory;
              this.overviewFieldsState[this.overviewFieldsConfiguration.get(field.label)].displayed = field.displayed;
            }
          });
        });
    }
  }

  getVisibility(): DealVisibility {
    return isNil(this.data.visibility) ? DealVisibility.ALL : this.data.visibility;
  }

  ngAfterViewChecked() {
    this.cd.detectChanges();
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
  }

  getDealShortcut() {
    if (this.data.readOnly != null) {
      this.pipelineService.getDealShortcutAudit(this.data.id, this.data.revisionId).subscribe((res) => {
        this.dealShortcut = res;
        this.dealShortcut.funds = isNil(this.dealShortcut.firstInvestmentEntity.investmentEntity)
          ? ''
          : this.dealShortcut.firstInvestmentEntity.investmentEntity.name;
        if (this.dealShortcut.coInvestmentEntities != null) {
          this.dealShortcut.coInvestmentEntities.forEach((investment) => {
            this.dealShortcut.funds += `,${investment.investmentEntity.name}`;
          });
        }
        if (!isNil(this.dealShortcut.screeningMemoLink)) {
          this.dealShortcut.screeningMemoLink =
            this.dealShortcut.screeningMemoLink.length != 0
              ? this.dealShortcut.screeningMemoLink.startsWith('http://') ||
                this.dealShortcut.screeningMemoLink.startsWith('https://')
                ? this.dealShortcut.screeningMemoLink
                : `http://${this.dealShortcut.screeningMemoLink}`
              : null;
        }
        this.initializeOverviewFieldsConfigurationAndGetCompanyKeyDateParameters();
      });
    } else {
      this.pipelineService.getDealShortcutById(this.data.id).subscribe((res) => {
        this.dealShortcut = res;
        this.dealShortcut.funds = isNil(this.dealShortcut.firstInvestmentEntity.investmentEntity)
          ? ''
          : this.dealShortcut.firstInvestmentEntity.investmentEntity.name;
        if (this.dealShortcut.coInvestmentEntities != null) {
          this.dealShortcut.coInvestmentEntities.forEach((investment) => {
            this.dealShortcut.funds += `,${investment.investmentEntity.name}`;
          });
        }
        if (!isNil(this.dealShortcut.screeningMemoLink)) {
          this.dealShortcut.screeningMemoLink =
            this.dealShortcut.screeningMemoLink.length != 0
              ? this.dealShortcut.screeningMemoLink.startsWith('http://') ||
                this.dealShortcut.screeningMemoLink.startsWith('https://')
                ? this.dealShortcut.screeningMemoLink
                : `http://${this.dealShortcut.screeningMemoLink}`
              : null;
        }
        this.initializeOverviewFieldsConfigurationAndGetCompanyKeyDateParameters();
      });
    }
  }

  loadFirstView = (view: string) => {
    const { id } = view == 'profile' ? this.data : this.data.deal;
    this.getDealById(id).subscribe((res) => {
      this.deal = Object.assign(new DealOverview(), res);
      this.workflowDetails = Object.assign(new DealOverview(), res);
      this.menuItemsMap.get('INVESTMENT_AND_CASHFLOW').disabled = !(this.deal.inPortfolio && !isNil(this.deal.fund));
      this.menuItemsMap.get('POSITION').disabled = !(this.deal.inPortfolio && !isNil(this.deal.fund));
      this.menuItemsMap.get('VALUATION').disabled = !(this.deal.inPortfolio && !isNil(this.deal.fund));
      this.menuItemsMap.get('LOANS').disabled = !(this.deal.inPortfolio && !isNil(this.deal.fund));
      this.menuItemsMap.get('ALERTS_AND_RECEIVABLES').visible =
        this.deal.inPortfolio && this.menuItemsMap.get('ALERTS_AND_RECEIVABLES').visible;
      this.menuItemsMap.get('MONITORING').disabled = !(this.deal.inPortfolio && !isNil(this.deal.fund));

      this.items = [...this.menuItemsMap.values()];
      this.addDynamicSections();
      if (this.data.readOnly) {
        this.canDeleteDeal = false;
      } else {
        this.canDeleteDeal = true;
      }
      this.displayPrimaryComponent();
      if (this.deal.inPortfolio && isNil(this.deal.fund)) {
        this.displayAlertPopUp(this.translateDealItems.ALERT.REQUIRED_FUND_TABS);
      }
    });
  };

  public getDealById(id: number): Observable<any> {
    if (this.data.readOnly) {
      return this.pipelineService.getDealByIdAtSpecificRevision(id, this.data.revisionId);
    }
    return this.pipelineService.getDealById(id);
  }

  getWorkflowDetails() {
    this.getDealById(this.data.id).subscribe((res) => {
      this.workflowDetails = Object.assign(new DealOverview(), res);
    });
  }

  insertMetricComponent = () => {
    this.moduleLoadService.loadModule(CompanyMetricsComponent).then(() => {
      this.container.clear();
      const metricListFactory = this.moduleLoadService.cfr.resolveComponentFactory(CompanyMetricsComponent);
      const metricListComponent = metricListFactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'DEAL.DEAL_ITEMS.METRICS');
      let data = {
        ...this.data,
        company: this.deal.company,
        isGlobal: true,
        documentSource,
        relatedToEntity: this.relatedTo,
      };
      this.setComponenentReadOnly(data, 'PIPELINE_METRICS');
      metricListComponent.instance.data = data;
      this.container.insert(metricListComponent.hostView);
    });
  };

  insertChecklistComponent = () => {
    this.moduleLoadService.loadModule(ChecklistsWindowComponent).then(() => {
      this.container.clear();
      const checklistFactory = this.moduleLoadService.cfr.resolveComponentFactory(ChecklistsWindowComponent);
      const checklistsWindowComponent = checklistFactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'DEAL.DEAL_ITEMS.CHECKLIST');
      checklistsWindowComponent.instance.deal = this.deal;
      if (this.workflowDetails.dynamicLifeCycle != null) {
        checklistsWindowComponent.instance.workflowInstanceId = this.deal.dynamicLifeCycle.workflowInstance.id;
      }
      let data = { documentSource, relatedToEntity: this.relatedTo };

      this.setComponenentReadOnly(data, 'PIPELINE_CHECKLIST');

      checklistsWindowComponent.instance.data = data;
      this.container.insert(checklistsWindowComponent.hostView);
    });
  };

  insertTeamComponent = () => {
    this.moduleLoadService.loadModule(TeamComponent).then(() => {
      this.container.clear();
      const teamFactory = this.moduleLoadService.cfr.resolveComponentFactory(TeamComponent);
      const teamComponent = teamFactory.create(this.container.parentInjector);
      teamComponent.instance.deal = this.deal;
      if (this.workflowDetails.dynamicLifeCycle != null) {
        teamComponent.instance.teamDefinition =
          this.workflowDetails.dynamicLifeCycle.workflowDefinition.customWorkflow.teamDefinition;
        let data = {
          ...this.data,
          deal: this.deal,
          isDefaultTeamMode: false,
          hasUpdateAccess: this.hasUpdateAccess,
        };
        this.setComponenentReadOnly(data, 'PIPELINE_TEAM');
        teamComponent.instance.data = data;
      }
      this.container.insert(teamComponent.hostView);
    });
  };

  insertFinancialsComponent = () => {
    this.moduleLoadService.loadModule(DealFinancialsComponent).then(async () => {
      this.container.clear();
      await this.loadDealOverview();
      const dealFinancialsFactory = this.moduleLoadService.cfr.resolveComponentFactory(DealFinancialsComponent);
      const dealFinancialsComponent = dealFinancialsFactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'DEAL.DEAL_ITEMS.FINANCIALS');
      let data = {
        ...this.data,
        company: this.deal.company,
        isGlobal: true,
        deal: Util.copy(this.dealOverview),
        documentSource,
        relatedToEntity: this.relatedTo,
      };
      this.setComponenentReadOnly(data, 'PIPELINE_FINANCIALS');
      dealFinancialsComponent.instance.data = data;
      dealFinancialsComponent.instance.customSection = this.customFormModuleDetails.customSections.find(
        (section) => section.sectionName === 'DEAL.DEAL_ITEMS.FINANCIALS' && section.isDynamicSection == false,
      );
      dealFinancialsComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      dealFinancialsComponent.instance.submittedFormUpdated.subscribe(
        (submittedForm) => (this.dealOverview.submittedForm = submittedForm),
      );
      this.container.insert(dealFinancialsComponent.hostView);
    });
  };

  insertCompanyMetricsComponent(category: string, relatedTo: string, componentName: string, dataInput: any) {
    this.moduleLoadService.loadModule(CompanyMetricsComponent).then(() => {
      this.container.clear();
      const metricListFactory = this.moduleLoadService.cfr.resolveComponentFactory(CompanyMetricsComponent);
      const metricListComponent = metricListFactory.create(this.container.parentInjector);
      let data = {
        ...this.data,
        company: this.deal.company,
        isGlobal: true,
        documentSource: dataInput?.documentSource,
        relatedToEntity: this.relatedTo,
      };
      this.setComponenentReadOnly(data, componentName);
      metricListComponent.instance.data = data;
      metricListComponent.instance.data.relatedTo = relatedTo;
      metricListComponent.instance.selectedCategory = category;
      metricListComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      metricListComponent.instance.viewInitialized.subscribe(() => {
        metricListComponent.instance.showExcelAndTableMode('excel');
      });
      this.container.insert(metricListComponent.hostView);
    });
  }

  insertFeesComponent = () => {
    this.container.clear();
    this.moduleLoadService.originModule = 'FeesModule';
    this.moduleLoadService.loadModule(FeesComponent).then(() => {
      const feesFactory = this.moduleLoadService.cfr.resolveComponentFactory(FeesComponent);
      const feesComponent = feesFactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'DEAL.DEAL_ITEMS.FEES');
      let data = {
        ...this.data,
        isByDeal: true,
        deal: this.deal,
        isGlobal: false,
        hasUpdateAccess: this.hasUpdateAccess,
        documentSource,
        relatedToEntity: this.relatedTo,
      };
      this.setComponenentReadOnly(data, 'PIPELINE_FEES');
      feesComponent.instance.data = data;
      this.container.insert(feesComponent.hostView);
    });
  };

  insertInstrumentComponent = () => {
    this.initInstrumentsDocsRelatedTo();
    this.container.clear();
    this.moduleLoadService.loadModule(InstrumentListComponent).then(() => {
      const instrumentFactory = this.moduleLoadService.cfr.resolveComponentFactory(InstrumentListComponent);
      const instrumentComponent = instrumentFactory.create(this.container.parentInjector);
      let data: any;
      data = {
        companyId: this.deal.company.id,
        dealCurrency: this.dealOverview.mainInformations?.currency,
        relatedToEntity: this.relatedTo,
      };
      this.setComponenentReadOnly(data, 'PIPELINE_INSTRUMENTS');
      instrumentComponent.instance.data = data;
      this.container.insert(instrumentComponent.hostView);
    });
  };

  initInstrumentsDocsRelatedTo() {
    let ids = [];
    if (this.deal && this.deal.company) ids.push(this.deal?.company?.id);
    this.searchService.getEntitiesByIds(ids).subscribe((res) => {
      this.relatedTo = res;
    });
  }
  insertPositionComponent = () => {
    this.container.clear();
    this.moduleLoadService.loadModule(PositionFieldsComponent).then(() => {
      const positionFactory = this.moduleLoadService.cfr.resolveComponentFactory(PositionFieldsComponent);
      const positionComponent = positionFactory.create(this.container.parentInjector);
      let data = { isGlobal: true, dealId: this.deal.id, companyId: this.deal.company.id };
      positionComponent.instance.data = data;
      this.container.insert(positionComponent.hostView);
    });
  };

  insertDealProcessComponent = () => {
    this.container.clear();
    const dealProcessFactory = this.componentFactoryResolver.resolveComponentFactory(DealProcessComponent);
    const dealProcessComponent = dealProcessFactory.create(this.container.parentInjector);
    dealProcessComponent.instance.deal = {
      id: this.deal.id,
      name: this.deal.company != undefined ? this.deal.company.name : '',
    };
    dealProcessComponent.instance.data = {
      readOnly: this.data.readOnly,
      revisionId: this.data.revisionId,
    };
    let data = {};
    this.setComponenentReadOnly(data, 'PIPELINE_PROCESS');
    dealProcessComponent.instance.data = data;
    this.container.insert(dealProcessComponent.hostView);
  };

  insertPlannedProcessComponent = () => {
    this.container.detach();
    const plannedProcessFactory = this.componentFactoryResolver.resolveComponentFactory(PlannedProcessComponent);
    const plannedProcessComponent = plannedProcessFactory.create(this.container.parentInjector);
    plannedProcessComponent.instance.deal = {
      id: this.deal.id,
      name: this.deal.company != undefined ? this.deal.company.name : '',
    };
    let data = {
      readOnly: this.data.readOnly,
      revisionId: this.data.revisionId,
    };
    this.setComponenentReadOnly(data, 'PIPELINE_PROCESS');
    plannedProcessComponent.instance.data = data;
    this.container.insert(plannedProcessComponent.hostView);
  };

  insertExtraProcessComponent = () => {
    this.container.detach();
    const extraProcessFactory = this.componentFactoryResolver.resolveComponentFactory(ExtraProcessComponent);
    const extraProcessComponent = extraProcessFactory.create(this.container.parentInjector);
    extraProcessComponent.instance.deal = {
      id: this.deal.id,
      name: this.deal.company != undefined ? this.deal.company.name : '',
    };
    let data = {
      readOnly: this.data.readOnly,
      revisionId: this.data.revisionId,
    };
    this.setComponenentReadOnly(data, 'PIPELINE_PROCESS');
    extraProcessComponent.instance.data = data;
    this.container.insert(extraProcessComponent.hostView);
  };

  insertReceivableComponent = () => {
    this.container.detach();
    this.moduleLoadService.loadModule(ReceivablesComponent).then(() => {
      const receivableFactory = this.moduleLoadService.cfr.resolveComponentFactory(ReceivablesComponent);
      const receivableComponent = receivableFactory.create(this.container.parentInjector);
      this.data.loansType = 'PORTFOLIO';
      let data = {
        ...this.data,
        fund: this.deal.fund,
        cofunds: this.deal.cofunds,
        deal: this.deal,
        company: this.deal.company,
        isGlobal: false,
        loanCategory: LoanCategoryEnum.PORTFOLIO,
      };
      this.setComponenentReadOnly(data, 'PIPELINE_ALERTS');
      receivableComponent.instance.data = data;
      receivableComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      this.container.insert(receivableComponent.hostView);
    });
  };

  insertAlertComponent = () => {
    this.container.detach();
    this.moduleLoadService.loadModule(AlertsComponent).then(() => {
      const alertFactory = this.moduleLoadService.cfr.resolveComponentFactory(AlertsComponent);
      const alertComponent = alertFactory.create(this.container.parentInjector);
      let data = {
        ...this.data,
        relatedTo: this.convertDataToAE(),
        isGlobal: false,
        alertRelatedTo: this.convertDataToAlertAE(),
      };
      this.setComponenentReadOnly(data, 'PIPELINE_ALERTS');
      alertComponent.instance.data = data;
      alertComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      this.container.insert(alertComponent.hostView);
    });
  };

  convertDataToAE(): AfricinvestEntity {
    let ae = new AfricinvestEntity();
    ae.id = this.deal.company.id;
    ae.name = this.deal.company.name;
    ae.subType = 'Company';
    ae.type = 'COMPANY';
    return ae;
  }

  convertDataToAlertAE(): AfricinvestEntity {
    let deal: DealNameDto = new DealNameDto();
    deal.convertToDealNameDto(this.deal);
    let ae = new AfricinvestEntity();
    ae.id = this.deal.id;
    ae.name = deal.dealName;
    ae.subType = 'Deal';
    ae.type = 'DEAL';
    return ae;
  }

  insertProfileComponent = () => {
    this.container.clear();
    const profileFactory = this.componentFactoryResolver.resolveComponentFactory(ProfileComponent);
    var profileComponent: ComponentRef<ProfileComponent> = profileFactory.create(this.container.parentInjector);
    let data: any = {
      ...this.data,
      deal: this.deal,
      isCoInvForkStatus: this.deal.coInvForkStatus,
      operationOrigin: this.data.operationOrigin,
    };
    profileComponent.instance.data = data;
    profileComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
    this.refreshDealDetailsEvent.subscribe(() => profileComponent.instance.ngOnInit());
    this.container.insert(profileComponent.hostView);
  };

  insertOverviewComponent = async () => {
    this.container.clear();
    await this.loadDealOverview();
    const overviewFactory = this.componentFactoryResolver.resolveComponentFactory(DealCompanyDashboardComponent);
    const overviewComponent: ComponentRef<DealCompanyDashboardComponent> = overviewFactory.create(
      this.container.parentInjector,
    );
    let data: any = { deal: this.deal, dealOverview: this.dealOverview };
    this.setComponenentReadOnly(data, 'PIPELINE_PROFILE');
    data.operationOrigin = this.data.operationOrigin;
    overviewComponent.instance.data = data;
    overviewComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
    overviewComponent.instance.isCoInvForkStatus = this.deal.coInvForkStatus;
    this.container.insert(overviewComponent.hostView);
  };

  insertOverviewSnapComponent = () => {
    this.container.clear();
    const overviewFactory = this.componentFactoryResolver.resolveComponentFactory(DealCompanyDashboardSnapComponent);
    const overviewComponent: ComponentRef<DealCompanyDashboardSnapComponent> = overviewFactory.create(
      this.container.parentInjector,
    );
    let data: any = {
      ...this.data,
      company: this.deal.company,
      deal: this.deal,
      dealOverview: this.dealOverview,
      isGlobal: true,
    };
    data.operationOrigin = this.data.operationOrigin;
    this.setComponenentReadOnly(data, 'PIPELINE_PROFILE');
    overviewComponent.instance.data = data;
    overviewComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
    overviewComponent.instance.isCoInvForkStatus = this.deal.coInvForkStatus;
    this.container.insert(overviewComponent.hostView);
  };

  insertDealOverviewContainer = () => {
    if (this.data.readOnly != null) {
      this.getOverview(this.data.id, this.data.revisionId).subscribe((res) => {
        this.dealOverview = res;
        this.injectDealCompanyDashboardCompanent();
      });
    } else {
      this.getOverview(this.data.id).subscribe((res) => {
        this.dealOverview = res;
        this.injectDealCompanyDashboardCompanent();
      });
    }
  };

  injectContactComponent = () => {
    this.container.clear();
    this.moduleLoadService.loadModule(DealKeyContactsComponent).then(() => {
      const contactsFactory = this.moduleLoadService.cfr.resolveComponentFactory(DealKeyContactsComponent);
      const contactsComponent = contactsFactory.create(this.container.parentInjector);
      let data = {
        ...this.data,
        relatedComponent: 'deal',
        id: this.deal.id,
        entity: this.convertDataToAE(),
        hasUpdateAccess: this.hasUpdateAccess,
      };
      this.setComponenentReadOnly(data, 'PIPELINE_PROFILE');
      contactsComponent.instance.data = data;
      this.container.insert(contactsComponent.hostView);
    });
  };

  injectStakeholdersComponent = () => {
    this.container.detach();
    this.moduleLoadService.loadModule(StakeholderComponent).then(() => {
      const stakeholdersFactory = this.moduleLoadService.cfr.resolveComponentFactory(StakeholderComponent);
      const stakeholdersComponent = stakeholdersFactory.create(this.container.parentInjector);
      let data = { relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, 'PIPELINE_PROFILE');
      stakeholdersComponent.instance.data = data;
      stakeholdersComponent.instance.deal = this.deal;
      0;
      stakeholdersComponent.instance.customSection = this.stakeholderCustomFormModuleDetails.customSections.find(
        (section) => section.sectionName === 'DEAL.STAKEHOLDERS' && section.isDynamicSection == false,
      );
      stakeholdersComponent.instance.readOnly = !isNil(this.data.readOnly);
      stakeholdersComponent.instance.revisionId = this.data.revisionId;
      this.container.insert(stakeholdersComponent.hostView);
    });
  };

  injectRelatedDealsComponent = () => {
    this.container.detach();
    this.moduleLoadService.loadModule(RelatedDealsComponent).then(() => {
      const relatedDealsFactory = this.moduleLoadService.cfr.resolveComponentFactory(RelatedDealsComponent);
      const relatedDealsComponent = this.container.createComponent(relatedDealsFactory); /* relatedDealsFactory
                .create(this.container.parentInjector); */
      let data = {};
      this.setComponenentReadOnly(data, 'PIPELINE_PROFILE');
      relatedDealsComponent.instance.data = data;
      relatedDealsComponent.instance.deal = this.deal;
      relatedDealsComponent.instance.readOnly = this.data.readOnly;
      this.container.insert(relatedDealsComponent.hostView);
    });
  };

  injectActivitiesMeetingComponent = () => {
    this.container.detach();
    const activitiesMeetingsFactory =
      this.componentFactoryResolver.resolveComponentFactory(ActivitiesMeetingsComponent);
    const activitiesMeetingsComponent = activitiesMeetingsFactory.create(this.container.parentInjector);
    let documentSource = this.documentService.findBySectionName(
      this.documentSources,
      'DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS',
    );
    let data: any = {
      ...this.data,
      deal: this.deal,
      operationOrigin: this.data.operationOrigin,
      relatedToEntity: this.relatedTo,
      documentSource,
    };
    this.setComponenentReadOnly(data, 'PIPELINE_PROFILE');
    activitiesMeetingsComponent.instance.data = data;
    activitiesMeetingsComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
    this.container.insert(activitiesMeetingsComponent.hostView);
  };

  injectShareholdersComponent = () => {
    this.container.detach();
    this.moduleLoadService.loadModule(ShareholdingGovernanceOverviewComponent).then(() => {
      const shareholdersFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        ShareholdingGovernanceOverviewComponent,
      );
      const shareholdersComponent = shareholdersFactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(
        this.documentSources,
        'DEAL.DEAL_ITEMS.SHAREHOLDERS_AND_GOVERNANCE',
      );
      shareholdersComponent.instance.deal = this.deal;
      let data = { ...this.data, relatedToEntity: this.relatedTo, documentSource };
      this.setComponenentReadOnly(data, 'PIPELINE_PROFILE');
      shareholdersComponent.instance.data = data;
      shareholdersComponent.instance.customShareholderSection =
        this.shareholderCustomFormModuleDetails.customSections.find(
          (section) =>
            section.sectionName === 'DEAL.DEAL_ITEMS.SHAREHOLDERS_AND_GOVERNANCE' && section.isDynamicSection == false,
        );
      shareholdersComponent.instance.customCommitteeMemberSection =
        this.committeeMemberCustomFormModuleDetails.customSections.find(
          (section) =>
            section.sectionName === 'DEAL.DEAL_ITEMS.SHAREHOLDERS_AND_GOVERNANCE' && section.isDynamicSection == false,
        );
      shareholdersComponent.instance.disabledHeldHistorySection = !this.deal.inPortfolio;
      shareholdersComponent.instance.revisionId = this.data.revisionId;
      this.container.insert(shareholdersComponent.hostView);
    });
  };

  injectCoInvestorComponent = () => {
    this.container.detach();
    this.moduleLoadService.loadModule(CoInvestorsComponent).then(() => {
      const coInvestorsFactory = this.moduleLoadService.cfr.resolveComponentFactory(CoInvestorsComponent);
      const coInvestorsComponent = coInvestorsFactory.create(this.container.parentInjector);
      let data = { ...this.data, deal: this.deal };
      this.setComponenentReadOnly(data, 'PIPELINE_PROFILE');
      coInvestorsComponent.instance.data = data;
      coInvestorsComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      this.container.insert(coInvestorsComponent.hostView);
    });
  };

  injectPhaseHistoryComponent = () => {
    this.container.detach();
    const phaseHistoryFactory = this.componentFactoryResolver.resolveComponentFactory(PhaseHistoryComponent);
    const phaseHistoryComponent = phaseHistoryFactory.create(this.container.parentInjector);
    let data = { ...this.data, dealId: this.deal.id };
    this.setComponenentReadOnly(data, 'PIPELINE_PROFILE');
    phaseHistoryComponent.instance.data = data;
    this.container.insert(phaseHistoryComponent.hostView);
  };

  injectDocumentComponent = () => {
    this.container.detach();
    this.moduleLoadService.loadModule(DocumentsListComponent).then(() => {
      const documentsFactory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentsListComponent);
      const documentsComponent = documentsFactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'DEAL.DEAL_ITEMS.DOCUMENTS');
      let data = { documentSource, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, 'PIPELINE_PROFILE');
      documentsComponent.instance.data = data;
      documentsComponent.instance.africinvestEntity = this.deal.company;
      documentsComponent.instance.documentLinkedToEnums = [DocumentLinkedToEnum.DEAL];
      documentsComponent.instance.dealId = this.deal.id;
      documentsComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      documentsComponent.instance.readOnly = !isNil(this.data.readOnly);
      documentsComponent.instance.revisionId = this.data.revisionId;
      this.container.insert(documentsComponent.hostView);
    });
  };

  insertExitComponent = () => {
    this.container.clear();
    this.moduleLoadService.loadModule(ExitComponent).then(() => {
      const exitFactory = this.moduleLoadService.cfr.resolveComponentFactory(ExitComponent);
      const exitComponent = exitFactory.create(this.container.parentInjector);
      let data = {
        ...this.data,
        deal: this.deal,
        overviewFieldsState: this.overviewFieldsState,
      };
      this.setComponenentReadOnly(data, 'PIPELINE_EXIT');
      exitComponent.instance.data = data;
      exitComponent.instance.customSection = this.customFormModuleDetails.customSections.find(
        (section) => section.sectionName === 'DEAL.DEAL_ITEMS.EXIT' && section.isDynamicSection == false,
      );
      exitComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      this.container.insert(exitComponent.hostView);
    });
  };

  getEsgRequiredData() {
    let documentSource = this.documentService.findBySectionName(this.documentSources, 'ESG.IMPACT_DATA');
    let data: any = {};
    data.operationOrigin = this.data.operationOrigin;
    data.dealRelated = true;
    data.dealId = this.data.id;
    data.companyId = this.deal.company.id;
    data.company = this.deal.company;
    data.readOnly = !isNil(this.data.readOnly);
    data.revisionId = this.data.revisionId;
    data.documentSource = documentSource;
    data.relatedToEntity = this.relatedTo;
    return data;
  }

  createImpactDataComponent() {
    let data: any = this.getEsgRequiredData();
    if (this.featureToggleService.isApplicable('ESG_IMPACT_DATA.COMPANY_METRICS')) {
      this.insertCompanyMetricsComponent('Impact Data', 'Impact Data', 'PIPELINE_ESG', data);
    } else if (this.featureToggleService.isApplicable('ESG_IMPACT_DATA.IMPACT_DATA')) {
      this.container.clear();
      const impactDataFactory = this.componentFactoryResolver.resolveComponentFactory(ImpactDataComponent);
      const impactDataComponentRef = this.container.createComponent(impactDataFactory);
      const impactDataComponent = impactDataComponentRef.instance;
      this.setComponenentReadOnly(data, 'PIPELINE_ESG');
      impactDataComponent.data = data;
      impactDataComponent.dealId = this.data.id;
      impactDataComponent.company = this.deal.company;
      impactDataComponent.companyId = this.deal.company.id;
      impactDataComponent.hasUpdateAccess = this.hasUpdateAccess;
    }
  }

  createEsgActionPlanComponent() {
    this.moduleLoadService.loadModule(ActionPlanComponent).then(() => {
      this.container.clear();
      let data: any = this.getEsgRequiredData();
      data.isEsgActionPlan = true;
      const actionPlanFactory = this.componentFactoryResolver.resolveComponentFactory(ActionPlanComponent);
      const actionPlanComponentRef = this.container.createComponent(actionPlanFactory);
      const actionPlanComponent = actionPlanComponentRef.instance;
      this.setComponenentReadOnly(data, 'PIPELINE_ESG');
      actionPlanComponent.data = { ...data };
      actionPlanComponent.hasUpdateAccess = this.hasUpdateAccess;
    });
  }

  createFicheESGComponent() {
    this.moduleLoadService.loadModule(EsgWindowComponent).then(() => {
      this.container.clear();
      let data: any = this.getEsgRequiredData();
      const ficheESGFactory = this.componentFactoryResolver.resolveComponentFactory(EsgWindowComponent);
      const ficheESGComponentRef = this.container.createComponent(ficheESGFactory);
      const ficheESGComponent = ficheESGComponentRef.instance;
      this.setComponenentReadOnly(data, 'PIPELINE_ESG');
      ficheESGComponent.data = { ...data };
      ficheESGComponent.dealId = this.deal.id;
      ficheESGComponent.companyId = this.deal.company.id;
      ficheESGComponent.revisionId = isNil(this.data.readOnly) ? 0 : this.data.revisionId;
      ficheESGComponent.hasUpdateAccess = this.hasUpdateAccess;
      ficheESGComponent.customSection = this.esgCustomFormModuleDetails.customSections.find(
        (section) => section.sectionName === 'ESG.ESGFIRSTTAP' && section.isDynamicSection == false,
      );
    });
  }

  createDocumentsComponent() {
    this.moduleLoadService.loadModule(DocumentsListComponent).then(() => {
      this.container.clear();
      const documentsFactory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentsListComponent);
      const documentsComponent = documentsFactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'ESG.DOCUMENTS');
      let data = { documentSource, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, 'PIPELINE_ESG');
      documentsComponent.instance.data = data;
      documentsComponent.instance.dealId = this.deal.id;
      documentsComponent.instance.africinvestEntity = { id: this.deal.company.id };
      documentsComponent.instance.documentLinkedToEnums = [DocumentLinkedToEnum.DEAL, DocumentLinkedToEnum.ESG];
      documentsComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      documentsComponent.instance.readOnly = this.data.readOnly;
      documentsComponent.instance.revisionId = this.data.revisionId;

      this.container.insert(documentsComponent.hostView);
    });
  }

  insertValueCreationPlanComponent = () => {
    this.moduleLoadService.loadModule(ActionPlanComponent).then(() => {
      this.container.clear();
      const valueCreationPlanComponent = this.moduleLoadService.cfr.resolveComponentFactory(ActionPlanComponent);
      const valueCreationPlanRef = this.container.createComponent(valueCreationPlanComponent);
      let data: any = {};
      data.operationOrigin = this.data.operationOrigin;
      data.dealRelated = true;
      data.dealId = this.data.id;
      data.companyId = this.deal.company.id;
      data.company = this.deal.company;
      data.readOnly = this.data.readOnly;
      data.revisionId = this.data.revisionId;
      this.setComponenentReadOnly(data, 'PIPELINE_VALUE_CREATION_PLAN');
      valueCreationPlanRef.instance.data = data;
      valueCreationPlanRef.instance.hasUpdateAccess = this.hasUpdateAccess;
    });
  };

  loadCommitteeMeeting = () => {
    if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.TOPICS')) {
      this.moduleLoadService.loadModule(CommitteeListComponent).then(() => {
        this.container.clear();
        const committeFactory = this.moduleLoadService.cfr.resolveComponentFactory(CommitteeListComponent);
        const committeComponent = committeFactory.create(this.container.parentInjector);
        let deal: DealNameDto = new DealNameDto();
        deal.convertToDealNameDto(this.deal);
        let data: any = {
          ...this.data,
          companyId: this.deal.company.id,
          deal,
          hasUpdateAccess: this.hasUpdateAccess,
        };
        data.company = this.deal.company;
        committeComponent.instance.data = data;
        this.container.insert(committeComponent.hostView);
      });
    } else if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS')) {
      this.insertCommitteeMeetings();
    }
  };

  insertFollowUpsComponent() {
    this.moduleLoadService.loadModule(FollowUpListComponent).then(() => {
      this.container.clear();
      const factory = this.componentFactoryResolver.resolveComponentFactory(FollowUpListComponent);
      const component = factory.create(this.container.parentInjector);
      let data: any = { ...this.data };
      component.instance.dealOverviewMode = true;
      this.setComponenentReadOnly(data, 'PIPELINE_COMMITTEE');
      component.instance.data = data;
      this.container.insert(component.hostView);
    });
  }

  insertCommitteeMeetings() {
    console.log(this.data);
    this.moduleLoadService.loadModule(CommitteeListComponent).then(() => {
      this.container.clear();
      const factory = this.componentFactoryResolver.resolveComponentFactory(CommitteeListComponent);
      const component = factory.create(this.container.parentInjector);
      let deal: DealNameDto = new DealNameDto();
      deal.convertToDealNameDto(this.deal);
      let fund = this.deal.fund;
      let data: any = { deal, fund };
      this.setComponenentReadOnly(data, 'PIPELINE_COMMITTEE');
      component.instance.dealMode = true;
      component.instance.data = data;
      this.container.insert(component.hostView);
    });
  }

  createFollowUpComponent = () => {
    this.container.clear();
    const followUpFactory = this.moduleLoadService.cfr.resolveComponentFactory(ActivityFollowUpListComponent);
    const followUpComponentRef = this.container.createComponent(followUpFactory);
    let documentSource = this.documentService.findBySectionName(this.documentSources, 'DEAL.DEAL_ITEMS.FOLLOW_UP');
    let data = {};
    this.setComponenentReadOnly(data, 'PIPELINE_FOLLOW_UP');
    followUpComponentRef.instance.relatedTo = this.convertDataToAE();
    data = { documentSource, relatedToEntity: this.relatedTo };
    followUpComponentRef.instance.data = data;
    followUpComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };

  insertLoansComponent = () => {
    this.moduleLoadService.loadModule(LoansListComponent).then(() => {
      this.container.clear();
      const loanFactory = this.moduleLoadService.cfr.resolveComponentFactory(LoansListComponent);
      const loanComponent = loanFactory.create(this.container.parentInjector);
      let data: any = {
        ...this.data,
        company: this.deal.company,
        hasUpdateAccess: this.hasUpdateAccess,
        deal: this.deal,
        loansType: 'PORTFOLIO',
      };
      this.setComponenentReadOnly(data, 'PIPELINE_LOANS');
      loanComponent.instance.data = data;
      this.container.insert(loanComponent.hostView);
    });
  };

  deleteDeal() {
    this.confirmationDialogService.displayConfirmModal('Are you sure you want to delete this deal ?').subscribe(() => {
      this.pipelineService.removeDeal(this.deal.id).subscribe((res) => {
        this.closeEvent.emit();
      });
    });
  }

  loadCashflows = () => {
    this.pipelineService.getDealInvestmentAndCashflows(this.deal.fund.id, this.deal.company.id).subscribe((res) => {
      this.insertCashflowComponent(res);
    });
  };

  loadValuationCashflows = () => {
    this.container.clear();
    this.moduleLoadService.loadModule(CashflowsListComponent).then(() => {
      const investmentCashflowsFactory = this.moduleLoadService.cfr.resolveComponentFactory(CashflowsListComponent);
      const investmentCashflowsComponent = investmentCashflowsFactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'DEAL.DEAL_ITEMS.VALUATION');
      let data: any = {
        ...this.data,
        fund: this.deal.fund,
        cofunds: this.deal.cofunds,
        company: this.convertDataToAE(),
        dealRelated: true,
        isGlobal: false,
        isPortfolioValuation: true,
        hasUpdateAccess: this.hasUpdateAccess,
        documentSource,
        relatedToEntity: this.relatedTo,
      };
      this.setComponenentReadOnly(data, 'PIPELINE_VALUATION');
      investmentCashflowsComponent.instance.data = data;
      investmentCashflowsComponent.instance.cashflows = [];
      this.container.insert(investmentCashflowsComponent.hostView);
    });
  };

  insertCashflowComponent(res) {
    this.container.clear();
    this.moduleLoadService.loadModule(CashflowsListComponent).then(() => {
      const investmentCashflowsFactory = this.moduleLoadService.cfr.resolveComponentFactory(CashflowsListComponent);
      const investmentCashflowsComponent = investmentCashflowsFactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(
        this.documentSources,
        'DEAL.DEAL_ITEMS.INVESTMENT_AND_CASHFLOW',
      );
      let deal: DealNameDto = new DealNameDto();
      deal.convertToDealNameDto(this.deal);
      let data: any = {
        ...this.data,
        fund: this.deal.fund,
        cofunds: this.deal.cofunds,
        company: this.convertDataToAE(),
        deal,
        dealRelated: true,
        isGlobal: false,
        hasUpdateAccess: this.hasUpdateAccess,
        documentSource,
        relatedToEntity: this.relatedTo,
      };
      this.setComponenentReadOnly(data, 'PIPELINE_INVESTMENT_CASHFLOW');
      investmentCashflowsComponent.instance.data = data;
      investmentCashflowsComponent.instance.cashflows = [];
      this.container.insert(investmentCashflowsComponent.hostView);
      res.map((cashflow: Cashflow) => {
        let fundCashflow: Cashflow = Object.assign(new Cashflow(), cashflow);
        fundCashflow.generateDocumentDisplayField();
        investmentCashflowsComponent.instance.cashflows.push(fundCashflow);
      });
    });
  }

  manageWorkflowBanner() {
    if (this.workflowHidden == true) {
      this.getWorkflowDetails();
      this.getDealShortcut();
      this.workflowHidden = false;
    } else if (this.workflowHidden == false) {
      this.workflowHidden = true;
    }
  }

  isOverviewActive(): boolean {
    return this.overviewActiveService.getSubjectValue();
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  getOverview(id, revisionId?): Observable<any> {
    if (isNil(revisionId)) {
      return this.dealCompanyOverviewService.getOverview(id);
    }
    return this.dealCompanyOverviewService.getOverviewAtSpecificRevision(id, revisionId);
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  insertRoleBasedAccessMgmntComponent = () => {
    this.moduleLoadService.loadModule(OperationByRoleComponent).then(() => {
      this.container.clear();
      const componentFactory = this.moduleLoadService.cfr.resolveComponentFactory(OperationByRoleComponent);
      const component = this.container.createComponent(componentFactory);
      let data = {
        ...this.data,
        deal: this.deal,
        hasUpdateAccess: true,
        isDealRBAC: true,
      };
      this.setComponenentReadOnly(data, 'PIPELINE_ACCESS_RIGHTS');
      component.instance.data = data;
    });
  };

  extractCommonData(): any {
    return {
      dealId: this.dealOverview.id,
      companyId: this.dealOverview.companyProfile.company.id,
      dealInfo: this.dealOverview.dealInfo,
      companySize: this.dealOverview.companySize,
      overviewMainTerms: this.dealOverview.overviewMainTerms,
      multiples: this.dealOverview.multiples,
      cashInOut: this.dealOverview.cashInOut,
      companyProfile: this.dealOverview.companyProfile,
      mainInformations: this.dealOverview.mainInformations,
      overviewFieldsState: this.overviewFieldsState,
      configurableKeyDatesFieldsMap: this.configurableKeyDatesFieldsMap,
    };
  }

  isCoInvestedDeal() {
    return this.dealShortcut?.coInvestmentEntities?.length > 0;
  }

  getCompanyKeyDateparameters() {
    this.dealCompanyOverviewService.getCompanykeyDateParameters().subscribe((res) => {
      res.map((keyDate) => {
        let conf = this.currentStatusFieldsConfig.find((elt) => elt.label == keyDate.value);
        let obj = { mandatory: conf.mandatory, displayed: conf.displayed };
        //this.configurableFieldsMap.set(keyDate.value, obj);
        this.configurableKeyDatesFieldsMap.set(keyDate.value, obj);
      });
      this.setCompanyKeyDates(res);
    });
  }

  setCompanyKeyDates(companyKeyDate) {
    this.keyDates = [];
    companyKeyDate.map((keyDate) => {
      let conf = this.currentStatusFieldsConfig.find((elt) => elt.label == keyDate.value);
      if (conf.displayed) {
        let obj = { label: keyDate.value, value: null, type: keyDate.yearDate ? 'Number' : 'Date' };
        this.dealOverview.companyProfile.companyKeys
          .filter((elt) => elt.companyKeyParameter.id == keyDate.id)
          .map((targetKeyDate) => {
            if (!isNil(targetKeyDate.date))
              obj.value = keyDate.yearDate ? new Date(targetKeyDate.date).getFullYear() : new Date(targetKeyDate.date);
          });
        this.keyDates.push(obj);
      }
    });
  }

  executeCommand(item: MenuItem) {
    !item.disabled && item.command !== undefined ? item.command(null) : null;
  }

  insertForumComponent = () => {
    this.moduleLoadService.loadModule(PostDetailComponent).then(() => {
      this.container.clear();
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'DEAL.DEAL_ITEMS.FORUM');
      let data = {
        ...this.data,
        deal: this.deal,
        dealRelated: true,
        documentSource,
      };
      this.setComponenentReadOnly(data, 'PIPELINE_FORUM');
      const componentFactory = this.moduleLoadService.cfr.resolveComponentFactory(PostDetailComponent);
      const component = this.container.createComponent(componentFactory);
      component.instance.data = data;
    });
  };

  insertMonitoringComponent = () => {
    this.moduleLoadService.loadModule(CompanyMonitoringComponent).then(() => {
      this.container.clear();
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(CompanyMonitoringComponent);
      const ref = this.container.createComponent(factory);
      ref.instance.companyId = this.deal.company?.id;
      ref.instance.companyName = this.deal.company?.name ?? '';
    });
  };

  isComponentVisible(componentName: any): boolean {
    return this.data?.id != null || this.data?.deal?.id != null
      ? this.accessRightsViewSet.includes(componentName)
      : true;
  }

  isComponentReadOnly(componentName: any): boolean {
    return this.data?.id != null || this.data?.deal?.id != null
      ? !this.accessRightsEditSet.includes(componentName)
      : false;
  }

  displayPrimaryComponent() {
    this.executeFirstVisibleCommand(this.items);

    // this.isLoading = false;
  }

  executeFirstVisibleCommand(items: MenuItem[]): void {
    for (const item of items) {
      if (item.visible !== false) {
        if (item.command) {
          item.command({ originalEvent: null, item });
          if (item.id != 'overviewNewTab' && !item.items?.length) {
            this.isLoading = false;
          }
        }
        if (item.items?.length) {
          this.executeFirstVisibleCommand(item.items);
        }
        return;
      }
    }
  }

  setComponenentReadOnly(data, componentName) {
    if (!this.data?.readOnly) {
      data.isReadOnlyAccessRights = this.isComponentReadOnly(componentName);
      data.field = 'deal';
    }
  }

  getPrivilegeSets(): Observable<any> {
    const { id } = this.data.operation == 'profile' ? this.data : this.data.deal;
    return this.accessRightService.getPrivilegeSetByModuleNameAndId('pipeline', id);
  }

  getOwnerName(): string {
    let names = '-';
    if (!(this.dealOverview.mainInformations?.dealOwners?.length > 0)) return names;

    names = this.dealOverview.mainInformations.dealOwners[0].name;
    for (let index = 1; index < this.dealOverview.mainInformations.dealOwners.length; index++) {
      names += ` , ${this.dealOverview.mainInformations.dealOwners[index].name}`;
    }
    return names;
  }

  private async getCustomModulesInfo() {
    const customFormModules: CustomModuleFormDetails[] = await this.formBuilderService
      .getCustomFormModuleDetailsByModuleNameList(['DEAL', 'ESG', 'STAKEHOLDER', 'SHAREHOLDER', 'COMMITTEE_MEMBER'])
      .toPromise();
    this.customFormModuleDetails = customFormModules.find(
      (module: CustomModuleFormDetails) => module.moduleName === 'DEAL',
    );
    this.esgCustomFormModuleDetails = customFormModules.find(
      (module: CustomModuleFormDetails) => module.moduleName === 'ESG',
    );
    this.stakeholderCustomFormModuleDetails = customFormModules.find(
      (module: CustomModuleFormDetails) => module.moduleName === 'STAKEHOLDER',
    );
    this.shareholderCustomFormModuleDetails = customFormModules.find(
      (module: CustomModuleFormDetails) => module.moduleName === 'SHAREHOLDER',
    );
    this.committeeMemberCustomFormModuleDetails = customFormModules.find(
      (module: CustomModuleFormDetails) => module.moduleName === 'COMMITTEE_MEMBER',
    );
  }

  private createDynamicSectionComponent(customSection: CustomSectionDetails) {
    this.moduleLoadService.loadModule(CustomDynamicSectionComponent).then(() => {
      let data = { ...this.data, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, customSection.sectionName);
      this.container.clear();
      const customDynamicSectionFactory =
        this.moduleLoadService.cfr.resolveComponentFactory(CustomDynamicSectionComponent);
      const customDynamicSectionComponentRef = this.container.createComponent(customDynamicSectionFactory);
      customDynamicSectionComponentRef.instance.data = data;
      customDynamicSectionComponentRef.instance.customSection = customSection;
      customDynamicSectionComponentRef.instance.loadMethod = () => this.loadDealMethod().toPromise();
    });
  }

  private injectDealCompanyDashboardCompanent() {
    this.container.clear();
    const overviewFactory = this.componentFactoryResolver.resolveComponentFactory(
      DealCompanyDashboardContainerComponent,
    );
    const overviewContComponent: ComponentRef<DealCompanyDashboardContainerComponent> = overviewFactory.create(
      this.container.parentInjector,
    );
    let data: any = {
      ...this.data,
      company: this.deal.company,
      deal: this.deal,
      dealOverview: this.dealOverview,
      isGlobal: true,
      isVisibleMetricsSection: this.isComponentVisible('PIPELINE_METRICS'),
      isOwner: this.isOwner,
      relatedToEntity: this.relatedTo,
    };
    this.setComponenentReadOnly(data, 'PIPELINE_PROFILE');
    data.operationOrigin = this.data.operationOrigin;
    overviewContComponent.instance.data = data;
    overviewContComponent.instance.customSection = this.customFormModuleDetails.customSections.find(
      (section) => section.sectionName === 'DEAL.DEAL_ITEMS.PROFILE' && section.isDynamicSection == false,
    );
    overviewContComponent.instance.dataChangeEvent.subscribe((dealOverview) => {
      this.dealOverview = Util.copy(dealOverview);
      this.dataChangeEvent.emit(this.dealOverview);
      // this.headerComponent = DealDetailsHeaderComponent;
    });
    overviewContComponent.instance.spinnerLoading.subscribe((res) => {
      this.isLoading = res;
    });
    overviewContComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
    this.container.insert(overviewContComponent.hostView);
  }
}
