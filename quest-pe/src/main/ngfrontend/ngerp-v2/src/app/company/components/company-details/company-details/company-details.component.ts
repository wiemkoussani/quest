import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  OnDestroy,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MenuItem } from 'primeng/api';
import { FinancialsComponent } from 'src/app/financials/components/financials/financials.component';
import { ModuleLoadService } from '../../../../utils/services/module-load.service';
import { OperationByRoleComponent } from 'src/app/role-access-management/components/operation-by-role/operation-by-role.component';
import { CompanyService } from 'src/app/company/services/company.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { AuditComponent, handleSidebarItemsFocus } from 'utils-lib';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { FollowUpListComponent } from '../../../../committee-meeting/components/profile/follow-up-list/follow-up-list.component';
import { BidirectionalRelationsListComponent } from '../../../../bidirectional-relations/components/bidirectional-relations-list/bidirectional-relations-list.component';
import { MenuItemConfig } from '../../../../utils/models/menu-item-config';
import {
  AfricinvestEntity,
  CompanyDetails,
  DealDetails,
  OverviewFieldsConfigurationsMap,
  NotificationStatusEnum,
  NotificationTypeEnum,
  EntityEnum,
  CustomModuleFormDetails,
  CustomSectionDetails,
  DocumentLinkedToEnum,
} from 'models-lib';
import { Observable } from 'rxjs';
import { isNil } from 'lodash';
import { CONFIG } from '../../../../../environments/overviewFieldsConfig';
import { ActivitiesMeetingsComponent } from '../../../../pipeline/components/deal-details/profile/activities-meetings/activities-meetings.component';
import { DocumentsListComponent } from '../../../../documents/components/documents-list/documents-list.component';
import { ShareholdingGovernanceOverviewComponent } from '../../../../shareholders-and-governance/components/shareholding-governance-overview/shareholding-governance-overview.component';
import { CoInvestorsComponent } from '../../../../co-investors/components/co-investors/co-investors.component';
import { EsgWindowComponent } from '../../../../esg/components/esg/esg-window/esg-window.component';
import { ActionPlanComponent } from '../../../../esg/components/esg/action-plan/action-plan.component';
import { CompanyMetricsComponent } from '../../../../deliverables/components/company-metrics/company-metrics.component';
import { ImpactDataComponent } from '../../../../esg/components/esg/impact-data/impact-data.component';
import { AlertsComponent } from '../../../../alerts/components/alerts/alerts.component';
import { ReceivablesComponent } from '../../../../receivables/components/receivables/receivables.component';
import { DealKeyContactsComponent } from '../../../../pipeline/components/deal-details/profile/deal-key-contacts/deal-key-contacts.component';
import { EditCompanyDetailsComponent } from '../../edit-company-details/edit-company-details.component';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { FormBuilderService } from '../../../../custom-form/services/form-builder.service';
import { CustomDynamicSectionComponent } from 'form-builder-lib';
import { ActivityFollowUpListComponent } from 'src/app/follow-up/components/follow-up-list/follow-up-list.component';
import { DocumentSourceDto } from 'src/app/documents/models/documentSourceDto';
import { DocumentsService } from 'src/app/documents/services/documents.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { CommitteeListComponent } from 'src/app/committee-meeting/components/committee-list/committee-list.component';
import { CompanyOverviewComponent } from '../../company-overview/company-overview.component';
import { CompanyNewsComponent } from '../../company-news/company-news.component';

