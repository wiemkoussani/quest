import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { InvestorsService } from '../../services/investors.service';
import { AfricinvestEntity, CustomModuleFormDetails, Investor } from 'models-lib';
import { InvestorFundsComponent } from './funds/investor-funds.component';
import { DynamicWindowComponent, WindowService } from 'window-lib';
import { MenuItem } from 'primeng/api';
import { FundRaisingListComponent } from '../../../fund-raising-opportunity/components/fund-raising-list/fund-raising-list.component';
import { InvestorActivitiesComponent } from 'src/app/crm-activity/components/investor-activities/investor-activities.component';
import { InvestorContactsComponent } from './contacts/investor-contacts.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { OperationByRoleComponent } from 'src/app/role-access-management/components/operation-by-role/operation-by-role.component';
import { AuditComponent, handleSidebarItemsFocus } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AlertsComponent } from 'src/app/alerts/components/alerts/alerts.component';
import { isNil } from 'lodash';
import { FundsVehiclesComponent } from './funds/vehicules/funds-vehicles.component';
import { InvestorVehicle } from '../../models/investor-vehicle';
import { BidirectionalRelationsListComponent } from '../../../bidirectional-relations/components/bidirectional-relations-list/bidirectional-relations-list.component';
import { MenuItemConfig } from '../../../utils/models/menu-item-config';
import { TranslateService } from '@ngx-translate/core';
import { ProfileMainComponent } from './profile/main/main.component';
import { ProfileKycComponent } from './profile/kyc/kyc.component';
import { KycDocumentsComponent } from './profile/kyc-documents/kyc-documents.component';
import { AddVehicleComponent } from './funds/add-vehicule/add-vehicle.component';
import { FundsSummaryComponent } from './funds/summary/funds-summary.component';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { BankAccountsComponent } from './funds/bank-accounts/bank-accounts.component';
import { Observable } from 'rxjs';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { MessagesComponent } from 'chat-lib';
import { ConversationService } from 'src/app/real-time-chat/services/conversation.service';
import { DashboardWindowComponent } from 'reporting-lib';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { ActivityFollowUpListComponent } from 'src/app/follow-up/components/follow-up-list/follow-up-list.component';
import { DocumentSourceDto } from 'src/app/documents/models/documentSourceDto';
import { DocumentsService } from 'src/app/documents/services/documents.service';
import { SearchService } from 'src/app/utils/services/search.service';

@Component({
  selector: 'investor-details',
  templateUrl: './investor-details.component.html',
  styleUrls: ['./investor-details.component.css'],
})
export class InvestorDetailsComponent extends AuditComponent implements OnInit {
  investor: Investor = new Investor();
  investorVehicle: InvestorVehicle = new InvestorVehicle();
  items: MenuItem[] = [];
  menuItemsMap: Map<string, MenuItemConfig> = new Map<string, MenuItemConfig>();

  @Input() reference: DynamicWindowComponent;
  @Output() close: EventEmitter<any> = new EventEmitter();

