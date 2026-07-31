import { Component, ComponentFactoryResolver, ElementRef, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { Window } from 'window-lib';
import { MenuItem } from 'primeng/api';
import { handleSidebarItemsFocus } from 'utils-lib';
import { EntityAuditEnum } from 'models-lib';
import { CrmDeletedEntitiesComponent } from '../crm-deleted-entities/crm-deleted-entities.component';
import { DeletedCompaniesComponent } from '../deleted-companies/deleted-companies.component';
import { DeletedFundRaisingComponent } from '../deleted-fund-raising/deleted-fund-raising.component';
import { DeletedInvestorsComponent } from '../deleted-investors/deleted-investors.component';
import { DeletedDocumentsComponent } from '../deleted-documents/deleted-documents.component';
import { DeletedUserManagementComponent } from '../deleted-user-management/deleted-user-management.component';
import { MenuItemConfig } from '../../models/menu-item-config';
import { DeletedMenuItemsTabs, DeletedSharingRuleTabs } from '../../../investors/models/DeletedEntitiesEnum';
import { RevisionsListComponent } from '../revisions-list/revisions-list.component';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../../services/feature-toggle.service';
import { DeletedCommitteesComponent } from '../deleted-committees/deleted-committees/deleted-committees.component';
@Component({
  selector: 'app-deleted-entity',
  templateUrl: './deleted-entity.component.html',
  styleUrls: ['./deleted-entity.component.css'],
})
export class DeletedEntityComponent extends Window implements OnInit {
  @ViewChild('Container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  LoadViewByIndexMap: Map<string, MenuItemConfig> = new Map<string, MenuItemConfig>();
  translationData: any;
  itemsVisibility: any;

  items: MenuItem[] = [];
  @ViewChild('menu', { read: ElementRef }) menu: ElementRef;

  constructor(
    private translate: TranslateService,
    public featureToggleService: FeatureToggleService,
    private componentFactoryResolver?: ComponentFactoryResolver,
  ) {
    super();
    this.translationData = this.translate.instant('AUDIT');
    this.itemsVisibility = this.featureToggleService;

    let deletedDealItems: MenuItemConfig[] = [
      new MenuItemConfig(
        'dealTab',
        this.translationData.DELETED_DEAL.DEALS,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_DEAL.DEALS'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.DEAL),
      ),
      new MenuItemConfig(
        'spvTab',
        this.translationData.DELETED_DEAL.SPV,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_DEAL.SPV'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.SPV),
      ),
      new MenuItemConfig(
        'feesTab',
        this.translationData.DELETED_DEAL.FEES,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_DEAL.FEES'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.FEES),
      ),
      new MenuItemConfig(
        'actionPlanTab',
        this.translationData.DELETED_DEAL.ACTION_PLAN,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_DEAL.ACTION_PLAN'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.ESG_ACTION),
      ),
      new MenuItemConfig(
        'alertsTab',
        this.translationData.DELETED_DEAL.ALERT,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_DEAL.ALERT'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.ALERT),
      ),
      new MenuItemConfig(
        'dealValuationTab',
        this.translationData.DELETED_DEAL.DEAL_VALUATION,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_DEAL.DEAL_VALUATION'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.Deal_Valuation),
      ),
      new MenuItemConfig(
        'instrumentTab',
        this.translationData.DELETED_DEAL.DEAL_INSTRUMENT,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_DEAL.DEAL_INSTRUMENT'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.Instrument),
      ),
    ];

    let deletedFundsItems: MenuItemConfig[] = [
      new MenuItemConfig(
        'fundsTab',
        this.translationData.DELETED_FUND.FUNDS,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_FUND.FUNDS'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.FUND),
      ),
      new MenuItemConfig(
        'loansTab',
        this.translationData.DELETED_FUND.LOAN,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_FUND.LOAN'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.LOAN),
      ),
      new MenuItemConfig(
        'cashFlowsTab',
        this.translationData.DELETED_FUND.CASHFLOW,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_FUND.CASHFLOW'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.CASHFLOW),
      ),
      new MenuItemConfig(
        'capitalCallsTab',
        this.translationData.DELETED_FUND.CAPITAL_CALLS_AND_DISTRIBUTIONS,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_FUND.CAPITAL_CALLS_AND_DISTRIBUTIONS'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.CAPITALCALLANDDIST),
      ),
      new MenuItemConfig(
        'fundValuationsTab',
        this.translationData.DELETED_FUND.VALUATION,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_FUND.VALUATION'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.valuation),
      ),
      new MenuItemConfig(
        'bankAccountsTab',
        this.translationData.DELETED_FUND.BANK_ACCOUNT,
        false,
        this.featureToggleService.isVisible('AUDIT.DELETED_FUND.BANK_ACCOUNT'),
        false,
        '',
        () => this.createComponent(DeletedMenuItemsTabs.BankAccount),
      ),
    ];

    const DELETED_ENTITIES_SIDEBAR_SECTIONS = {
      CRM: new MenuItemConfig(
        'crmTab',
        this.translationData.CRM,
        true,
        this.featureToggleService.isVisible('AUDIT.CRM'),
        false,
        'fa fa-address-card',
        this.deletedCRMEntities,
        [],
        'selectedMenu',
      ),
      DEAL: new MenuItemConfig(
        'dealsList',
        this.translationData.DEAL,
        true,
        this.featureToggleService.isVisible('AUDIT.DEAL'),
        false,
        'fa fa-handshake-o',
        () => handleSidebarItemsFocus(),
        deletedDealItems,
        'selectedMenu',
      ),
      COMMITTEE: new MenuItemConfig(
        'committeeList',
        this.translationData.COMMITTEE,
        true,
        this.featureToggleService.isVisible('AUDIT.COMMITTEE'),
        false,
        'fa fa-users',
        this.deletedCommittee,
        [],
        'selectedMenu',
      ),
      COMPANY: new MenuItemConfig(
        'companiesList',
        this.translationData.COMPANIES,
        true,
        this.featureToggleService.isVisible('AUDIT.COMPANIES'),
        false,
        'fa fa-building',
        this.deletedCompanies,
        [],
        'selectedMenu',
      ),
      FUND: new MenuItemConfig(
        'fundsList',
        this.translationData.FUND,
        true,
        this.featureToggleService.isVisible('AUDIT.FUND'),
        false,
        'pi pi-dollar',
        () => handleSidebarItemsFocus(),
        deletedFundsItems,
        'selectedMenu',
      ),
      FUNDRAISING: new MenuItemConfig(
        'fundRaisingList',
        this.translationData.FUNDRAISING,
        true,
        this.featureToggleService.isVisible('AUDIT.FUNDRAISING'),
        false,
        'fa fa-line-chart',
        this.deletedFundRaising,
        [],
        'selectedMenu',
      ),
      INVESTOR: new MenuItemConfig(
        'investorsList',
        this.translationData.INVESTORS,
        true,
        this.featureToggleService.isVisible('AUDIT.INVESTORS'),
        false,
        'fa fa-money',
        this.deletedInvestors,
        [],
        'selectedMenu',
      ),
      DOCUMENT: new MenuItemConfig(
        'documentsList',
        this.translationData.DOCUMENTS,
        true,
        this.featureToggleService.isVisible('AUDIT.DOCUMENTS'),
        false,
        'fa fa-folder',
        this.deletedDocuments,
        [],
        'selectedMenu',
      ),
      USER_MANAGMENT: new MenuItemConfig(
        'userManagmentList',
        this.translationData.USER_MANAGEMENT,
        true,
        this.featureToggleService.isVisible('AUDIT.USER_MANAGEMENT'),
        false,
        'pi pi-users',
        this.deletedUserMngment,
        [],
        'selectedMenu',
      ),
    };

    Object.keys(DELETED_ENTITIES_SIDEBAR_SECTIONS).forEach((key) => {
      this.LoadViewByIndexMap.set(key, DELETED_ENTITIES_SIDEBAR_SECTIONS[key]);
    });
    this.items = [...this.LoadViewByIndexMap.values()];
  }

  ngOnInit(): void {
    this.deletedCRMEntities();
    this.items[0].styleClass = 'selectedMenu';
    handleSidebarItemsFocus();
    if (this.menu != null) {
      MenuItemConfig.openMenu(this.menu);
    }
  }

  executeCommand(item: MenuItem) {
    !item.disabled && item.command !== undefined ? item.command(null) : null;
  }

  private deletedCRMEntities = () => {
    this.container.clear();
    const crmFactory = this.componentFactoryResolver.resolveComponentFactory(CrmDeletedEntitiesComponent);
    const crmComponentRef = this.container.createComponent(crmFactory);
    this.container.insert(crmComponentRef.hostView);
  };

  private deletedCommittee = () => {
    this.container.clear();
    const committeeFactory = this.componentFactoryResolver.resolveComponentFactory(DeletedCommitteesComponent);
    const dealsComponentRef = this.container.createComponent(committeeFactory);
    this.container.insert(dealsComponentRef.hostView);
  };

  private deletedCompanies = () => {
    this.container.clear();
    const companiesFactory = this.componentFactoryResolver.resolveComponentFactory(DeletedCompaniesComponent);
    const companiesComponent = this.container.createComponent(companiesFactory);
    this.container.insert(companiesComponent.hostView);
  };

  deletedFundRaising = () => {
    this.container.clear();
    const fundRaisingFactory = this.componentFactoryResolver.resolveComponentFactory(DeletedFundRaisingComponent);
    const fundRaisingComponent = this.container.createComponent(fundRaisingFactory);
    this.container.insert(fundRaisingComponent.hostView);
  };

  deletedInvestors = () => {
    this.container.clear();
    const investorFactory = this.componentFactoryResolver.resolveComponentFactory(DeletedInvestorsComponent);
    const investorsComponent = this.container.createComponent(investorFactory);
    this.container.insert(investorsComponent.hostView);
  };

  deletedDocuments = () => {
    this.container.clear();
    const documentFactory = this.componentFactoryResolver.resolveComponentFactory(DeletedDocumentsComponent);
    const documentsComponent = this.container.createComponent(documentFactory);
    this.container.insert(documentsComponent.hostView);
  };

  deletedUserMngment = () => {
    this.container.clear();
    const usersFactory = this.componentFactoryResolver.resolveComponentFactory(DeletedUserManagementComponent);
    const userssComponent = this.container.createComponent(usersFactory);
    this.container.insert(userssComponent.hostView);
  };

  createComponent(tab: any) {
    this.container.clear();
    const componentRef = this.container.createComponent(
      this.componentFactoryResolver.resolveComponentFactory(RevisionsListComponent),
    );
    let data: any;
    switch (tab) {
      case DeletedMenuItemsTabs.DEAL:
        {
          data = { entityName: EntityAuditEnum.DEAL };
        }
        break;
      case DeletedMenuItemsTabs.SPV:
        {
          data = { entityName: EntityAuditEnum.SPV };
        }
        break;
      case DeletedMenuItemsTabs.FEES:
        {
          data = { entityName: EntityAuditEnum.FEES };
        }
        break;
      case DeletedMenuItemsTabs.ESG_ACTION:
        {
          data = { entityName: EntityAuditEnum.ACTIONPLAN };
        }
        break;
      case DeletedMenuItemsTabs.ALERT:
        {
          data = { entityName: EntityAuditEnum.ALERT };
        }
        break;
      case DeletedMenuItemsTabs.Receivable:
        {
          data = { entityName: EntityAuditEnum.RECEIVABLE };
        }
        break;
      case DeletedMenuItemsTabs.Deal_Valuation: {
        data = { entityName: EntityAuditEnum.DEALVALUATION };
      }
      case DeletedMenuItemsTabs.Instrument:
        {
          data = { entityName: EntityAuditEnum.INSTRUMENT };
        }
        break;
      case DeletedMenuItemsTabs.FUND:
        {
          data = { entityName: EntityAuditEnum.FUND };
        }
        break;
      case DeletedMenuItemsTabs.LOAN:
        {
          data = { entityName: EntityAuditEnum.LOAN };
        }
        break;
      case DeletedMenuItemsTabs.CASHFLOW:
        {
          data = { entityName: EntityAuditEnum.CASHFLOW };
        }
        break;
      case DeletedMenuItemsTabs.CAPITALCALLANDDIST:
        {
          data = { entityName: EntityAuditEnum.CAPITALCALLANDDIST };
        }
        break;
      case DeletedMenuItemsTabs.valuation:
        {
          data = { entityName: EntityAuditEnum.FUNDVALUATION };
        }
        break;
      case DeletedMenuItemsTabs.BankAccount:
        {
          data = { entityName: EntityAuditEnum.BANKACCOUNT };
        }
        break;
      default:
        {
        }
        break;
    }
    componentRef.instance.data = data;
  }
}