@Component({
  selector: 'app-company-details',
  templateUrl: './company-details.component.html',
  styleUrls: ['./company-details.component.css'],
})
export class CompanyDetailsComponent extends AuditComponent implements OnInit, OnDestroy {
  @ViewChild('Container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  data: any;
  @Output() closeEvent: EventEmitter<any>;

  company: any;
  canUpdateOwner: boolean = false;
  items: MenuItem[] = [];
  translateItems: any;
  fieldSetsWithRelatedFields: any = {};
  menuItemsMap: Map<string, MenuItemConfig> = new Map<string, MenuItemConfig>();
  @ViewChild('menu', { read: ElementRef }) menu: ElementRef;
  accessRightsViewSet: any[] = [];
  accessRightsEditSet: any[] = [];
  overviewFieldsKeysConfiguration: Map<string, string>;
  customFormModuleDetails: CustomModuleFormDetails;
  isSpinnerLoading = true;

  documentSources: any[] = [];
  relatedTo: any;

  constructor(
    private translateService: TranslateService,
    private globalMessageService: GlobalMessageService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private companyService: CompanyService,
    private moduleLoadService: ModuleLoadService,
    private featureToggleService: FeatureToggleService,
    private elementRef: ElementRef,
    private formBuilderService: FormBuilderService,
    public documentService: DocumentsService,
    public searchService: SearchService,
    private accessRightService?: AccessRightsService,
    sharedService?: SharedAuditService,
  ) {
    super(sharedService);
    this.fieldSetsWithRelatedFields = CONFIG.FieldSetsConfig;
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldLABELTOPROPERTY;

    this.translateService.get(['COMPANY', 'ESG', 'ALERTS', 'RECEIVABLE', 'DEAL']).subscribe((res) => {
      this.translateItems = res;
    });
  }

  async ngOnInit() {
    this.customFormModuleDetails = await this.formBuilderService
      .getCustomFormModuleDetailsByModuleName('COMPANY')
      .toPromise();

    await this.companyService
      .hasUpdateAccess(this.data.id)
      .toPromise()
      .then((res) => {
        this.data.hasUpdateAccess = res.hasUpdateOperationAccess;
      });
    await this.getCompanyDocumentSources();
    await this.initRelatedTo();
    await this.companyService
      .checkCompanyOwner(this.data.id)
      .toPromise()
      .then((res) => {
        this.canUpdateOwner = res.canUpdateOwner;
        if (!res.isOwner) {
          this.items.filter((item) => item.label == 'Access Rights').map((itm) => (itm.visible = false));
        }
      });
    await this.loadAccessRightConfiguration();

    handleSidebarItemsFocus();
    if (this.menu?.nativeElement) {
      MenuItemConfig.openMenu(this.menu);
    }
  }
  initRelatedTo() {
    let ids = [];
    if (this.data) ids.push(this.data.id);
    this.searchService.getEntitiesByIds(ids).subscribe((res) => {
      this.relatedTo = res;
    });
  }

  createOverviewComponent = () => {
    this.moduleLoadService.loadModule(CompanyOverviewComponent).then(() => {
      this.container.clear();
      const factory = this.componentFactoryResolver.resolveComponentFactory(CompanyOverviewComponent);
      const ref = this.container.createComponent(factory);
      const documentSource = this.documentService.findBySectionName(
        this.documentSources,
        'COMPANY.COMPANY_ITEMS.PROFILE',
      );
      const data = {
        ...this.data,
        documentSource,
        relatedToEntity: this.relatedTo,
      };
      this.setComponenentReadOnly(data, 'COMPANY_PROFILE');
      ref.instance.data = data;
      ref.instance.accessRightsViewSet = this.accessRightsViewSet;
      ref.instance.accessRightsEditSet = this.accessRightsEditSet;
      ref.instance.customSection = this.customFormModuleDetails.customSections.find(
        (section) => section.sectionName === 'COMPANY.COMPANY_ITEMS.PROFILE' && section.isDynamicSection === false,
      );
      ref.instance.dataChangeEvent.subscribe((res) => this.dataChangeEvent.emit(res));
      if (isNil(this.data)) {
        ref.instance.closeEvent.subscribe(() => this.closeWindow());
      }
    });
  };

  getCompanyDocumentSources() {
    let sourceRelated = new DocumentSourceDto('COMPANY', null);
    this.documentService.getDocumentsSources(sourceRelated).subscribe((res) => {
      console.log(res);
      this.documentSources = res;
    });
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
      const customDynamicSectionFactory =
        this.moduleLoadService.cfr.resolveComponentFactory(CustomDynamicSectionComponent);
      const customDynamicSectionComponentRef = this.container.createComponent(customDynamicSectionFactory);
      let data = { ...this.data, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, customSection.sectionName);
      customDynamicSectionComponentRef.instance.data = data;
      customDynamicSectionComponentRef.instance.customSection = customSection;
      customDynamicSectionComponentRef.instance.loadMethod = () =>
        this.getCompanyAtSpecificRevision(this.data.id, this.data.revisionId).toPromise();
    });
  }

  async loadAccessRightConfiguration() {
    const hasValidIds = this.data?.id ?? this.data?.contact?.id;

    if (!hasValidIds) {
      await this.populateSideBar();
      this.displayPrimaryComponent();
      return;
    }

    if (this.data.viewSet) {
      this.accessRightsViewSet = this.data.viewSet;
      this.accessRightsEditSet = this.data.editSet;
    } else {
      const res = await this.getPrivilegeSets().toPromise();
      this.accessRightsViewSet = res.viewSet;
      this.accessRightsEditSet = res.editSet;
    }

    await this.populateSideBar();
    this.displayPrimaryComponent();
  }

  displayPrimaryComponent() {
    if (
      this.featureToggleService.isVisible('COMPANY.COMPANY_ITEMS.PROFILE') &&
      this.isComponentVisible('COMPANY_PROFILE')
    ) {
      this.isSpinnerLoading = false;
      this.createOverviewComponent();
      return;
    }

    this.executeFirstVisibleCommand(this.items);
    this.isSpinnerLoading = false;
  }

  executeFirstVisibleCommand(items: MenuItem[]): void {
    for (const item of items) {
      if (item.visible !== false) {
        if (item.command) {
          item.command({ originalEvent: null, item });
          return;
        }
        if (item.items?.length) {
          this.executeFirstVisibleCommand(item.items);
          return;
        }
      }
    }
  }

  async populateSideBar() {
    let profileItems: MenuItemConfig[] = [
      new MenuItemConfig(
        'aboutthecompany',
        this.translateItems.COMPANY.ABOUT_THE_COMPANY,
        false,
        this.featureToggleService.isVisible('COMPANY.ABOUT_THE_COMPANY'),
        false,
        '',
        () => this.createOverviewComponent(),
      ),
      new MenuItemConfig(
        'ActivitiesandMeetings',
        this.translateItems.COMPANY.ACTIVITIES_AND_MEETINGS,
        false,
        this.featureToggleService.isVisible('COMPANY.ACTIVITIES_AND_MEETINGS'),
        false,
        '',
        () => this.createActivityMeetingsComponent(),
      ),
      new MenuItemConfig(
        'ContactListCompany',
        this.translateItems.DEAL.DEAL_ITEMS.KEY_CONTACT,
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.KEY_CONTACT'),
        false,
        '',
        () => this.createContactsComponent(),
      ),
      new MenuItemConfig(
        'govcompany',
        this.translateItems.COMPANY.SHAREHOLDERS_AND_GOVERNANCE,
        false,
        this.featureToggleService.isVisible('COMPANY.SHAREHOLDERS_AND_GOVERNANCE'),
        false,
        '',
        () => this.createShareholdingComponent(),
      ),
      new MenuItemConfig(
        'coInvcompany',
        this.translateItems.COMPANY.CO_INVESTORS,
        false,
        this.featureToggleService.isVisible('COMPANY.CO_INVESTORS'),
        false,
        '',
        () => this.createCoInvestorComponent(),
      ),
      new MenuItemConfig('DocumentsCompany', this.translateItems.COMPANY.DOCUMENTS, false, true, false, '', () =>
        this.createDocumentsComponent(),
      ),
    ];

    let esgItems: MenuItemConfig[] = [
      new MenuItemConfig(
        '',
        this.translateItems.ESG.ESGFIRSTTAP,
        false,
        this.featureToggleService.isVisible('ESG.ESGFIRSTTAP'),
        false,
        '',
        () => this.createFicheESGComponent(),
      ),
      new MenuItemConfig(
        '',
        this.translateItems.ESG.ACTION_PLAN,
        false,
        this.featureToggleService.isVisible('ESG.ACTION_PLAN'),
        false,
        '',
        () => this.createEsgActionPlanComponent(),
      ),
      new MenuItemConfig(
        '',
        this.translateItems.ESG.IMPACT_DATA,
        false,
        this.featureToggleService.isVisible('ESG.IMPACT_DATA'),
        false,
        '',
        () => this.createImpactDataComponent(),
      ),
      new MenuItemConfig('', 'Documents', false, true, false, '', () => this.createDocumentsComponent()),
    ];
    let alertsItems: MenuItemConfig[] = [
      new MenuItemConfig(
        '',
        this.translateItems.ALERTS.ALERTS,
        false,
        this.featureToggleService.isVisible('ALERTS.ALERTS'),
        false,
        '',
        () => this.createAlertComponent(),
      ),
      new MenuItemConfig(
        '',
        this.translateItems.RECEIVABLE.RECEIVABLES.RECEIVABLES,
        false,
        this.featureToggleService.isVisible('RECEIVABLE.RECEIVABLES.RECEIVABLES'),
        false,
        '',
        () => this.createReceivableComponent(),
      ),
    ];

    const COMPANY_SIDEBAR_SECTIONS = {
      PROFILE: new MenuItemConfig(
        'profileMenuItem',
        this.translateItems.COMPANY.COMPANY_ITEMS.PROFILE,
        true,
        this.featureToggleService.isVisible('COMPANY.COMPANY_ITEMS.PROFILE') &&
          this.isComponentVisible('COMPANY_PROFILE'),
        false,
        'pi pi-user',
        () => handleSidebarItemsFocus(),
        profileItems,
        'selectedMenu',
        0,
        'COMPANY.COMPANY_ITEMS.PROFILE',
      ),
      ALERTS: new MenuItemConfig(
        '',
        this.translateItems.COMPANY.COMPANY_ITEMS.ALERTS_AND_RECEIVABLES,
        true,
        this.featureToggleService.isVisible('COMPANY.COMPANY_ITEMS.ALERTS_AND_RECEIVABLES') &&
          this.isComponentVisible('COMPANY_ALERTS'),
        false,
        '',
        () => handleSidebarItemsFocus(),
        alertsItems,
        null,
        1,
        'COMPANY.COMPANY_ITEMS.ALERTS_AND_RECEIVABLES',
      ),
      FINANCIALS: new MenuItemConfig(
        '',
        this.translateItems.COMPANY.COMPANY_ITEMS.FINANCIALS,
        true,
        this.featureToggleService.isVisible('COMPANY.COMPANY_ITEMS.FINANCIALS') &&
          this.isComponentVisible('COMPANY_FINANCIAL'),
        false,
        'pi pi-dollar',
        () => this.createFinancialsComponents(),
        [],
        null,
        2,
        'COMPANY.COMPANY_ITEMS.FINANCIALS',
      ),
      ESG: new MenuItemConfig(
        '',
        this.translateItems.COMPANY.COMPANY_ITEMS.ESG,
        true,
        this.featureToggleService.isVisible('COMPANY.COMPANY_ITEMS.ESG') && this.isComponentVisible('COMPANY_ESG'),
        false,
        'fa fa-tree',
        () => handleSidebarItemsFocus(),
        esgItems,
        null,
        3,
        'COMPANY.COMPANY_ITEMS.ESG',
      ),
      ACCESS_RIGHTS: new MenuItemConfig(
        'AccessRightstab',
        this.translateItems.COMPANY.COMPANY_ITEMS.ACCESS_RIGHTS,
        false,
        this.featureToggleService.isVisible('COMPANY.COMPANY_ITEMS.ACCESS_RIGHTS') &&
          this.isComponentVisible('COMPANY_ACCESS_RIGHTS'),
        false,
        'pi pi-lock-open',
        () => this.createAccessMgmntComponent(),
        [],
        null,
        4,
        'COMPANY.COMPANY_ITEMS.ACCESS_RIGHTS',
      ),
      COMMITTEES: new MenuItemConfig(
        'Committeslist',
        this.translateItems.COMPANY.COMPANY_ITEMS.COMMITTEE,
        true,
        this.featureToggleService.isVisible('COMPANY.COMPANY_ITEMS.COMMITTEE') &&
          this.isComponentVisible('COMPANY_COMMITTEE') &&
          this.data.category == 'DEAL',
        false,
        'pi pi-users',
        () => this.insertCommitteeMeetings(),
        [],
        'selectedMenu',
        5,
        'COMPANY.COMPANY_ITEMS.COMMITTEE',
      ),
      FOLLOWUPS: new MenuItemConfig(
        '',
        this.translateItems.COMPANY.COMPANY_ITEMS.FOLLOW_UP,
        false,
        this.featureToggleService.isVisible('COMPANY.COMPANY_ITEMS.FOLLOW_UP') &&
          this.isComponentVisible('COMPANY_FOLLOW_UP'),
        this.data == null,
        'pi pi-check-circle',
        () => this.createFollowUpComponent(),
        [],
        null,
        6,
        'COMPANY.COMPANY_ITEMS.FOLLOW_UP',
      ),
      RELATIONS: new MenuItemConfig(
        'Relationstab',
        this.translateItems.COMPANY.COMPANY_ITEMS.RELATIONS,
        true,
        this.featureToggleService.isVisible('COMPANY.COMPANY_ITEMS.RELATIONS') &&
          this.isComponentVisible('COMPANY_RELATIONS'),
        false,
        'fa fa-link',
        this.createRelationsComponent,
        [],
        'selectedMenu',
        7,
        'COMPANY.COMPANY_ITEMS.RELATIONS',
      ),
      NEWS: new MenuItemConfig(
        'Newstab',
        'News',
        true,
        true,
        false,
        'fas fa-newspaper',
        () => this.createNewsComponent(),
        [],
        'selectedMenu',
        8,
        'COMPANY.COMPANY_ITEMS.NEWS',
      ),
    };
    this.menuItemsMap = new Map<string, MenuItemConfig>();
    Object.keys(COMPANY_SIDEBAR_SECTIONS).forEach((key) => {
      this.menuItemsMap.set(key, COMPANY_SIDEBAR_SECTIONS[key]);
    });
    this.items = [...this.menuItemsMap.values()];
    this.addDynamicSections();
  }

  insertCommitteeFollowUps = () => {
    console.log(this.data);
    this.moduleLoadService.loadModule(FollowUpListComponent).then(() => {
      this.container.clear();
      const factory = this.componentFactoryResolver.resolveComponentFactory(FollowUpListComponent);
      const component = factory.create(this.container.parentInjector);
      let data: any = { ...this.data };
      this.setComponenentReadOnly(data, 'COMPANY_COMMITTEE');
      component.instance.companyMode = true;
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
      let data: any = { company: this.data };
      this.setComponenentReadOnly(data, 'COMPANY_COMMITTEE');
      component.instance.companyMode = true;
      component.instance.data = data;
      this.container.insert(component.hostView);
    });
  };

  createRelationsComponent = () => {
    this.moduleLoadService.loadModule(BidirectionalRelationsListComponent).then(() => {
      this.container.clear();
      const relationListComponentComponentFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        BidirectionalRelationsListComponent,
      );
      const relationListComponentComponentRef = this.container.createComponent(relationListComponentComponentFactory);
      let data = { ...this.data };
      this.setComponenentReadOnly(data, 'COMPANY_RELATIONS');
      relationListComponentComponentRef.instance.data = data;
      relationListComponentComponentRef.instance.entityId = this.data.id;
      relationListComponentComponentRef.instance.loadLinksMethod = this.companyService.getCompanyLinks(this.data.id);
      relationListComponentComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };

  private createFinancialsComponents() {
    this.moduleLoadService.originModule = 'FinancialsModule';
    let data: any = { company: this.data };
    this.moduleLoadService.loadModule(FinancialsComponent).then(() => {
      this.container.clear();

      const financialsFactory = this.moduleLoadService.cfr.resolveComponentFactory(FinancialsComponent);
      const financialsComponent = financialsFactory.create(this.container.parentInjector);
      this.setComponenentReadOnly(data, 'COMPANY_FINANCIAL');
      financialsComponent.instance.company = this.data;
      financialsComponent.instance.data = { ...this.data, data };
      financialsComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      this.container.insert(financialsComponent.hostView);
    });
  }

  createAccessMgmntComponent() {
    this.moduleLoadService.loadModule(OperationByRoleComponent).then(() => {
      const componentFactory = this.moduleLoadService.cfr.resolveComponentFactory(OperationByRoleComponent);
      this.container.clear();
      const componentRef = this.container.createComponent(componentFactory);
      let data: any = {
        ...this.data,
        company: this.data,
        hasUpdateAccess: this.data.hasUpdateAccess,
        readOnly: this.data.readOnly,
        revisionId: this.data.revisionId,
      };
      this.setComponenentReadOnly(data, 'COMPANY_ACCESS_RIGHTS');
      componentRef.instance.data = data;
    });
  }

  /*****  company Profile items Methodes *********/
  public createAboutTheCompanyComponent() {
    this.getCompanyAtSpecificRevision(this.data.id, this.data.revisionId).subscribe((res) => {
      this.moduleLoadService.loadModule(EditCompanyDetailsComponent).then(() => {
        this.container.clear();
        const aboutTheCompanyFactory = this.moduleLoadService.cfr.resolveComponentFactory(EditCompanyDetailsComponent);
        const abouTheCompanyComponent = aboutTheCompanyFactory.create(this.container.parentInjector);
        let documentSource = this.documentService.findBySectionName(
          this.documentSources,
          'COMPANY.COMPANY_ITEMS.PROFILE',
        );
        let data: any = {
          data: {
            ...this.data,
            companyId: this.data.id,
            hasUpdateAccess: this.data.hasUpdateAccess,
            canUpdateOwner: this.canUpdateOwner,
            documentSource,
            relatedToEntity: this.relatedTo,
          },
        };
        this.setComponenentReadOnly(data, 'COMPANY_PROFILE');
        abouTheCompanyComponent.instance.data = data;
        abouTheCompanyComponent.instance.data.deal = new DealDetails();
        abouTheCompanyComponent.instance.data.editCompanyProfileMode = true;
        abouTheCompanyComponent.instance.data.company = new CompanyDetails();
        abouTheCompanyComponent.instance.data.company.convertToCompany(res);
        abouTheCompanyComponent.instance.data.isFillMandatoryMode = false;
        abouTheCompanyComponent.instance.data.fromTaskOpportunity = false;
        abouTheCompanyComponent.instance.data.countriesOfOperations = res.countriesOfOperations;
        abouTheCompanyComponent.instance.data.fieldSetsWithRelatedFields = this.fieldSetsWithRelatedFields;
        abouTheCompanyComponent.instance.closeEvent.subscribe((val) => this.closeEvent.emit());
        abouTheCompanyComponent.instance.companyUpdated.subscribe(() => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.COMPANY,
          );
          this.dataChangeEvent.emit('save');
          this.closeEvent.emit();
        });
        abouTheCompanyComponent.instance.spinnerLoading.subscribe((res) => {
          this.isSpinnerLoading = res;
        });
        this.container.insert(abouTheCompanyComponent.hostView);
      });
    });
  }

  getCompanyAtSpecificRevision(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.companyService.getCompany(id);
    }
    return this.companyService.getCompanyAtSpecificRevision(id, revisionId);
  }

  private createActivityMeetingsComponent() {
    this.moduleLoadService.loadModule(ActivitiesMeetingsComponent).then(() => {
      this.container.clear();
      const activitiesMeetingsFactory = this.moduleLoadService.cfr.resolveComponentFactory(ActivitiesMeetingsComponent);
      const activitiesMeetingsComponent = activitiesMeetingsFactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(
        this.documentSources,
        'COMPANY.ACTIVITIES_AND_MEETINGS',
      );
      let data: any = { ...this.data, company: this.data, documentSource, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, 'COMPANY_PROFILE');
      activitiesMeetingsComponent.instance.data = data;
      activitiesMeetingsComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      this.container.insert(activitiesMeetingsComponent.hostView);
    });
  }

  private createContactsComponent() {
    console.log('contacts');
    let entity = this.data;
    this.moduleLoadService.loadModule(DealKeyContactsComponent).then(() => {
      this.container.clear();
      const contactsFactory = this.moduleLoadService.cfr.resolveComponentFactory(DealKeyContactsComponent);
      const contactsComponent = contactsFactory.create(this.container.parentInjector);
      let data = {
        ...this.data,
        relatedComponent: 'company',
        id: entity.id,
        entity,
        hasUpdateAccess: this.data.hasUpdateAccess,
      };
      this.setComponenentReadOnly(data, 'COMPANY_PROFILE');
      contactsComponent.instance.data = data;
      this.container.insert(contactsComponent.hostView);
    });
  }

  createDocumentsComponent() {
    this.moduleLoadService.loadModule(DocumentsListComponent).then(() => {
      this.container.clear();
      const documentsFactory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentsListComponent);
      const documentsComponent = documentsFactory.create(this.container.parentInjector);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'COMPANY.DOCUMENTS');
      let data = { documentSource, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, 'COMPANY_PROFILE');
      documentsComponent.instance.data = data;
      documentsComponent.instance.africinvestEntity = this.data;
      documentsComponent.instance.documentLinkedToEnums = [DocumentLinkedToEnum.DEAL];
      documentsComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      documentsComponent.instance.readOnly = this.data.readOnly;
      documentsComponent.instance.revisionId = this.data.revisionId;

      this.container.insert(documentsComponent.hostView);
    });
  }

  createShareholdingComponent() {
    console.log('shareholders');
    this.moduleLoadService.loadModule(ShareholdingGovernanceOverviewComponent).then(() => {
      this.container.clear();
      const shareholdersFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        ShareholdingGovernanceOverviewComponent,
      );
      const shareholdersComponent = shareholdersFactory.create(this.container.parentInjector);
      shareholdersComponent.instance.company = this.data;
      let data = { ...this.data };
      this.setComponenentReadOnly(data, 'COMPANY_PROFILE');
      shareholdersComponent.instance.data = data;
      shareholdersComponent.instance.disabledHeldHistorySection = true;
      this.container.insert(shareholdersComponent.hostView);
    });
  }

  createCoInvestorComponent() {
    this.moduleLoadService.loadModule(CoInvestorsComponent).then(() => {
      this.container.clear();

      const coInvestorsFactory = this.moduleLoadService.cfr.resolveComponentFactory(CoInvestorsComponent);
      const coInvestorsComponent = coInvestorsFactory.create(this.container.parentInjector);
      let data = { ...this.data, company: this.data, hasUpdateAccess: this.data.hasUpdateAccess };
      this.setComponenentReadOnly(data, 'COMPANY_PROFILE');
      coInvestorsComponent.instance.data = data;
      coInvestorsComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      this.container.insert(coInvestorsComponent.hostView);
    });
  }
  /*********** ESG methodes  *********/

  createFicheESGComponent() {
    this.moduleLoadService.loadModule(EsgWindowComponent).then(() => {
      this.container.clear();
      const ficheESGFactory = this.componentFactoryResolver.resolveComponentFactory(EsgWindowComponent);
      const ficheESGComponent = ficheESGFactory.create(this.container.parentInjector);
      let data: any = { ...this.data };
      data.operationOrigin = 'company';
      data.companyRelated = true;
      data.companyId = this.data.id;
      data.company = this.data;
      this.setComponenentReadOnly(data, 'ESG');
      ficheESGComponent.instance.data = { ...data };
      ficheESGComponent.instance.dealId = this.data.dealId;
      ficheESGComponent.instance.companyId = this.data.companyId;
      ficheESGComponent.instance.revisionId = isNil(this.data.readOnly) ? 0 : this.data.revisionId;
      ficheESGComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      this.container.insert(ficheESGComponent.hostView);
    });
  }
  createEsgActionPlanComponent() {
    this.moduleLoadService.loadModule(ActionPlanComponent).then(() => {
      this.container.clear();
      const actionPlanFactory = this.componentFactoryResolver.resolveComponentFactory(ActionPlanComponent);
      const actionPlanComponent = actionPlanFactory.create(this.container.parentInjector);
      let data: any = { ...this.data };
      this.setComponenentReadOnly(data, 'ESG');
      data.operationOrigin = 'company';
      data.companyRelated = true;
      data.companyId = this.data.id;
      data.company = this.data;
      data.isEsgActionPlan = true;
      actionPlanComponent.instance.data = { ...data, company: this.data };
      actionPlanComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      this.container.insert(actionPlanComponent.hostView);
    });
  }

  createImpactDataComponent() {
    if (this.featureToggleService.isApplicable('ESG_IMPACT_DATA.COMPANY_METRICS')) {
      this.moduleLoadService.loadModule(CompanyMetricsComponent).then(() => {
        this.container.clear();
        const metricListFactory = this.moduleLoadService.cfr.resolveComponentFactory(CompanyMetricsComponent);
        const metricListComponent = metricListFactory.create(this.container.parentInjector);
        let info: any = { ...this.data };
        info.operationOrigin = 'company';
        info.companyRelated = true;
        info.companyId = this.data.id;
        info.company = this.data;
        let data = { ...info, company: this.data.company, isGlobal: true, relatedTo: 'Impact Data' };
        this.setComponenentReadOnly(data, 'ESG');
        metricListComponent.instance.data = data;
        metricListComponent.instance.selectedCategory = 'Impact Data';
        metricListComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
        metricListComponent.instance.viewInitialized.subscribe(() => {
          metricListComponent.instance.showExcelAndTableMode('excel');
        });
        this.container.insert(metricListComponent.hostView);
      });
    } else if (this.featureToggleService.isApplicable('ESG_IMPACT_DATA.IMPACT_DATA')) {
      this.moduleLoadService.loadModule(ImpactDataComponent).then(() => {
        this.container.clear();
        const impactDataFactory = this.componentFactoryResolver.resolveComponentFactory(ImpactDataComponent);
        const impactDataComponent = impactDataFactory.create(this.container.parentInjector);
        let data: any = { ...this.data };
        data.operationOrigin = 'company';
        data.companyRelated = true;
        data.companyId = this.data.id;
        data.company = this.data;
        data.operationOrigin = this.data.operationOrigin;
        this.setComponenentReadOnly(data, 'ESG');
        impactDataComponent.instance.data = data;
        impactDataComponent.instance.dealId = this.data.dealId;
        impactDataComponent.instance.company = this.data;
        impactDataComponent.instance.companyId = this.data.id;
        impactDataComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
        this.container.insert(impactDataComponent.hostView);
      });
    }
  }

  /************** Alerts and receivable methods*******************/
  createAlertComponent = () => {
    this.moduleLoadService.loadModule(AlertsComponent).then(() => {
      this.container.clear();
      const alertFactory = this.moduleLoadService.cfr.resolveComponentFactory(AlertsComponent);
      const alertComponent = alertFactory.create(this.container.parentInjector);
      let data: any = { ...this.data, company: this.data, hasUpdateAccess: this.data.hasUpdateAccess };
      this.setComponenentReadOnly(data, 'COMPANY_ALERTS');
      alertComponent.instance.data = { ...data, relatedTo: this.convertDataToAE(), isGlobal: false };
      alertComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      this.container.insert(alertComponent.hostView);
    });
  };

  createReceivableComponent = () => {
    this.moduleLoadService.loadModule(ReceivablesComponent).then(() => {
      this.container.clear();
      const receivableFactory = this.moduleLoadService.cfr.resolveComponentFactory(ReceivablesComponent);
      const receivableComponent = receivableFactory.create(this.container.parentInjector);
      let data: any = { ...this.data, company: this.data, hasUpdateAccess: this.data.hasUpdateAccess };
      this.setComponenentReadOnly(data, 'COMPANY_ALERTS');
      receivableComponent.instance.data = {
        ...data,
        deal: this.data.deal,
        company: this.data.company,
        isGlobal: false,
      };
      receivableComponent.instance.hasUpdateAccess = this.data.hasUpdateAccess;
      this.container.insert(receivableComponent.hostView);
    });
  };
  createFollowUpComponent = () => {
    this.moduleLoadService.loadModule(ActivityFollowUpListComponent).then(() => {
      this.container.clear();
      let documentSource = this.documentService.findBySectionName(
        this.documentSources,
        'COMPANY.COMPANY_ITEMS.FOLLOW_UP',
      );
      let data = { documentSource, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, 'COMPANY_FOLLOW_UP');
      const followUpFactory = this.moduleLoadService.cfr.resolveComponentFactory(ActivityFollowUpListComponent);
      const followUpComponentRef = this.container.createComponent(followUpFactory);
      followUpComponentRef.instance.relatedTo = this.convertDataToAE();
      followUpComponentRef.instance.data = data;
      followUpComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };

  createNewsComponent = () => {
    this.moduleLoadService.loadModule(CompanyNewsComponent).then(() => {
      this.container.clear();
      const newsFactory = this.moduleLoadService.cfr.resolveComponentFactory(CompanyNewsComponent);
      const newsComponentRef = this.container.createComponent(newsFactory);
      newsComponentRef.instance.companyName = this.data?.name ?? '';
    });
  };

  ngOnDestroy(): void {
    this.closeEvent.emit();
  }
  executeCommand(item: MenuItem) {
    !item.disabled && item.command !== undefined ? item.command(null) : null;
  }
  convertDataToAE(): AfricinvestEntity {
    console.log(this.data);
    let ae = new AfricinvestEntity();
    ae.id = this.data.id;
    ae.name = this.data.name;
    ae.subType = 'Company';
    ae.type = 'COMPANY';
    ae.category = this.data.category;

    return ae;
  }

  isComponentVisible(componentName: any): boolean {
    return this.data?.id != null || this.data?.company?.id != null
      ? this.accessRightsViewSet.includes(componentName)
      : true;
  }

  isComponentReadOnly(componentName: any): boolean {
    return this.data?.id != null || this.data?.company?.id != null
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

  getPrivilegeSets(): Observable<any> {
    let id = this.data.id ?? this.data.company.id;
    return this.accessRightService.getPrivilegeSetByModuleNameAndId('company', id);
  }
}