  @ViewChild('Container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  @ViewChild('menu', { read: ElementRef }) menu: ElementRef;
  tabConfigMap: Map<number, any> = new Map<number, any>();
  isOwner: boolean = true;
  investorId?: number;
  accessRightsViewSet: any[] = [];
  accessRightsEditSet: any[] = [];
  translateItems: any;
  investorsTranslateItems: any;
  INVESTOR_SIDEBAR_SECTIONS: any;
  customFormModuleDetails: CustomModuleFormDetails;
  investorDocumentSources: any[] = [];
  investorVehicleDocumentSources: any[] = [];
  relatedTo: any;
  constructor(
    public featureToggleService: FeatureToggleService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private formBuilderService: FormBuilderService,
    public documentService: DocumentsService,
    public searchService: SearchService,
    private investorsService?: InvestorsService,
    private componentFactoryResolver?: ComponentFactoryResolver,
    private windowService?: WindowService,
    private moduleLoadService?: ModuleLoadService,
    private translateService?: TranslateService,
    private conversationService?: ConversationService,
    sharedService?: SharedAuditService,
    private accessRightService?: AccessRightsService,
  ) {
    super(sharedService);

    this.translateService.get(['DEAL']).subscribe((res) => {
      this.translateItems = res;
    });
    this.translateService.get(['INVESTORS']).subscribe((res) => {
      this.investorsTranslateItems = res;
    });
  }

  async ngOnInit() {
    await this.getCustomModulesInfo();
    await this.loadAccessRightsConfig();
    await this.loadFirstView(this.data);

    this.data.isInvestorVehicle
      ? await this.getInvestorVehicleDocumentSources()
      : await this.getInvestorDocumentSources();
    await this.initRelatedTo();
    this.data.isInvestorVehicle ? this.getInvestorVehicleById() : this.getInvestorById();
    await this.investorsService
      .hasUpdateAccess(this.data.id)
      .toPromise()
      .then((res) => {
        this.data.hasUpdateAccess = res.hasUpdateOperationAccess;
      });
    this.items[0].styleClass = 'selectedMenu';
    handleSidebarItemsFocus();
    // MenuItemConfig.openMenu(this.menu);
  }

  initRelatedTo() {
    let ids = [];
    if (this.data) ids.push(this.data?.id);
    this.searchService.getEntitiesByIds(ids).subscribe((res) => {
      this.relatedTo = res;
    });
  }
  getInvestorDocumentSources() {
    let sourceRelated = new DocumentSourceDto('INVESTOR', null);
    this.documentService.getDocumentsSources(sourceRelated).subscribe((res) => {
      this.investorDocumentSources = res;
    });
  }
  getInvestorVehicleDocumentSources() {
    let sourceRelated = new DocumentSourceDto('VEHICLE', null);
    this.documentService.getDocumentsSources(sourceRelated).subscribe((res) => {
      this.investorVehicleDocumentSources = res;
    });
  }

  async populateSidebar() {
    let profileItems: MenuItemConfig[] = [
      new MenuItemConfig(
        'VehicleMainInformationTab',
        this.investorsTranslateItems.INVESTORS.PROFILE_ITEMS.MAIN,
        false,
        this.featureToggleService.isVisible('INVESTORS.PROFILE_ITEMS.MAIN'),
        false,
        '',
        () =>
          this.data.isInvestorVehicle ? this.createInvestorVehicleMainComponent() : this.createInvestorMainComponent(),
      ),
      new MenuItemConfig(
        'overviewTab',
        this.investorsTranslateItems.INVESTORS.PROFILE_ITEMS.OVERVIEW,
        false,
        this.featureToggleService.isVisible('INVESTORS.PROFILE_ITEMS.OVERVIEW'),
        false,
        '',
        () => this.createInvestorDashboardComponent(),
      ),
      new MenuItemConfig(
        'KYCTab',
        this.investorsTranslateItems.INVESTORS.PROFILE_ITEMS.KYC,
        false,
        this.featureToggleService.isVisible('INVESTORS.PROFILE_ITEMS.KYC'),
        false,
        '',
        () => this.createInvestorKYCComponent(),
      ),
      new MenuItemConfig(
        'KYCDocsTab',
        this.investorsTranslateItems.INVESTORS.PROFILE_ITEMS.KYC_DOCUMENTS,
        false,
        this.featureToggleService.isVisible('INVESTORS.PROFILE_ITEMS.KYC_DOCUMENTS'),
        false,
        '',
        () => this.createInvestorKYCDocumentsComponent(),
      ),
    ];

    this.INVESTOR_SIDEBAR_SECTIONS = {
      PROFILE: new MenuItemConfig(
        'profileMenuItem',
        this.investorsTranslateItems.INVESTORS.PROFILE,
        true,
        (this.data.isInvestorVehicle
          ? this.isComponentVisible('VEHICLE_PROFILE')
          : this.isComponentVisible('INVESTOR_PROFILE')) && this.featureToggleService.isVisible('INVESTORS.PROFILE'),
        false,
        'pi pi-user',
        () => handleSidebarItemsFocus(),
        profileItems,
        'selectedMenu',
        0,
        'INVESTORS.PROFILE',
      ),
      ALERTS: new MenuItemConfig(
        '',
        this.investorsTranslateItems.INVESTORS.ALERTS_AND_REMINDERS,
        true,
        (this.data.isInvestorVehicle
          ? this.isComponentVisible('VEHICLE_ALERTS')
          : this.isComponentVisible('INVESTOR_ALERTS')) &&
          this.featureToggleService.isVisible('INVESTORS.ALERTS_AND_REMINDERS'),
        false,
        'pi pi-flag',
        this.createAlertsComponent,
        [],
        null,
        1,
        'INVESTORS.ALERTS_AND_REMINDERS',
      ),
      FUNDS: new MenuItemConfig(
        '',
        this.investorsTranslateItems.INVESTORS.FUNDS,
        true,
        (this.data.isInvestorVehicle
          ? this.isComponentVisible('VEHICLE_FUNDS')
          : this.isComponentVisible('INVESTOR_FUNDS')) && this.featureToggleService.isVisible('INVESTORS.FUNDS'),
        false,
        'pi pi-dollar',
        this.createFundsSummaryComponent,
        [],
        null,
        2,
        'INVESTORS.FUNDS',
      ),
      BANK_ACCOUNT: new MenuItemConfig(
        '',
        this.investorsTranslateItems.INVESTORS.BANK_ACCOUNTS,
        true,
        (this.data.isInvestorVehicle
          ? this.isComponentVisible('VEHICLE_BANK_ACCOUNT')
          : this.isComponentVisible('INVESTOR_BANK_ACCOUNT')) &&
          this.featureToggleService.isVisible('INVESTORS.BANK_ACCOUNTS'),
        false,
        'fa fa-credit-card-alt',
        this.createBankAccountComponent,
        [],
        null,
        3,
        'INVESTORS.BANK_ACCOUNTS',
      ),
      VEHICLES: new MenuItemConfig(
        'vehicleinvestor',
        this.investorsTranslateItems.INVESTORS.VEHICLES,
        true,
        !this.data.isInvestorVehicle &&
          this.isComponentVisible('INVESTOR_VEHICLES') &&
          this.featureToggleService.isVisible('INVESTORS.VEHICLES'),
        false,
        'fa fa-cogs',
        this.createVehiclesComponent,
        [],
        null,
        4,
        'INVESTORS.VEHICLES',
      ),
      FUND_RAISINGS: new MenuItemConfig(
        'fundraisinginvestor',
        this.investorsTranslateItems.INVESTORS.FUND_RAISING,
        true,
        (this.data.isInvestorVehicle
          ? this.isComponentVisible('VEHICLE_FUND_RAISING')
          : this.isComponentVisible('INVESTOR_FUND_RAISING')) &&
          this.featureToggleService.isVisible('INVESTORS.FUND_RAISING'),
        false,
        'fa fa-line-chart',
        this.createFundRaisingComponent,
        [],
        null,
        5,
        'INVESTORS.FUND_RAISING',
      ),
      CONTACTS: new MenuItemConfig(
        'contactinvestor',
        this.translateItems.DEAL.DEAL_ITEMS.KEY_CONTACT,
        true,
        (this.data.isInvestorVehicle
          ? this.isComponentVisible('VEHICLE_CONTACTS')
          : this.isComponentVisible('INVESTOR_CONTACTS')) &&
          this.featureToggleService.isVisible('DEAL.DEAL_ITEMS.KEY_CONTACT'),
        false,
        'pi pi-users',
        this.createContactsComponent,
        [],
        'selectedMenu',
        6,
        'DEAL.DEAL_ITEMS.KEY_CONTACT',
      ),
      ACTIVITIES: new MenuItemConfig(
        'activitiesinvestor',
        this.investorsTranslateItems.INVESTORS.ACTIVITIES,
        true,
        (this.data.isInvestorVehicle
          ? this.isComponentVisible('VEHICLE_ACTIVITIES')
          : this.isComponentVisible('INVESTOR_ACTIVITIES')) &&
          this.featureToggleService.isVisible('INVESTORS.ACTIVITIES'),
        false,
        'fa fa-list',
        this.createActivitiesComponent,
        [],
        'selectedMenu',
        7,
        'INVESTORS.ACTIVITIES',
      ),
      FOLLOWUPS: new MenuItemConfig(
        '',
        this.investorsTranslateItems.INVESTORS.FOLLOW_UP,
        false,
        this.data.isInvestorVehicle
          ? this.isComponentVisible('VEHICLE_FOLLOW_UP')
          : this.isComponentVisible('INVESTOR_FOLLOW_UP') && this.featureToggleService.isVisible('INVESTORS.FOLLOW_UP'),
        this.data == null,
        'pi pi-check-circle',
        () => this.createFollowUpComponent(),
        [],
        null,
        8,
        'INVESTORS.FOLLOW_UP',
      ),
      RELATIONS: new MenuItemConfig(
        'investor-relation-page',
        this.investorsTranslateItems.INVESTORS.RELATIONS,
        true,
        (this.data.isInvestorVehicle
          ? this.isComponentVisible('VEHICLE_RELATIONS')
          : this.isComponentVisible('INVESTOR_RELATIONS')) &&
          this.featureToggleService.isVisible('INVESTORS.RELATIONS'),
        false,
        'fa fa-link',
        this.createRelationsComponent,
        [],
        'selectedMenu',
        9,
        'INVESTORS.RELATIONS',
      ),
      ACCESS_RIGHTS: new MenuItemConfig(
        'accessrightinvestor',
        this.investorsTranslateItems.INVESTORS.ACCESS_RIGHTS,
        false,
        !this.data.isInvestorVehicle &&
          this.isComponentVisible('INVESTOR_ROLE_ACCESS_MANAGEMENT') &&
          this.featureToggleService.isVisible('INVESTORS.ACCESS_RIGHTS'),
        false,
        'pi pi-lock-open',
        this.createRoleAccessMgmntComponent,
        [],
        null,
        10,
        'INVESTORS.ACCESS_RIGHTS',
      ),
      CHAT: new MenuItemConfig(
        '',
        this.investorsTranslateItems.INVESTORS.CHAT,
        false,
        this.data.isInvestorVehicle
          ? this.isComponentVisible('VEHICLE_CHAT')
          : this.isComponentVisible('INVESTOR_CHAT') && this.featureToggleService.isVisible('INVESTORS.CHAT'),
        false,
        'pi pi-comments',
        this.createMessageComponent,
        [],
        null,
        11,
        'INVESTORS.CHAT',
      ),
    };

    this.menuItemsMap = new Map<string, MenuItemConfig>();
    Object.keys(this.INVESTOR_SIDEBAR_SECTIONS).forEach((key) => {
      this.menuItemsMap.set(key, this.INVESTOR_SIDEBAR_SECTIONS[key]);
    });

    if (this.data.isInvestorVehicle) {
      this.INVESTOR_SIDEBAR_SECTIONS.RELATIONS.visible = false;
    }
    this.items = [...this.menuItemsMap.values()];
    this.updateSectionsOrder();
  }

  async loadAccessRightsConfig() {
    if (this.data?.id != null || this.data?.revisionId != null) {
      if (this.data.viewSet) {
        this.accessRightsViewSet = this.data.viewSet;
        this.accessRightsEditSet = this.data.editSet;
      } else {
        let res = await this.getPrivilegeSets().toPromise();
        this.accessRightsViewSet = res.viewSet;
        this.accessRightsEditSet = res.editSet;
      }

      await this.populateSidebar();
    }
  }

  getInvestorById() {
    if (isNil(this.data.revisionId)) {
      this.investorsService.getInvestorById(this.data.id).subscribe((investor) => {
        this.investor.convertToInvestor(investor);
        this.displayPrimaryComponent();
      });
    } else {
      this.investorsService
        .getInvestorByIdAtSpecificRevision(this.data.id, this.data.revisionId)
        .subscribe((investor) => {
          this.investor = new Investor();
          this.investor.convertToInvestor(investor);
          this.displayPrimaryComponent();
        });
    }
  }

  getInvestorVehicleById() {
    if (isNil(this.data.revisionId)) {
      this.investorsService.getVehicleById(this.data.id).subscribe((investorVehicle) => {
        this.investorVehicle.convertToInvestorVehicle(investorVehicle);
        this.displayPrimaryComponent();
      });
    } else {
      this.investorsService
        .getInvestorVehicleByIdAtSpecificRevision(this.data.id, this.data.revisionId)
        .subscribe((investorVehicle) => {
          this.investorVehicle.convertToInvestorVehicle(investorVehicle);
          this.displayPrimaryComponent();
        });
    }
  }

  closeWindow() {
    this.close.emit('close');
    this.reference.display = false;
    this.windowService.removeFromActiveWindow(this.reference);
  }

  createFundsComponent = () => {
    this.container.clear();
    const fundsFactory = this.componentFactoryResolver.resolveComponentFactory(InvestorFundsComponent);
    const fundsComponentRef = this.container.createComponent(fundsFactory);
    fundsComponentRef.instance.id = this.data.id;
    let data = { ...this.data };
    this.setComponenentReadOnly(data, this.data.isInvestorVehicle ? 'VEHICLE_FUNDS' : 'INVESTOR_FUNDS');
    fundsComponentRef.instance.data = data;
    fundsComponentRef.instance.hasUpdateAccess = this.data.hasUpdateAccess;
  };

  createVehiclesComponent = () => {
    this.container.clear();
    const vehiclesFactory = this.componentFactoryResolver.resolveComponentFactory(FundsVehiclesComponent);
    const vehiclesComponentRef = this.container.createComponent(vehiclesFactory);
    vehiclesComponentRef.instance.id = this.data.id;
    let data = { ...this.data };
    this.setComponenentReadOnly(data, 'INVESTOR_VEHICLES');
    vehiclesComponentRef.instance.data = data;
    vehiclesComponentRef.instance.hasUpdateAccess = this.data.hasUpdateAccess;
  };

  createAlertsComponent = () => {
    this.moduleLoadService.loadModule(AlertsComponent).then(() => {
      this.container.clear();
      const alertsFactory = this.componentFactoryResolver.resolveComponentFactory(AlertsComponent);
      const alertsComponentRef = this.container.createComponent(alertsFactory);
      let data = { ...this.data, relatedTo: this.convertDataToAE(), alertRelatedTo: this.convertDataToAlertAE() };
      this.setComponenentReadOnly(data, this.data.isInvestorVehicle ? 'VEHICLE_ALERTS' : 'INVESTOR_ALERTS');
      alertsComponentRef.instance.data = data;
      alertsComponentRef.instance.hasUpdateAccess = this.data.hasUpdateAccess;
    });
  };

  createFundRaisingComponent = () => {
    this.moduleLoadService.loadModule(FundRaisingListComponent).then(() => {
      this.container.clear();
      const fundRaisingFactory = this.moduleLoadService.cfr.resolveComponentFactory(FundRaisingListComponent);
      const fundRaisingComponentRef = this.container.createComponent(fundRaisingFactory);
      let documentSource = null;
      if (!this.data.isInvestorVehicle) {
        documentSource = this.documentService.findBySectionName(this.investorDocumentSources, 'INVESTORS.FUND_RAISING');
      } else {
        documentSource = this.documentService.findBySectionName(
          this.investorVehicleDocumentSources,
          'INVESTORS.FUND_RAISING',
        );
      }
      let data = {
        ...this.data,
        fundRaisingRelated: false,
        investorVehicleRelated: this.data.isInvestorVehicle,
        investorVehicle: this.data.investorVehicle,
        investorRelated: this.data.isInvestorVehicle == undefined,
        investor: this.investor,
        hasUpdateAccess: this.data.hasUpdateAccess,
        documentSource,
        relatedToEntity: this.relatedTo,
      };
      this.setComponenentReadOnly(data, this.data.isInvestorVehicle ? 'VEHICLE_FUND_RAISING' : 'INVESTOR_FUND_RAISING');
      fundRaisingComponentRef.instance.data = data;
      console.log('data', this.data);
    });
  };

  createContactsComponent = () => {
    this.container.clear();
    const contactsFactory = this.componentFactoryResolver.resolveComponentFactory(InvestorContactsComponent);
    const contactsComponentRef = this.container.createComponent(contactsFactory);
    contactsComponentRef.instance.investor = this.investor;
    let data = { ...this.data };
    this.setComponenentReadOnly(data, this.data.isInvestorVehicle ? 'VEHICLE_CONTACTS' : 'INVESTOR_CONTACTS');
    contactsComponentRef.instance.data = data;
    contactsComponentRef.instance.hasUpdateAccess = this.data.hasUpdateAccess;
  };

  createActivitiesComponent = () => {
    this.moduleLoadService.loadModule(InvestorActivitiesComponent).then(() => {
      this.container.clear();
      const activitiesFactory = this.moduleLoadService.cfr.resolveComponentFactory(InvestorActivitiesComponent);
      const activitiesComponentRef = this.container.createComponent(activitiesFactory);
      activitiesComponentRef.instance.id = this.data.id;
      activitiesComponentRef.instance.investor = this.investor;
      let documentSource = null;
      if (!this.data.isInvestorVehicle) {
        documentSource = this.documentService.findBySectionName(this.investorDocumentSources, 'INVESTORS.ACTIVITIES');
      } else {
        documentSource = this.documentService.findBySectionName(
          this.investorVehicleDocumentSources,
          'INVESTORS.ACTIVITIES',
        );
      }
      let data = { ...this.data, documentSource, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, this.data.isInvestorVehicle ? 'VEHICLE_ACTIVITIES' : 'INVESTOR_ACTIVITIES');
      activitiesComponentRef.instance.data = data;
      activitiesComponentRef.instance.hasUpdateAccess = this.data.hasUpdateAccess;
    });
  };

  createRoleAccessMgmntComponent = () => {
    this.moduleLoadService.loadModule(OperationByRoleComponent).then(() => {
      this.container.clear();
      const componentFactory = this.moduleLoadService.cfr.resolveComponentFactory(OperationByRoleComponent);
      const component = this.container.createComponent(componentFactory);

      let data = { ...this.data, investor: this.investor, hasUpdateAccess: this.data.hasUpdateAccess };
      this.setComponenentReadOnly(
        data,
        this.data.isInvestorVehicle ? 'VEHICLE_ROLE_ACCESS_MANAGEMENT' : 'INVESTOR_ROLE_ACCESS_MANAGEMENT',
      );

      component.instance.data = data;
    });
  };

  createFollowUpComponent = () => {
    this.moduleLoadService.loadModule(ActivityFollowUpListComponent).then(() => {
      this.container.clear();
      let documentSource = null;
      if (!this.data.isInvestorVehicle) {
        documentSource = this.documentService.findBySectionName(this.investorDocumentSources, 'INVESTORS.FOLLOW_UP');
      } else {
        documentSource = this.documentService.findBySectionName(
          this.investorVehicleDocumentSources,
          'INVESTORS.FOLLOW_UP',
        );
      }
      let data = { documentSource, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, this.data.isInvestorVehicle ? 'VEHICLE_FOLLOW_UP' : 'INVESTOR_FOLLOW_UP');
      const followUpFactory = this.moduleLoadService.cfr.resolveComponentFactory(ActivityFollowUpListComponent);
      const followUpComponentRef = this.container.createComponent(followUpFactory);
      followUpComponentRef.instance.relatedTo = this.convertDataToAE();
      followUpComponentRef.instance.data = data;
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
      let data = { ...this.data };
      this.setComponenentReadOnly(data, this.data.isInvestorVehicle ? 'VEHICLE_RELATIONS' : 'INVESTOR_RELATIONS');
      relationListComponentComponentRef.instance.data = data;
      relationListComponentComponentRef.instance.entityInvestorId = this.data.id;
      relationListComponentComponentRef.instance.entityId = this.investor.investorEntity.id;
      relationListComponentComponentRef.instance.loadLinksMethod = this.investorsService.getInvestorLinks(this.data.id);
      relationListComponentComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };

  createMessageComponent = () => {
    this.conversationService
      .getConversationByInvestorId(
        this.data.isInvestorVehicle ? this.investorVehicle.id : this.investor.id,
        this.data.isInvestorVehicle ? 'VEHICLE' : 'INVESTOR',
      )
      .subscribe((res) => {
        this.moduleLoadService.loadModule(MessagesComponent).then(() => {
          this.container.clear();
          const componentFactory = this.moduleLoadService.cfr.resolveComponentFactory(MessagesComponent);
          const component = this.container.createComponent(componentFactory);
          component.instance.conversation = res;
          component.instance.height = '400px';
          component.instance.isGroup = true;
          let data = { ...component.instance.data };
          this.setComponenentReadOnly(data, this.data.isInvestorVehicle ? 'VEHICLE_CHAT' : 'INVESTOR_CHAT');
          component.instance.data = data;
        });
      });
  };

  /*****************  main methods **************************/

  createInvestorMainComponent = () => {
    this.container.clear();
    const componentRef = this.container.createComponent(
      this.componentFactoryResolver.resolveComponentFactory(ProfileMainComponent),
    );
    let data = {
      ...this.data,
      investor: this.investor,
      investorVehicle: this.investorVehicle,
      relatedToEntity: this.relatedTo,
    };
    this.setComponenentReadOnly(data, 'INVESTOR_PROFILE');
    componentRef.instance.id = this.data.id;
    componentRef.instance.data = data;
    componentRef.instance.customSection = this.customFormModuleDetails.customSections.find(
      (section) => section.sectionName === 'INVESTORS.PROFILE_ITEMS.MAIN' && section.isDynamicSection == false,
    );
    componentRef.instance.revisionId = isNil(this.data.readOnly) ? 0 : this.data.revisionId;
    componentRef.instance.hasUpdateAccess = this.data.hasUpdateAccess;
    componentRef.instance.dataChangeEvent.subscribe((data) => this.dataChangeEvent.emit(data));
    componentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    componentRef.instance.isOwner = this.isOwner;
  };

  createInvestorVehicleMainComponent = () => {
    this.container.clear();
    const componentRef = this.container.createComponent(
      this.componentFactoryResolver.resolveComponentFactory(AddVehicleComponent),
    );
    let data = { ...this.data, investor: this.investor, investorVehicle: this.investorVehicle };
    this.setComponenentReadOnly(data, this.data.isInvestorVehicle ? 'VEHICLE_PROFILE' : 'INVESTOR_PROFILE');
    componentRef.instance.data = data;
    componentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    componentRef.instance.isOwner = this.isOwner;
  };

  createInvestorKYCComponent = () => {
    this.container.clear();
    const componentRef = this.container.createComponent(
      this.componentFactoryResolver.resolveComponentFactory(ProfileKycComponent),
    );
    let documentSource = null;
    if (!this.data.isInvestorVehicle) {
      documentSource = this.documentService.findBySectionName(
        this.investorDocumentSources,
        'INVESTORS.PROFILE_ITEMS.KYC',
      );
    }
    let data = {
      ...this.data,
      investor: this.investor,
      investorVehicle: this.investorVehicle,
      documentSource,
      relatedToEntity: this.relatedTo,
    };
    this.setComponenentReadOnly(data, this.data.isInvestorVehicle ? 'VEHICLE_PROFILE' : 'INVESTOR_PROFILE');
    componentRef.instance.id = this.data.id;
    componentRef.instance.data = data;
    componentRef.instance.customSection = this.customFormModuleDetails.customSections.find(
      (section) => section.sectionName === 'INVESTORS.PROFILE_ITEMS.KYC' && section.isDynamicSection == false,
    );
    componentRef.instance.hasUpdateAccess = this.data.hasUpdateAccess;
    componentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };

  createInvestorDashboardComponent = () => {
    this.container.clear();
    const componentRef = this.container.createComponent(
      this.componentFactoryResolver.resolveComponentFactory(DashboardWindowComponent),
    );
    componentRef.instance.data = { investorId: this.data.id };
  };

  createInvestorKYCDocumentsComponent = () => {
    this.container.clear();
    const componentRef = this.container.createComponent(
      this.componentFactoryResolver.resolveComponentFactory(KycDocumentsComponent),
    );
    let documentSource = null;
    if (!this.data.isInvestorVehicle) {
      documentSource = this.documentService.findBySectionName(
        this.investorDocumentSources,
        'INVESTORS.PROFILE_ITEMS.KYC_DOCUMENTS',
      );
    } else {
      documentSource = this.documentService.findBySectionName(
        this.investorVehicleDocumentSources,
        'INVESTORS.PROFILE_ITEMS.KYC_DOCUMENTS',
      );
    }

    let data = {
      ...this.data,
      investor: this.investor,
      investorVehicle: this.investorVehicle,
      documentSource,
      relatedToEntity: this.relatedTo,
    };
    this.setComponenentReadOnly(data, this.data.isInvestorVehicle ? 'VEHICLE_PROFILE' : 'INVESTOR_PROFILE');
    componentRef.instance.id = this.data.id;
    componentRef.instance.data = data;
    componentRef.instance.hasUpdateAccess = this.data.hasUpdateAccess;
    componentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };

  async loadFirstView(data: any) {
    await this.investorsService
      .checkInvestorOwner(this.data.id)
      .toPromise()
      .then((res) => {
        this.isOwner = res.isOwner;
        if (!res.isOwner) {
          this.menuItemsMap.get('ACCESS_RIGHTS').visible = false;
        } else {
          this.menuItemsMap.get('ACCESS_RIGHTS').visible =
            !data.isInvestorVehicle && this.menuItemsMap.get('ACCESS_RIGHTS').visible;
        }
      });
  }

  createFundsSummaryComponent = () => {
    this.container.clear();
    const componentRef = this.container.createComponent(
      this.componentFactoryResolver.resolveComponentFactory(FundsSummaryComponent),
    );
    componentRef.instance.id = this.data.id;
    componentRef.instance.data = { ...this.data };
    componentRef.instance.hasUpdateAccess = this.data.hasUpdateAccess;
  };

  createBankAccountComponent = () => {
    this.container.clear();
    const componentRef = this.container.createComponent(
      this.componentFactoryResolver.resolveComponentFactory(BankAccountsComponent),
    );
    let documentSource = null;
    if (!this.data.isInvestorVehicle) {
      documentSource = this.documentService.findBySectionName(this.investorDocumentSources, 'INVESTORS.BANK_ACCOUNTS');
    } else {
      documentSource = this.documentService.findBySectionName(
        this.investorVehicleDocumentSources,
        'INVESTORS.BANK_ACCOUNTS',
      );
    }
    let data = { ...this.data, documentSource, relatedToEntity: this.relatedTo };
    this.setComponenentReadOnly(data, this.data.isInvestorVehicle ? 'VEHICLE_BANK_ACCOUNT' : 'INVESTOR_BANK_ACCOUNT');
    componentRef.instance.id = this.data.id;
    componentRef.instance.data = data;
    componentRef.instance.hasUpdateAccess = this.data.hasUpdateAccess;
  };

  convertDataToAE(): AfricinvestEntity {
    let ae = new AfricinvestEntity();
    ae.id = this.data.id;
    if (this.data.isInvestorVehicle) {
      ae.name = this.data.name;
      ae.type = 'VEHICLE';
    } else {
      ae.name = this.data.investorEntity?.name ?? this.data.name;
      ae.subType = 'Investor';
      ae.type = 'INVESTOR';
    }

    return ae;
  }

  convertDataToAlertAE(): AfricinvestEntity {
    let ae = new AfricinvestEntity();
    ae.id = this.data.id;
    if (this.data.isInvestorVehicle) {
      ae.name = `${this.data.parentInvestor.name}-${this.data.name}`;
      ae.type = 'INVESTOR_VEHICLE';
    } else {
      ae.name = this.data.investorEntity?.name ?? this.data.name;
      ae.subType = 'Investor';
      ae.type = 'INVESTOR';
    }

    return ae;
  }

  executeCommand(item: MenuItem) {
    !item.disabled && item.command !== undefined ? item.command(null) : null;
  }

  isComponentVisible(componentName: any): boolean {
    return this.data?.id != null || this.data?.revisionId != null
      ? this.accessRightsViewSet.includes(componentName)
      : true;
  }

  isComponentReadOnly(componentName: any): boolean {
    return this.data?.id != null || this.data?.revisionId != null
      ? !this.accessRightsEditSet.includes(componentName)
      : false;
  }

  displayPrimaryComponent() {
    this.executeFirstVisibleCommand(this.items);
  }

  executeFirstVisibleCommand(items: MenuItem[]): void {
    for (const item of items) {
      if (item.visible !== false) {
        if (item.items?.length) {
          this.executeFirstVisibleCommand(item.items);
          return;
        }
        if (item.command) {
          item.command({ originalEvent: null, item });
          return;
        }
      }
    }
  }

  setComponenentReadOnly(data, componentName) {
    if (!this.data?.readOnly) {
      data.audit = false;
      data.isReadOnlyAccessRights = this.isComponentReadOnly(componentName);
      data.field = this.data.isInvestorVehicle ? 'vehicle' : 'investor';
    }
  }

  getPrivilegeSets(): Observable<any> {
    let id = this.data.id ?? this.data.investor.id;
    return this.accessRightService.getPrivilegeSetByModuleNameAndId(
      this.data.isInvestorVehicle ? 'vehicle' : 'investor',
      id,
    );
  }

  private async getCustomModulesInfo() {
    this.customFormModuleDetails = await this.formBuilderService
      .getCustomFormModuleDetailsByModuleName('INVESTOR')
      .toPromise();
  }

  private updateSectionsOrder() {
    this.items = this.items.filter((item: MenuItemConfig) => item.visible);
    const sectionMap = new Map(
      this.customFormModuleDetails.customSections.map((section) => [section.visibilityKey, section.sectionOrder]),
    );

    this.items.forEach((item: MenuItemConfig) => {
      if (sectionMap.has(item.visibilityKey)) {
        item.order = sectionMap.get(item.visibilityKey)!;
      }
    });
    this.items.sort((a: MenuItemConfig, b: MenuItemConfig) => (a.order ?? 0) - (b.order ?? 0));
  }
}
