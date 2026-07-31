import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MenuItem } from 'primeng/api';
import { isNil } from 'lodash';
import { ActiveFundsService } from '../../services/active-funds.service';
import { AuditComponent, handleSidebarItemsFocus } from 'utils-lib';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { AlertsComponent } from 'src/app/alerts/components/alerts/alerts.component';
import { AfricinvestEntity, CustomModuleFormDetails, CustomSectionDetails, DocumentLinkedToEnum } from 'models-lib';
import { FollowUpListComponent } from '../../../committee-meeting/components/profile/follow-up-list/follow-up-list.component';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { BidirectionalRelationsListComponent } from '../../../bidirectional-relations/components/bidirectional-relations-list/bidirectional-relations-list.component';
import { MenuItemConfig } from '../../../utils/models/menu-item-config';
import { FundProfileComponent } from '../fund-profile/fund-profile.component';
import { ContactsListComponent } from '../../../contacts/components/contacts-list/contacts-list.component';
import { FundShareholderListComponent } from '../../../fund-shareholder/components/fund-shareholder-list/fund-shareholder-list.component';
import { CapitalCallsDistributionsComponent } from '../../../capital-calls-distributions/components/capital-calls-distributions/capital-calls-distributions.component';
import { PortfolioListComponent } from '../../../portfolio-company/components/portfolio-list/portfolio-list.component';
import { ValuationsListComponent } from '../../../valuation/components/valuations-list/valuations-list.component';
import { CashflowsListComponent } from '../../../investment-cashflows/components/cashflows-list/cashflows-list.component';
import { FundRaisingListComponent } from '../../../fund-raising-opportunity/components/fund-raising-list/fund-raising-list.component';
import { DocumentsListComponent } from '../../../documents/components/documents-list/documents-list.component';
import { NoticesListComponent } from '../../../notices/components/notices-list/notices-list.component';
import { GlobalNoticeDrawdownComponent } from '../../../notices/components/global-notice-drawdown/global-notice-drawdown.component';
import { InvestorCashflowScheduleComponent } from '../../../investor-cashflow-schedule/components/investor-cashflow-schedule/investor-cashflow-schedule.component';
import { FundRaisingOverviewComponent } from '../../../fund-raising-opportunity/components/fund-raising-overview/fund-raising-overview.component';
import { FundRaising } from '../../../fund-raising-opportunity/models/fund-raising';
import { ManagementFeesComponent } from '../management-fees/management-fees.component';
import { TeamComponent } from '../../../team/components/team/team.component';
import { OperationByRoleComponent } from '../../../role-access-management/components/operation-by-role/operation-by-role.component';
import { FundOverview } from '../../models/fund-overview';
import { FundConverter } from '../../../utils/converters/fund-converter';
import { FundRaisingOpportunityService } from '../../../fund-raising-opportunity/services/fund-raising-opportunity.service';
import { FinancialStatementSectionListComponent } from '../financial-statement-section-list/financial-statement-section-list.component';
import { FinancialStatementTypeEnum } from '../../models/financial-statement-type.enum';
import { FundDashboardContainerComponent } from '../fund-dashboard-container/fund-dashboard-container.component';
import { NotificationService } from '../../../utils/services/notification.service';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { Observable } from 'rxjs';
import { LoansListComponent } from '../../../loans/components/loans-list/loans-list.component';
import { PostDetailComponent } from 'src/app/forum/components/post-detail/post-detail.component';
import { FundActivitiesComponent } from 'src/app/crm-activity/components/fund-activities/fund-activities.component';
import { ReceivablesComponent } from 'src/app/receivables/components/receivables/receivables.component';
import { LoanCategoryEnum } from 'src/app/loans/models/LoanCategoryEnum';
import { EventsOverviewComponent } from 'src/app/events/components/events-overview/events-overview.component';
import { FundProfileService } from '../../services/fund-profile.service';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { CustomDynamicSectionComponent } from 'form-builder-lib';
import { ActivityFollowUpListComponent } from 'src/app/follow-up/components/follow-up-list/follow-up-list.component';
import { DocumentSourceDto } from 'src/app/documents/models/documentSourceDto';
import { DocumentsService } from 'src/app/documents/services/documents.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { CommitteeListComponent } from 'src/app/committee-meeting/components/committee-list/committee-list.component';
import { FundLiberationComponent } from '../../../fund-liberation/components/fund-liberation/fund-liberation.component';

@Component({
  selector: 'app-fund-details',
  templateUrl: './fund-details.component.html',
  styleUrls: ['./fund-details.component.css'],
})
export class FundDetailsComponent extends AuditComponent implements OnInit {
  @ViewChild('Container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  @ViewChild('menu', { read: ElementRef }) menu: ElementRef;

  @Output() closeEvent = new EventEmitter();

  items: MenuItem[] = [];
  LoadViewByIndexMap: Map<string, MenuItemConfig> = new Map<string, MenuItemConfig>();
  labels: Map<string, MenuItemConfig> = new Map<string, MenuItemConfig>();
  fundOverview: FundOverview;
  fundConverter: FundConverter;
  isFundOwner: boolean;
  fund: any;
  accessRightsViewSet: any[] = [];
  accessRightsEditSet: any[] = [];
  translateData;
  customFormModuleDetails: CustomModuleFormDetails;
  isLoading: boolean = true;
  documentSources: any[] = [];
  relatedTo: any;
  constructor(
    private translateService: TranslateService,
    public featureToggleService: FeatureToggleService,
    private moduleLoadService: ModuleLoadService,
    private componentFactoryResolver: ComponentFactoryResolver,
    public activeFundsService: ActiveFundsService,
    sharedService: SharedAuditService,
    private fundRaisingOpportunityService: FundRaisingOpportunityService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private notificationService: NotificationService,
    private accessRightsService: AccessRightsService,
    private fundProfileService: FundProfileService,
    private formBuilderService: FormBuilderService,
    public documentService: DocumentsService,
    public searchService: SearchService,
  ) {
    super(sharedService);

    this.fundConverter = new FundConverter();
    this.fundOverview = new FundOverview();
  }

  async ngOnInit() {
    await this.initRelatedTo();
    this.customFormModuleDetails = await this.formBuilderService
      .getCustomFormModuleDetailsByModuleName('FUND')
      .toPromise();
    await this.getFund();
    await this.checkFundOwner(this.data.fund.id);

    await this.getUpdateOperationAccess();

    await this.loadAccessRightsConfig();
    await this.getFundDocumentSources();

    handleSidebarItemsFocus();
  }

  initRelatedTo() {
    let ids = [];
    if (this.data && this.data.fund) ids.push(this.data?.fund?.id);
    this.searchService.getEntitiesByIds(ids).subscribe((res) => {
      this.relatedTo = res;
    });
  }

  getFundDocumentSources() {
    let sourceRelated = new DocumentSourceDto('FUND', null);
    this.documentService.getDocumentsSources(sourceRelated).subscribe((res) => {
      this.documentSources = res;
    });
  }

  executeCommand(item: MenuItem) {
    if (!item.disabled && item.command !== undefined) {
      item.command(null);
    }
  }

  async getUpdateOperationAccess() {
    if (isNil(this.data.hasUpdateAccess)) {
      await this.activeFundsService
        .hasUpdateAccess(this.data.fund.id)
        .toPromise()
        .then((res) => {
          this.data.hasUpdateAccess = res.hasUpdateOperationAccess;
        });
    }
  }

  async checkFundOwner(id: number) {
    await this.activeFundsService
      .checkFundOwner(id)
      .toPromise()
      .then((res) => {
        this.isFundOwner = res.isFundOwner;
      });
  }

  async loadAccessRightsConfig() {
    if (this.data.viewSet ?? this.data.fund.viewSet) {
      this.accessRightsViewSet = this.data.viewSet ?? this.data.fund.viewSet;
      this.accessRightsEditSet = this.data.editSet ?? this.data.fund.editSet;
    } else {
      let res = await this.getPrivilegeSets().toPromise();
      this.accessRightsViewSet = res.viewSet;
      this.accessRightsEditSet = res.editSet;
    }

    await this.populateSidebar();
    this.displayPrimaryComponent();
  }

  async populateSidebar() {
    let translateData;
    this.translateService.get(['CONTACTS', 'FUND', 'DEAL']).subscribe((res) => {
      translateData = res;
    });
    let profileItems: MenuItemConfig[] = [
      new MenuItemConfig(
        'ProfileTab',
        translateData.FUND.OVERVIEW,
        false,
        this.featureToggleService.isVisible('FUND.OVERVIEW'),
        false,
        '',
        () => this.createFundProfile(),
      ),
      new MenuItemConfig(
        'ProfileTab',
        translateData.FUND.NEW_OVERVIEW,
        false,
        this.featureToggleService.isVisible('FUND.NEW_OVERVIEW'),
        false,
        '',
        () => this.createFundContainer(),
      ),
      new MenuItemConfig(
        'ContactsTab',
        translateData.FUND.CONTACTS,
        false,
        this.featureToggleService.isVisible('FUND.CONTACTS'),
        false,
        '',
        this.createContactList,
      ),
    ];
    let fundRaisingItems: MenuItemConfig[] = [
      new MenuItemConfig(
        'FundraisingTab',
        translateData.FUND.FUND_ITEMS.FUNDRAISING,
        false,
        this.featureToggleService.isVisible('FUND.FUND_ITEMS.FUNDRAISING'),
        false,
        '',
        this.createFundRaising,
      ),
      new MenuItemConfig(
        '',
        translateData.FUND.FUND_ITEMS.EVENT,
        false,
        this.featureToggleService.isVisible('FUND.FUND_ITEMS.EVENT'),
        false,
        '',
        this.createEventComponent,
      ),

      new MenuItemConfig(
        '',
        translateData.FUND.FUND_ITEMS.MEETINGS,
        false,
        this.featureToggleService.isVisible('FUND.FUND_ITEMS.MEETINGS'),
        false,
        '',
        this.createFundActivities,
      ),
    ];
    let portfolioManagementItems: MenuItemConfig[] = [
      new MenuItemConfig(
        'PortfolioTab',
        translateData.FUND.PORTFOLIO,
        false,
        this.featureToggleService.isVisible('FUND.PORTFOLIO'),
        false,
        '',
        this.createPortfolio,
      ),

      new MenuItemConfig(
        'CashflowTab',
        translateData.FUND.FUND_ITEMS.CASHFLOWS,
        false,
        this.featureToggleService.isVisible('FUND.FUND_ITEMS.CASHFLOWS'),
        false,
        '',
        this.createCashflows,
      ),
      new MenuItemConfig(
        'Loans',
        translateData.DEAL.DEAL_ITEMS.RECEIVABLES,
        false,
        this.featureToggleService.isVisible('FUND.RECEIVABLES'),
        false,
        '',
        this.insertLoansReceivablesComponent,
      ),
      new MenuItemConfig(
        'Loans',
        translateData.DEAL.DEAL_ITEMS.LOANS,
        false,
        this.featureToggleService.isVisible('FUND.LOANS'),
        false,
        '',
        this.insertLoansComponent,
      ),
    ];

    let investorsItems: MenuItemConfig[] = [
      new MenuItemConfig(
        'InvestorsTab',
        translateData.FUND.FUND_ITEMS.SHAREHOLDING,
        false,
        this.featureToggleService.isVisible('FUND.FUND_ITEMS.SHAREHOLDING'),
        false,
        '',
        this.createShareholding,
      ),
      new MenuItemConfig(
        'LiberationsTab',
        translateData.FUND.FUND_ITEMS.LIBERATION,
        false,
        this.featureToggleService.isVisible('FUND.FUND_ITEMS.LIBERATION'),
        false,
        '',
        this.createLiberation,
      ),
      new MenuItemConfig(
        'NoticesTab',
        translateData.FUND.FUND_ITEMS.NOTICES,
        false,
        this.featureToggleService.isVisible('FUND.FUND_ITEMS.NOTICES'),
        false,
        '',
        this.createNotices,
      ),
      new MenuItemConfig(
        'CapitalCallsandDistributionTab',
        translateData.FUND.FUND_ITEMS.CAPITAL_CALLS,
        false,
        this.featureToggleService.isVisible('FUND.FUND_ITEMS.CAPITAL_CALLS'),
        false,
        '',
        this.createCapitalCallAndDist,
      ),
      new MenuItemConfig(
        'DrawdownsDistributionsTab',
        translateData.FUND.FUND_ITEMS.DRAWDOWNS,
        false,
        this.featureToggleService.isVisible('FUND.FUND_ITEMS.DRAWDOWNS'),
        false,
        '',
        this.createGlobalNotices,
      ),
      new MenuItemConfig(
        'InvestorCashflowTab',
        translateData.FUND.FUND_ITEMS.SCHEDULE,
        false,
        this.featureToggleService.isVisible('FUND.FUND_ITEMS.SCHEDULE'),
        false,
        '',
        this.createInvestorCashflowSchedule,
      ),
      new MenuItemConfig(
        'ManagementFeesTab',
        translateData.FUND.FUND_ITEMS.MANAGEMENT_FEES,
        false,
        this.featureToggleService.isVisible('FUND.FUND_ITEMS.MANAGEMENT_FEES'),
        false,
        '',
        this.createManagementFees,
      ),
    ];
    let financialStatementsItems: MenuItemConfig[] = [
      new MenuItemConfig(
        '',
        translateData.FUND.STATEMENTS.FINANCIAL_POSITION,
        false,
        this.featureToggleService.isVisible('FUND.STATEMENTS.FINANCIAL_POSITION'),
        false,
        '',
        () => this.createFinancialsComponent(FinancialStatementTypeEnum.FINANCIAL_POSITION),
      ),
      new MenuItemConfig(
        '',
        translateData.FUND.STATEMENTS.COMPREHENSIVE_INCOME,
        false,
        this.featureToggleService.isVisible('FUND.STATEMENTS.COMPREHENSIVE_INCOME'),
        false,
        '',
        () => this.createFinancialsComponent(FinancialStatementTypeEnum.COMPREHENSIVE_INCOME),
      ),
      new MenuItemConfig(
        '',
        translateData.FUND.STATEMENTS.CHANGES_IN_NET_ASSETS_ATTRIBUTABLE_TO_THE_PARTNERS,
        false,
        this.featureToggleService.isVisible('FUND.STATEMENTS.CHANGES_IN_NET_ASSETS_ATTRIBUTABLE_TO_THE_PARTNERS'),
        false,
        '',
        () => this.createFinancialsComponent(FinancialStatementTypeEnum.CHANGES_IN_NET_ASSETS),
      ),
      new MenuItemConfig(
        '',
        translateData.FUND.STATEMENTS.CASH_FLOWS,
        false,
        this.featureToggleService.isVisible('FUND.STATEMENTS.CASH_FLOWS'),
        false,
        '',
        () => this.createFinancialsComponent(FinancialStatementTypeEnum.CASHFLOWS),
      ),
    ];
    const FUND_SIDEBAR_SECTIONS = {
      PROFILE: new MenuItemConfig(
        'ProfileTab',
        translateData.FUND.FUND_ITEMS.PROFILE,
        true,
        this.isComponentVisible('FUND_PROFILE') && this.featureToggleService.isVisible('FUND.FUND_ITEMS.PROFILE'),
        false,
        'pi pi-user',
        () => handleSidebarItemsFocus(),
        profileItems,
        'selectedMenu',
        0,
        'FUND.FUND_ITEMS.PROFILE',
      ),
      TEAM: new MenuItemConfig(
        'TeamTab',
        translateData.FUND.FUND_ITEMS.TEAM,
        false,
        this.isComponentVisible('FUND_TEAM') && this.featureToggleService.isVisible('FUND.FUND_ITEMS.TEAM'),
        false,
        'pi pi-users',
        this.createTeam,
        [],
        null,
        1,
        'FUND.FUND_ITEMS.TEAM',
      ),
      INVESTORS: new MenuItemConfig(
        'InvestorsTab',
        translateData.FUND.FUND_ITEMS.INVESTORS,
        true,
        this.isComponentVisible('FUND_INVESTORS') && this.featureToggleService.isVisible('FUND.FUND_ITEMS.INVESTORS'),
        false,
        'fa fa-money',
        () => handleSidebarItemsFocus(),
        investorsItems,
        'selectedMenu',
        2,
        'FUND.FUND_ITEMS.INVESTORS',
      ),
      VALUATION: new MenuItemConfig(
        'ValuationTab',
        translateData.FUND.FUND_ITEMS.VALUATION,
        false,
        this.isComponentVisible('FUND_VALUATION') && this.featureToggleService.isVisible('FUND.FUND_ITEMS.VALUATION'),
        false,
        'fa fa-pencil-square-o',
        this.createValuation,
        [],
        null,
        3,
        'FUND.FUND_ITEMS.VALUATION',
      ),
      PORTFOLIO_MANAGEMENT: new MenuItemConfig(
        'portfolioManagementTab',
        translateData.FUND.FUND_ITEMS.PORTFOLIO_MANAGEMENT ?? 'Portfolio Management',
        true,
        this.isComponentVisible('FUND_PORTFOLIO_MANAGEMENT') &&
          this.featureToggleService.isVisible('FUND.FUND_ITEMS.PORTFOLIO_MANAGEMENT'),
        false,
        'fa fa-briefcase',
        () => handleSidebarItemsFocus(),
        portfolioManagementItems,
        'selectedMenu',
        4,
        'FUND.FUND_ITEMS.PORTFOLIO_MANAGEMENT',
      ),
      FUND_RAISING_AND_ACTIVITIES: new MenuItemConfig(
        'InvestorsTab',
        translateData.FUND.FUND_ITEMS.FUND_RAISING_AND_ACTIVITIES ?? 'Fundraising and Activities',
        true,
        this.isComponentVisible('FUND_FUND_RAISING_AND_ACTIVITIES') &&
          this.featureToggleService.isVisible('FUND.FUND_ITEMS.FUND_RAISING_AND_ACTIVITIES'),
        false,
        'fa fa-list',
        () => handleSidebarItemsFocus(),
        fundRaisingItems,
        'selectedMenu',
        5,
        'FUND.FUND_ITEMS.FUND_RAISING_AND_ACTIVITIES',
      ),
      DOCUMENTS: new MenuItemConfig(
        'DocumentsTab',
        translateData.FUND.DOCUMENTS,
        false,
        this.isComponentVisible('FUND_DOCUMENTS') && this.featureToggleService.isVisible('FUND.DOCUMENTS'),
        false,
        'pi pi-folder',
        this.createDocument,
        [],
        null,
        6,
        'FUND.DOCUMENTS',
      ),
      ACCESS_RIGHTS: new MenuItemConfig(
        'AccessRightsTab',
        translateData.FUND.FUND_ITEMS.ACCESS_RIGHTS,
        false,
        this.isComponentVisible('FUND_ACCESS_RIGHTS') &&
          this.featureToggleService.isVisible('FUND.FUND_ITEMS.ACCESS_RIGHTS'),
        false,
        'pi pi-lock-open',
        this.createRoleBasedAccessMgtComponent,
        [],
        null,
        7,
        'FUND.FUND_ITEMS.ACCESS_RIGHTS',
      ),
      FINANCIAL_STATEMENT: new MenuItemConfig(
        'FinancialStatementsPage',
        translateData.FUND.FUND_ITEMS.FINANCIAL_STATEMENTS,
        true,
        this.isComponentVisible('FUND_FINANCIAL_STATEMENTS') &&
          this.featureToggleService.isVisible('FUND.FUND_ITEMS.FINANCIAL_STATEMENTS'),
        false,
        'pi pi-dollar',
        () => handleSidebarItemsFocus(),
        financialStatementsItems,
        'selectedMenu',
        8,
        'FUND.FUND_ITEMS.FINANCIAL_STATEMENTS',
      ),
      ALERTS: new MenuItemConfig(
        'AlertsandRemindersPage',
        translateData.CONTACTS.ALERTS,
        true,
        this.isComponentVisible('FUND_ALERTS') && this.featureToggleService.isVisible('CONTACTS.ALERTS'),
        false,
        'pi pi-flag      ',
        this.insertAlertsComponent,
        [],
        'selectedMenu',
        9,
        'CONTACTS.ALERTS',
      ),
      COMMITTEES: new MenuItemConfig(
        'Committeslist',
        translateData.FUND.COMMITTEE,
        true,
        this.isComponentVisible('FUND_COMMITTEE') && this.featureToggleService.isVisible('FUND.COMMITTEE'),
        false,
        'pi pi-users',
        () => this.insertCommitteeMeetings(),
        [],
        'selectedMenu',
        10,
        'FUND.COMMITTEE',
      ),
      FOLLOWUPS: new MenuItemConfig(
        '',
        translateData.FUND.FOLLOW_UP,
        false,
        this.isComponentVisible('FUND_FOLLOW_UP') && this.featureToggleService.isVisible('FUND.FOLLOW_UP'),
        this.data == null,
        'pi pi-check-circle',
        () => this.createFollowUpComponent(),
        [],
        null,
        11,
        'FUND.FOLLOW_UP',
      ),

      RELATIONS: new MenuItemConfig(
        'fund-relation-page',
        translateData.FUND.RELATIONS,
        true,
        this.isComponentVisible('FUND_RELATIONS') && this.featureToggleService.isVisible('FUND.FUND.RELATIONS'),
        false,
        'fa fa-link',
        this.createRelationsComponent,
        [],
        'selectedMenu',
        12,
        'FUND.FUND.RELATIONS',
      ),
      FORUM: new MenuItemConfig(
        'Forum',
        'Forum',
        true,
        this.isComponentVisible('FUND_FORUM') && this.featureToggleService.isVisible('FUND.FUND_ITEMS.FORUM'),
        false,
        'pi pi-comments',
        this.createForumComponent,
        [],
        'selectedMenu',
        13,
        'FUND.FUND_ITEMS.FORUM',
      ),
    };
    Object.keys(FUND_SIDEBAR_SECTIONS).forEach((key) => {
      this.LoadViewByIndexMap.set(key, FUND_SIDEBAR_SECTIONS[key]);
    });
    this.items = [...this.LoadViewByIndexMap.values()];
    this.disableCommitteeOnReadOnlyMode();
    this.addDynamicSections();
  }

  disableCommitteeOnReadOnlyMode() {
    if (this.data.readOnly) {
      this.items.forEach((item) => {
        if (item.label === 'Committee') {
          item.visible = false;
        }
      });
    }
  }

  insertAlertsComponent = () => {
    this.moduleLoadService.loadModule(AlertsComponent).then(() => {
      this.container.clear();
      const componentFactory = this.componentFactoryResolver.resolveComponentFactory(AlertsComponent);
      const component = componentFactory.create(this.container.parentInjector);
      let data = { ...this.data, relatedTo: this.convertDataToAE() };
      this.setComponenentReadOnly(data, 'FUND_ALERTS');
      component.instance.data = data;
      this.container.insert(component.hostView);
    });
  };

  insertCommitteeFollowUps = () => {
    this.moduleLoadService.loadModule(FollowUpListComponent).then(() => {
      this.container.clear();
      const factory = this.componentFactoryResolver.resolveComponentFactory(FollowUpListComponent);
      const component = factory.create(this.container.parentInjector);
      // let documentSource = this.documentService.findBySectionName(this.documentSources, 'FUND.DOCUMENTS');

      let data: any = { ...this.data };
      this.setComponenentReadOnly(data, 'FUND_COMMITTEE');
      component.instance.fundMode = true;
      component.instance.data = data;
      this.container.insert(component.hostView);
    });
  };

  insertCommitteeMeetings = () => {
    console.log(this.data);
    this.moduleLoadService.loadModule(CommitteeListComponent).then(() => {
      this.container.clear();
      const factory = this.componentFactoryResolver.resolveComponentFactory(CommitteeListComponent);
      const component = factory.create(this.container.parentInjector);
      let data: any = { ...this.data };
      this.setComponenentReadOnly(data, 'FUND_COMMITTEE');
      component.instance.fundMode = true;
      component.instance.data = data;
      this.container.insert(component.hostView);
    });
  };

  createFollowUpComponent = () => {
    this.moduleLoadService.loadModule(ActivityFollowUpListComponent).then(() => {
      this.container.clear();
      const followUpFactory = this.moduleLoadService.cfr.resolveComponentFactory(ActivityFollowUpListComponent);
      const followUpComponentRef = this.container.createComponent(followUpFactory);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'FUND.FOLLOW_UP');
      let data: any = { ...this.data, documentSource, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, 'FUND_FOLLOW_UP');
      followUpComponentRef.instance.data = data;
      followUpComponentRef.instance.relatedTo = this.convertDataToAE();
      followUpComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };

  createRelationsComponent = () => {
    this.moduleLoadService.loadModule(BidirectionalRelationsListComponent).then(() => {
      this.container.clear();
      const relationListComponentComponentFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        BidirectionalRelationsListComponent,
      );
      const relationListComponentComponentRef = this.container.createComponent(relationListComponentComponentFactory);

      let fundId = this.data.fund.id;
      let data = { ...this.data };
      this.setComponenentReadOnly(data, 'FUND_RELATIONS');
      relationListComponentComponentRef.instance.data = data;
      relationListComponentComponentRef.instance.entityId = fundId;
      relationListComponentComponentRef.instance.loadLinksMethod = this.activeFundsService.getFundLinks(fundId);
      relationListComponentComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };

  /******** Fund Profile items methods ********/
  createFundProfile() {
    this.container.clear();
    const profilefactory = this.componentFactoryResolver.resolveComponentFactory(FundProfileComponent);
    const profileComponent = profilefactory.create(this.container.parentInjector);
    let data = {
      fund: this.data.fund,
      hasUpdateAccess: this.data.hasUpdateAccess,
      isOwner: this.isFundOwner,
      ...this.data,
      relatedToEntity: this.relatedTo,
    };
    this.setComponenentReadOnly(data, 'FUND_PROFILE');
    profileComponent.instance.data = data;
    this.fundOverview.fundProfileComponent = profileComponent.instance;
    this.fundOverview.fundProfileComponent.closeEvent.subscribe(() => this.closeEvent.emit());
    this.container.insert(profileComponent.hostView);
  }

  createFundContainer() {
    this.container.clear();
    const fundContainerfactory = this.componentFactoryResolver.resolveComponentFactory(FundDashboardContainerComponent);
    const fundContainerComponent = fundContainerfactory.create(this.container.parentInjector);
    let data = {
      fund: this.data.fund,
      hasUpdateAccess: this.data.hasUpdateAccess,
      isOwner: this.isFundOwner,
      ...this.data,
      relatedToEntity: this.relatedTo,
    };
    this.setComponenentReadOnly(data, 'FUND_PROFILE');
    fundContainerComponent.instance.data = data;
    fundContainerComponent.instance.dataChangeEvent.subscribe((fund) => (this.fund = fund));
    fundContainerComponent.instance.spinnerLoading.subscribe((res) => {
      this.isLoading = res;
    });
    fundContainerComponent.instance.customSection = this.customFormModuleDetails.customSections.find(
      (section) => section.sectionName === 'FUND.FUND_ITEMS.PROFILE' && section.isDynamicSection == false,
    );
    this.container.insert(fundContainerComponent.hostView);
  }

  // setSelectedStyleClass(rank: number) {
  //     this.items.map(item => {
  //         (this.items.indexOf(item) == rank) ? item.styleClass = 'selectedMenu' : item.styleClass = '';
  //     });
  // }

  createContactList = () => {
    this.moduleLoadService.loadModule(ContactsListComponent).then(() => {
      this.container.clear();
      const contactfactory = this.moduleLoadService.cfr.resolveComponentFactory(ContactsListComponent);
      const contactComponent = contactfactory.create(this.container.parentInjector);
      let data = { ...this.data, fundRelated: true };
      this.setComponenentReadOnly(data, 'FUND_PROFILE');
      contactComponent.instance.fund = this.data.fund;
      contactComponent.instance.fundRelated = true;
      contactComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      contactComponent.instance.data = data;
      this.fundOverview.contactComponent = contactComponent.instance;
      this.container.insert(contactComponent.hostView);
    });
  };

  insertLoansComponent = () => {
    this.moduleLoadService.loadModule(LoansListComponent).then(() => {
      this.container.clear();
      const loanFactory = this.moduleLoadService.cfr.resolveComponentFactory(LoansListComponent);
      const loanComponent = loanFactory.create(this.container.parentInjector);
      let data: any = {
        ...this.data,
      };
      data.loansType = 'INVESTORS';
      this.setComponenentReadOnly(data, 'FUND_PORTFOLIO_MANAGEMENT');
      loanComponent.instance.data = data;
      this.container.insert(loanComponent.hostView);
    });
  };

  insertLoansReceivablesComponent = () => {
    this.moduleLoadService.loadModule(ReceivablesComponent).then(() => {
      this.container.clear();
      const loanReceivablesFactory = this.moduleLoadService.cfr.resolveComponentFactory(ReceivablesComponent);
      const loanReceivablesComponent = loanReceivablesFactory.create(this.container.parentInjector);
      let data: any = {
        ...this.data,
      };
      this.setComponenentReadOnly(data, 'FUND_PORTFOLIO_MANAGEMENT');
      data.loansType = 'INVESTORS';
      data.loanCategory = LoanCategoryEnum.INVESTORS;
      loanReceivablesComponent.instance.data = data;
      this.container.insert(loanReceivablesComponent.hostView);
    });
  };

  createShareholding = () => {
    this.moduleLoadService.loadModule(FundShareholderListComponent).then(() => {
      this.container.clear();
      const shareholdingfactory = this.moduleLoadService.cfr.resolveComponentFactory(FundShareholderListComponent);
      const shareholdingComponent = shareholdingfactory.create(this.container.parentInjector);
      let data = { ...this.data };
      this.setComponenentReadOnly(data, 'FUND_INVESTORS');
      shareholdingComponent.instance.fund = this.data.fund;
      shareholdingComponent.instance.data = data;
      shareholdingComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      this.fundOverview.shareholdingComponent = shareholdingComponent.instance;
      this.container.insert(shareholdingComponent.hostView);
    });
  };
  createLiberation = () => {
    this.moduleLoadService.loadModule(FundLiberationComponent).then(() => {
      this.container.clear();
      const liberationfactory = this.moduleLoadService.cfr.resolveComponentFactory(FundLiberationComponent);
      const liberationComponent = liberationfactory.create(this.container.parentInjector);
      let data = { ...this.data };
      this.setComponenentReadOnly(data, 'FUND_INVESTORS');
      liberationComponent.instance.fund = this.data.fund;
      liberationComponent.instance.data = data;
      liberationComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      // this.fundOverview.liberationComponent = liberationComponent.instance;
      this.container.insert(liberationComponent.hostView);
    });
  };

  createCapitalCallAndDist = () => {
    this.moduleLoadService.loadModule(CapitalCallsDistributionsComponent).then(() => {
      this.container.clear();
      const capitalCallsDistfactory = this.moduleLoadService.cfr.resolveComponentFactory(
        CapitalCallsDistributionsComponent,
      );
      const capitalCallsDistComponent = capitalCallsDistfactory.create(this.container.parentInjector);
      let data = { ...this.data };
      this.setComponenentReadOnly(data, 'FUND_INVESTORS');
      capitalCallsDistComponent.instance.fund = this.fundConverter.toFundName(this.data.fund);
      capitalCallsDistComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      capitalCallsDistComponent.instance.data = data;
      this.fundOverview.capitalCallsDistComponent = capitalCallsDistComponent.instance;
      this.container.insert(capitalCallsDistComponent.hostView);
    });
  };

  createPortfolio = () => {
    this.moduleLoadService.loadModule(PortfolioListComponent).then(() => {
      this.container.clear();
      const portfoliofactory = this.moduleLoadService.cfr.resolveComponentFactory(PortfolioListComponent);
      const portfolioComponent = portfoliofactory.create(this.container.parentInjector);
      let data: any = {};
      data.isGlobal = false;
      data.fund = this.data.fund;
      data.hasUpdateAccess = this.data.hasUpdateAccess;
      this.setComponenentReadOnly(data, 'FUND_PORTFOLIO_MANAGEMENT');
      portfolioComponent.instance.data = { ...this.data, data };
      this.fundOverview.portfolioComponent = portfolioComponent.instance;
      this.container.insert(portfolioComponent.hostView);
    });
  };

  createValuation = () => {
    this.moduleLoadService.loadModule(ValuationsListComponent).then(() => {
      this.container.clear();
      const valuationfactory = this.moduleLoadService.cfr.resolveComponentFactory(ValuationsListComponent);
      const valuationComponent = valuationfactory.create(this.container.parentInjector);
      let data = { ...this.data };
      this.setComponenentReadOnly(data, 'FUND_VALUATION');
      valuationComponent.instance.fund = this.data.fund;
      valuationComponent.instance.data = data;
      valuationComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      this.fundOverview.valuationComponent = valuationComponent.instance;
      this.container.insert(valuationComponent.hostView);
    });
  };

  createCashflows = () => {
    this.moduleLoadService.loadModule(CashflowsListComponent).then(() => {
      this.container.clear();
      const cashflowsfactory = this.moduleLoadService.cfr.resolveComponentFactory(CashflowsListComponent);
      const cashflowsComponent = cashflowsfactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'FUND.FUND_ITEMS.CASHFLOWS');
      let data: any = {
        ...this.data,
        fund: this.data.fund,
        fundRelated: true,
        isGlobal: false,
        hasUpdateAccess: this.data.hasUpdateAccess,
        documentSource,
        relatedToEntity: this.relatedTo,
      };
      this.setComponenentReadOnly(data, 'FUND_PORTFOLIO_MANAGEMENT');
      cashflowsComponent.instance.data = data;
      this.fundOverview.cashflowsComponent = cashflowsComponent.instance;
      this.container.insert(cashflowsComponent.hostView);
    });
  };

  createFundRaising = () => {
    this.moduleLoadService.loadModule(FundRaisingListComponent).then(() => {
      this.container.clear();
      const fundRaisingfactory = this.moduleLoadService.cfr.resolveComponentFactory(FundRaisingListComponent);
      const fundRaisingOpportunitiesComponent = fundRaisingfactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'FUND.FUND_ITEMS.FUNDRAISING');
      this.data['currency'] = {};
      let data = {
        ...this.data,
        fundRaisingRelated: false,
        fundRelated: true,
        fund: this.data.fund,
        hasUpdateAccess: this.data.hasUpdateAccess,
        documentSource,
        relatedToEntity: this.relatedTo,
      };
      this.setComponenentReadOnly(data, 'FUND_FUND_RAISING_AND_ACTIVITIES');
      fundRaisingOpportunitiesComponent.instance.data = data;
      fundRaisingOpportunitiesComponent.instance.onFundRelatedOperation.subscribe((id) => {
        !isNil(id) ? this.editFundRaising(id) : this.addFundRaising();
      });
      this.fundOverview.fundRaisingOpportunitiesComponent = fundRaisingOpportunitiesComponent.instance;
      this.container.insert(fundRaisingOpportunitiesComponent.hostView);
    });
  };

  createDocument = () => {
    this.moduleLoadService.loadModule(DocumentsListComponent).then(() => {
      this.container.clear();
      const cashflowsfactory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentsListComponent);
      const documentsComponent = cashflowsfactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'FUND.DOCUMENTS');
      let data = { documentSource, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, 'FUND_DOCUMENTS');
      documentsComponent.instance.data = data;
      documentsComponent.instance.africinvestEntity = this.data.fund;
      documentsComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      documentsComponent.instance.readOnly = this.data.readOnly;
      documentsComponent.instance.documentLinkedToEnums = [DocumentLinkedToEnum.FUND];
      documentsComponent.instance.revisionId = this.data.revisionId;
      this.fundOverview.documentsInputComponent = documentsComponent.instance;
      this.container.insert(documentsComponent.hostView);
    });
  };

  createFundActivities = () => {
    this.moduleLoadService.loadModule(FundActivitiesComponent).then(() => {
      this.container.clear();
      const fundActivitiesfactory = this.moduleLoadService.cfr.resolveComponentFactory(FundActivitiesComponent);
      const fundActivitiesComponent = fundActivitiesfactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'FUND.FUND_ITEMS.MEETINGS');
      let data = { ...this.data, documentSource, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, 'FUND_FUND_RAISING_AND_ACTIVITIES');
      fundActivitiesComponent.instance.fund = this.fundConverter.toFundName(this.data.fund);
      fundActivitiesComponent.instance.data = data;
      fundActivitiesComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      this.fundOverview.fundActivitiesComponent = fundActivitiesComponent.instance;
      this.container.insert(fundActivitiesComponent.hostView);
    });
  };

  createNotices = () => {
    this.moduleLoadService.loadModule(NoticesListComponent).then(() => {
      this.container.clear();
      const noticesfactory = this.moduleLoadService.cfr.resolveComponentFactory(NoticesListComponent);
      const noticesComponent = noticesfactory.create(this.container.parentInjector);
      let data = {
        ...this.data,
        fund: this.data.fund,
        isGlobal: false,
        hasUpdateAccess: this.data.hasUpdateAccess,
      };
      this.setComponenentReadOnly(data, 'FUND_INVESTORS');
      noticesComponent.instance.data = data;
      this.fundOverview.noticesComponent = noticesComponent.instance;
      this.container.insert(noticesComponent.hostView);
    });
  };

  createGlobalNotices = () => {
    this.moduleLoadService.loadModule(GlobalNoticeDrawdownComponent).then(() => {
      this.container.clear();
      const globalNoticefactory = this.moduleLoadService.cfr.resolveComponentFactory(GlobalNoticeDrawdownComponent);
      const globalNoticesComponent = globalNoticefactory.create(this.container.parentInjector);
      let data = { ...this.data, fund: this.data.fund };
      this.setComponenentReadOnly(data, 'FUND_INVESTORS');
      globalNoticesComponent.instance.data = data;
      this.fundOverview.globalNoticesComponent = globalNoticesComponent.instance;
      this.container.insert(globalNoticesComponent.hostView);
    });
  };

  createInvestorCashflowSchedule = () => {
    this.moduleLoadService.loadModule(InvestorCashflowScheduleComponent).then(() => {
      this.container.clear();
      const investorCfSchedulefactory = this.moduleLoadService.cfr.resolveComponentFactory(
        InvestorCashflowScheduleComponent,
      );
      const investorCfScheduleComponent = investorCfSchedulefactory.create(this.container.parentInjector);
      let data = { ...this.data.fund };
      this.setComponenentReadOnly(data, 'FUND_INVESTORS');
      investorCfScheduleComponent.instance.fund = this.data.fund;
      investorCfScheduleComponent.instance.data = data;
      this.fundOverview.investorCfScheduleComponent = investorCfScheduleComponent.instance;
      this.container.insert(investorCfScheduleComponent.hostView);
    });
  };

  editFundRaising(id: number) {
    this.fundRaisingOpportunityService.getFundRaisingById(id).subscribe((res) => {
      let fundRaising: any = { ...res };
      fundRaising.fundRelated = true;
      fundRaising.editMode = true;
      this.container.clear();
      this.moduleLoadService.loadModule(FundRaisingOverviewComponent).then(() => {
        const fundRaisingfactory = this.moduleLoadService.cfr.resolveComponentFactory(FundRaisingOverviewComponent);
        const fundRaisingComponent = fundRaisingfactory.create(this.container.parentInjector);
        fundRaisingComponent.instance.data = fundRaising;
        fundRaisingComponent.instance.closeEvent.subscribe((res) => {
          fundRaising.actions
            .filter((action) => action.id == undefined)
            .map((act) => fundRaising.actions.splice(fundRaising.actions.indexOf(act), 1));
          fundRaisingComponent.instance.data = fundRaising;
          fundRaisingComponent.instance.ngOnInit();
        });
        // this.fundRaisingComponent = fundRaisingComponent.instance;
        this.container.insert(fundRaisingComponent.hostView);
      });
    });
  }

  addFundRaising() {
    let fr: FundRaising = new FundRaising();
    fr.fundName = this.data.fund;
    this.moduleLoadService.loadModule(FundRaisingOverviewComponent).then(() => {
      this.container.clear();
      const fundRaisingfactory = this.moduleLoadService.cfr.resolveComponentFactory(FundRaisingOverviewComponent);
      const fundRaisingComponent = fundRaisingfactory.create(this.container.parentInjector);
      fundRaisingComponent.instance.data = fr;
      fundRaisingComponent.instance.data.fundRelated = true;
      fundRaisingComponent.instance.data.editMode = true;
      fundRaisingComponent.instance.closeEvent.subscribe((res) => {
        fr.actions = [];
        fundRaisingComponent.instance.data = fr;
        fundRaisingComponent.instance.ngOnInit();
      });
      this.fundOverview.fundRaisingComponent = fundRaisingComponent.instance;
      this.container.insert(fundRaisingComponent.hostView);
    });
  }

  createManagementFees = () => {
    this.container.clear();
    const componentfactory = this.componentFactoryResolver.resolveComponentFactory(ManagementFeesComponent);
    const component = componentfactory.create(this.container.parentInjector);
    let data = { ...this.data, fund: this.data.fund };
    this.setComponenentReadOnly(data, 'FUND_INVESTORS');
    component.instance.data = data;
    // this.fundOverview.fundProfileComponent = profileComponent.instance;
    this.container.insert(component.hostView);
  };

  createTeam = () => {
    this.moduleLoadService.loadModule(TeamComponent).then(() => {
      this.container.clear();
      const teamFactory = this.moduleLoadService.cfr.resolveComponentFactory(TeamComponent);
      const component = teamFactory.create(this.container.parentInjector);
      let data = {
        ...this.data,
        fund: this.data.fund,
        isDefaultTeamMode: false,
        hasUpdateAccess: this.data.hasUpdateAccess,
      };
      this.setComponenentReadOnly(data, 'FUND_TEAM');
      component.instance.data = data;
      this.container.insert(component.hostView);
    });
  };

  createRoleBasedAccessMgtComponent = () => {
    this.moduleLoadService.loadModule(OperationByRoleComponent).then(() => {
      this.container.clear();
      const componentFactory = this.moduleLoadService.cfr.resolveComponentFactory(OperationByRoleComponent);
      const component = componentFactory.create(this.container.parentInjector);
      let revisionId = isNil(this.data.readOnly) ? 0 : this.data.revisionId;
      let data = {
        ...this.data,
        fundId: this.data.fund.id,
        hasUpdateAccess: this.data.hasUpdateAccess,
        isFundRBAC: true,
        revisionId,
      };
      this.setComponenentReadOnly(data, 'FUND_ACCESS_RIGHTS');
      component.instance.data = data;
      this.container.insert(component.hostView);
    });
  };

  /******** fund statements methods  *********/

  createFinancialsComponent(section) {
    this.container.clear();
    const componentfactory = this.componentFactoryResolver.resolveComponentFactory(
      FinancialStatementSectionListComponent,
    );
    const component = componentfactory.create(this.container.parentInjector);
    let data = {
      readOnly: this.data.readOnly,
      section,
      fund: this.data.fund,
      hasUpdateAccess: this.data.hasUpdateAccess,
      revisionId: this.data.revisionId,
    };
    this.setComponenentReadOnly(data, 'FUND_FINANCIAL_STATEMENTS');
    component.instance.data = data;
    this.container.insert(component.hostView);
  }

  createForumComponent = () => {
    this.moduleLoadService.loadModule(PostDetailComponent).then(() => {
      this.container.clear();
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'FUND.FUND_ITEMS.FORUM');
      let data = {
        ...this.data,
        entity: this.data.fund,
        entityRelated: true,
        documentSource,
        relatedToEntity: this.relatedTo,
      };
      this.setComponenentReadOnly(data, 'FUND_FORUM');
      const componentFactory = this.moduleLoadService.cfr.resolveComponentFactory(PostDetailComponent);
      const component = componentFactory.create(this.container.parentInjector);
      component.instance.data = data;
      this.container.insert(component.hostView);
    });
  };

  createEventComponent = () => {
    this.moduleLoadService.loadModule(EventsOverviewComponent).then(() => {
      this.container.clear();
      const eventfactory = this.moduleLoadService.cfr.resolveComponentFactory(EventsOverviewComponent);
      const eventComponent = eventfactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'FUND.FUND_ITEMS.EVENT');
      let data = { ...this.data, documentSource, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, 'FUND_FUND_RAISING_AND_ACTIVITIES');
      eventComponent.instance.data = data;
      eventComponent.instance.fund = this.data.fund;
      this.container.insert(eventComponent.hostView);
    });
  };

  convertDataToAE(): AfricinvestEntity {
    console.log('data to be converted==>', this.data);
    let ae = new AfricinvestEntity();
    ae.id = this.data.fund.id;
    ae.name = this.data.fund.name;
    ae.subType = 'Fund';
    ae.type = 'FUND';
    return ae;
  }

  isComponentVisible(componentName: any): boolean {
    return this.data?.id != null || this.data?.fund?.id != null
      ? this.accessRightsViewSet.includes(componentName)
      : true;
  }

  isComponentReadOnly(componentName: any): boolean {
    return this.data?.id != null || this.data?.fund?.id != null
      ? !this.accessRightsEditSet.includes(componentName)
      : false;
  }

  setComponenentReadOnly(data, componentName) {
    if (!this.data?.readOnly) {
      data.audit = false;
      data.isReadOnlyAccessRights = this.isComponentReadOnly(componentName);
      data.field = 'company';
    }
  }

  displayPrimaryComponent() {
    this.executeFirstVisibleCommand(this.items);

    this.isLoading = false;
  }

  executeFirstVisibleCommand(items: MenuItem[]): void {
    for (const item of items) {
      if (item.visible !== false) {
        if (item.command) {
          item.command({ originalEvent: null, item });
        }
        if (item.items?.length) {
          this.executeFirstVisibleCommand(item.items);
        }
        return;
      }
    }
  }

  getPrivilegeSets(): Observable<any> {
    let id = this.data.id ?? this.data.fund.id;
    return this.accessRightsService.getPrivilegeSetByModuleNameAndId('fund', id);
  }

  getOwnerName(): string {
    let names = '';
    if (!(this.fund.fundOwners?.length > 0)) return names;

    names = this.fund.fundOwners[0].name;
    for (let index = 1; index < this.fund.fundOwners.length; index++) {
      names += ` , ${this.fund.fundOwners[index].name}`;
    }
    return names;
  }

  async getFund() {
    if (!isNil(this.data) && !isNil(this.data.fund)) {
      await this.getFundFromSource(this.data.fund.id, this.data.revisionId)
        .toPromise()
        .then((res) => {
          this.fund = { ...res };
          if (!isNil(this.fund.fundOwners))
            this.fund.fundOwners.forEach((fundOwner) => {
              fundOwner.name = `${fundOwner.firstName} ${fundOwner.lastName}`;
            });
        });
    } else {
      this.fund.fundOwners = [{ ...this.notificationService.user }];
      if (!isNil(this.fund.fundOwners))
        this.fund.fundOwners.forEach((fundOwner) => {
          fundOwner.name = `${fundOwner.firstName} ${fundOwner.lastName}`;
        });
    }
  }

  getFundFromSource(id: number, revisionId: number): Observable<any> {
    if (isNil(revisionId)) {
      return this.fundProfileService.getFund(id);
    }
    return this.fundProfileService.getFundAtSpecificRevision(id, revisionId);
  }

  private addDynamicSections() {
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
  }

  private createDynamicSectionComponent(customSection: CustomSectionDetails) {
    this.moduleLoadService.loadModule(CustomDynamicSectionComponent).then(() => {
      this.container.clear();
      let data = { ...this.data, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, customSection.sectionName);
      const customDynamicSectionFactory =
        this.moduleLoadService.cfr.resolveComponentFactory(CustomDynamicSectionComponent);
      const customDynamicSectionComponentRef = this.container.createComponent(customDynamicSectionFactory);
      customDynamicSectionComponentRef.instance.data = data;
      customDynamicSectionComponentRef.instance.customSection = customSection;
      customDynamicSectionComponentRef.instance.loadMethod = () =>
        this.getFundFromSource(this.data.fund.id, this.data.revisionId).toPromise();
    });
  }
}
