import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  ElementRef,
  Input,
  OnInit,
  QueryList,
  Renderer2,
  Type,
  ViewChild,
  ViewChildren,
  ViewContainerRef,
  AfterViewInit,
} from '@angular/core';
import { isNil } from 'lodash';
import { Table } from 'primeng/table';
import { Affiliate } from 'src/app/shareholders-and-governance/models/affiliate';
import {
  ComponentIdentifierForVisibilityEnum,
  CustomSectionDetails,
  NotificationStatusEnum,
  STableConfig,
  TableColumn,
  EntityEnum,
  NotificationTypeEnum,
  DocumentLinkedToEnum,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_PIPELINE,
  Window,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { ShareholderService } from 'src/app/shareholders-and-governance/services/shareholder.service';
import { AuditComponent, FilterService } from 'utils-lib';
import { AFFILIATE_CONFIG } from 'src/app/shareholders-and-governance/shareholders-and-governance-config';
import { AddAffiliateComponent } from 'src/app/shareholders-and-governance/components/add-affiliate/add-affiliate.component';
import { GovernanceCommitteeComponent } from 'src/app/shareholders-and-governance/components/governance-committee/governance-committee.component';
import { DocumentHistoryComponent } from '../document-history/document-history.component';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { NewShareholdersComponent } from '../../../shareholding/components/new-shareholders/new-shareholders.component';
import { ShareholdersListComponent } from '../../../shareholding/components/shareholders-list/shareholders-list.component';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { DocumentsListComponent } from 'src/app/documents/components/documents-list/documents-list.component';
import { TranslateService } from '@ngx-translate/core';
import { noop, Observable } from 'rxjs';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { HeldHistoriesComponent } from '../held-histories/held-histories.component';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumnShareholdingService } from '../../services/table-column-shareholding.service';

@Component({
  selector: 'app-shareholding-governance-overview',
  templateUrl: './shareholding-governance-overview.component.html',
  styleUrls: ['./shareholding-governance-overview.component.css'],
})
export class ShareholdingGovernanceOverviewComponent extends Window implements OnInit, AfterViewInit {
  @ViewChild('affiliateTable', { static: true }) table: Table;
  @ViewChildren('tabHost', { read: ViewContainerRef })
  tabHosts!: QueryList<ViewContainerRef>;

  private currentRef: ComponentRef<any> | null = null;
  activeIndex = 0;

  @Input() deal: any;
  @Input() company: any;
  hasUpdateAccess: boolean = true;
  committeeMembers: {
    boardOfDirectors: any[];
    remunerationCommitteeMembers: any[];
    auditCommitteeMembers: any[];
    strategicCommitteeMembers: any[];
  };
  affiliates: Affiliate[];

  private shareholdersCreated = false;
  private committeeCreated = false;
  private historyCreated = false;
  private documentsCreated = false;
  private heldHistoryCreated = false;
  governanceColumns: any[];
  affiliatesColumns: any[];

  shareholdersList: any;
  filterWord: string;
  filterFields: any[] = ['name.name', 'hold', 'activity', 'convertedBoardRepresentatives'];

  isAffiliateMode: boolean;
  documentHistoryComponent: DocumentHistoryComponent;
  componentName: any;
  translateData: any;
  revisionId: number;

  disabledHeldHistorySection: boolean;

  holdingCompanyDetails: any = {
    holdingCompany: null,
    subsidiaryOfHoldingCompany: null,
    holdingCompanyLicenceType: '',
  };
  tableColumns = TableColumnShareholdingService.getAffiliateTableColumns();
  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: true,
    includeSort: true,
    rowNumberPerPage: 5,
    isNoRecordsVisible: false,
    isSearchEnabled: true,
  };
  customShareholderSection: CustomSectionDetails;
  customCommitteeMemberSection: CustomSectionDetails;

  constructor(
    private translateService: TranslateService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private shareholderService: ShareholderService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private moduleLoadService: ModuleLoadService,
    private globalMessageService: GlobalMessageService,
    private filterService: FilterService,
    public featureToggleService: FeatureToggleService,
  ) {
    super();
    // this.committeeMembers = [];
    // this.committeeMembers.boardOfDirectors = [];
    this.affiliates = [];
    this.isAffiliateMode = true;
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateData = res;
    });
  }

  ngOnInit() {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.AFFILIATE_STABLE,
      this.tableColumns,
    );
    // this.getGovernanceCommittees();
    this.getAffiliates();
    this.getHoldingDetails();

    this.setGovernanceColumns();
    this.setAffiliatesColumns();
    // this.insertRevisionModule();
  }
  ngAfterViewInit(): void {
    setTimeout(() => this.renderActiveTab(), 0);
  }
  onTabChange(event: any): void {
    this.activeIndex = event.index;
    setTimeout(() => this.renderActiveTab(), 0);
  }
  private async renderActiveTab(): Promise<void> {
    const hosts = this.tabHosts?.toArray() || [];
    if (!hosts.length) return;

    const host = hosts[this.activeIndex];
    if (!host) return;

    if (this.currentRef) {
      this.currentRef.destroy();
      this.currentRef = null;
    }

    host.clear();

    switch (this.activeIndex) {
      case 0:
        this.createShareholdersListComponent(host);
        break;

      case 1:
        this.createDocumentHistoryComponent(host);
        break;

      case 2:
        this.createGovernanceCommitteeComponent(host);
        break;

      case 3:
        this.createDocumentListComponent(host);
        break;

      case 4:
        if (!this.disabledHeldHistorySection) {
          this.createHeldHistoryComponent(host);
        }
        break;
    }
  }
  getHoldingDetails() {
    if (this.deal)
      this.getHoldingDeatilsFromSource(this.deal.company.id, this.data.revisionId).subscribe(
        (res) => (this.holdingCompanyDetails = res),
      );
  }
  getHoldingDeatilsFromSource(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.shareholderService.getHoldingDeatils(id);
    }
    return this.shareholderService.getHoldingDeatilsAtSpecificRevision(id, revisionId);
  }
  saveHoldingDetails() {
    this.shareholderService
      .saveHoldingDeatils(this.deal.company.id, this.holdingCompanyDetails)
      .subscribe(() =>
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.HOLDING,
        ),
      );
  }

  getAffiliates() {
    this.affiliates = [];
    if (!isNil(this.deal)) {
      this.getCompanyAffiliates(this.deal.id, this.data.revisionId).subscribe((res) => {
        res.map((affiliate) => {
          affiliate.convertedBoardRepresentatives = '';
          affiliate.boardRepresentatives.map((rep) => {
            affiliate.convertedBoardRepresentatives += `${rep.name},`;
          });
          this.affiliates.push(affiliate);
        });
      });
    } else {
      this.shareholderService.getAffiliates(this.company.id).subscribe((res) => {
        res.map((affiliate) => {
          affiliate.convertedBoardRepresentatives = '';
          affiliate.boardRepresentatives.map((rep) => {
            affiliate.convertedBoardRepresentatives += `${rep.name},`;
          });
          this.affiliates.push(affiliate);
        });
      });
    }
  }
  getCompanyAffiliates(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.shareholderService.getCompanyAffiliates(id);
    }
    return this.shareholderService.getCompanyAffiliatesAtSpecificRevision(id, revisionId);
  }
  private async createDocumentHistoryComponent(host: ViewContainerRef) {
    await this.moduleLoadService.loadModule(DocumentHistoryComponent);
    const factory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentHistoryComponent);

    this.currentRef = host.createComponent(factory);

    this.documentHistoryComponent = this.currentRef.instance;

    this.documentHistoryComponent.data = {
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
      relatedToEntity: this.data?.relatedToEntity,
      documentSource: this.data?.documentSource,
    };

    this.documentHistoryComponent.company = !isNil(this.deal) ? this.deal.company : this.company;
    this.documentHistoryComponent.isShareholderDocument = false;
    this.documentHistoryComponent.isAffiliateMode = true;
    this.documentHistoryComponent.isAffiliate = true;
  }
  setGovernanceColumns() {
    this.governanceColumns = [
      { field: 'Name', header: 'Name' },
      { field: 'Representing', header: 'Representing' },
      { field: 'From', header: 'From' },
      { field: 'To', header: 'To' },
    ];
  }
  setAffiliatesColumns() {
    this.affiliatesColumns = [
      { field: 'Name', header: 'Name' },
      { field: 'Hold', header: 'Hold' },
      { field: 'Activity', header: 'Activity' },
      { field: 'BoardRepresentatives', header: 'Board Representatives' },
    ];
  }

  /*   addGovernance(type: string, entity: any) {
        let data:any;
        data={'deal':this.deal,'company':this.company,'governance':entity,'type':type.toUpperCase()};
        this.windowService.openWindow(AddGovernanceComponent,data
          ,this.windowConfigService.extendWithDynamicTitle(AFFILIATE_CONFIG,"Add "+type.toLowerCase())).then((governanceWindow)=>{
            governanceWindow.onDataChange.subscribe(res => {
              this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Success, 'type+' had been saved successfully', 'Success');
              this.getGovernanceCommittees();
            });
          });
      } */

  createShareholdersListComponent(host: ViewContainerRef) {
    let capTablesMode = this.featureToggleService.isApplicable('SHAREHOLDERS_MODE.CAP_TABLES');
    let shareholdingMode = this.featureToggleService.isApplicable('SHAREHOLDERS_MODE.SHAREHOLDING');
    let shareholdingComponent: Type<any>;
    if (capTablesMode) {
      shareholdingComponent = NewShareholdersComponent;
    } else if (shareholdingMode) {
      shareholdingComponent = ShareholdersListComponent;
    }
    this.moduleLoadService.loadModule(shareholdingComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(shareholdingComponent);
      this.currentRef = host.createComponent(factory);
      this.shareholdersList = this.currentRef.instance;
      this.currentRef.instance.readOnly = !isNil(this.data.readOnly);
      this.currentRef.instance.revisionId = this.data.revisionId;
      let data: any;
      if (capTablesMode) {
        data = {
          entity: isNil(this.deal) ? this.company : this.deal.company,
          entityType: 'COMPANY',
          readOnly: !isNil(this.data.readOnly),
          revisionId: this.data.revisionId,
          fundName: isNil(this.deal) || this.deal.fund == null ? '' : this.deal.fund.name,
          documentSource: this.data?.documentSource,
        };
      } else if (shareholdingMode) {
        data = {
          deal: this.deal,
          company: this.company,
          customTabView: this.customShareholderSection.customTabViews.find(
            (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Shareholding',
          ),
          customSection: this.customShareholderSection,
          documentSource: this.data?.documentSource,
        };
      }
      data = {
        ...data,
        isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
        relatedToEntity: this.data.relatedToEntity,
      };
      this.shareholdersList.data = data;
    });
  }

  createHeldHistoryComponent(host: ViewContainerRef) {
    const factory = this.componentFactoryResolver.resolveComponentFactory(HeldHistoriesComponent);
    this.currentRef = host.createComponent(factory);
    this.currentRef.instance.deal = this.deal;
    this.currentRef.instance.data = { isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights };
  }

  private createGovernanceCommitteeComponent(host: ViewContainerRef) {
    /* this.moduleLoadService.loadModule(GovernanceCommitteeComponent).then(()=>{ */
    const factory = this.componentFactoryResolver.resolveComponentFactory(GovernanceCommitteeComponent);
    this.currentRef = host.createComponent(factory); // this.shareholdersList = components.instance;
    this.currentRef.instance.deal = this.deal;
    this.currentRef.instance.company = this.company;
    let data = {
      ...this.data,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
      customTabView: this.customCommitteeMemberSection.customTabViews.find(
        (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Governance',
      ),
      customSection: this.customCommitteeMemberSection,
      relatedToEntity: this.data?.relatedToEntity,
    };
    this.currentRef.instance.data = data;
    /* this.deal!=null?components.instance.isByDeal = true:null;
        this.company!=null?components.instance.isByCompany = true:null; */
    /* }); */
  }

  createDocumentListComponent(host: ViewContainerRef) {
    this.moduleLoadService.loadModule(DocumentsListComponent).then(() => {
      const documentsFactory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentsListComponent);
      this.currentRef = host.createComponent(documentsFactory);
      this.currentRef.instance.africinvestEntity = !isNil(this.deal) ? this.deal.company : this.company;
      this.currentRef.instance.documentLinkedToEnums = [DocumentLinkedToEnum.CAP_TABLE, DocumentLinkedToEnum.DEAL];
      this.currentRef.instance.readOnly = !isNil(this.data.readOnly);
      this.currentRef.instance.dealId = !isNil(this.deal) ? this.deal.id : null;
      this.currentRef.instance.hasUpdateAccess = this.hasUpdateAccess;
      this.currentRef.instance.revisionId = this.data.revisionId;
      this.currentRef.instance.data = {
        isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
        relatedToEntity: this.data?.relatedToEntity,
        documentSource: this.data?.documentSource,
      };
    });
  }
  removeAffiliate(entity: any) {
    this.confirmationDialogService.displayConfirmModal(this.translateData.DELETE_ENTITY).subscribe(() => {
      this.shareholderService.removeAffiliate(entity.id).subscribe((res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Delete,
          EntityEnum.AFFILIATE,
        );
        this.getAffiliates();
        /*  this.shareholderService.getCompanyAffiliates(this.deal.id).subscribe(
                           res => {
                             this.affiliates = res;
                           }
                         ) */
      });
    });
  }

  addAffiliate() {
    this.editAffiliate(null);
  }

  editAffiliate(entity: any) {
    let windowConf = { ...AFFILIATE_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addAffiliate;
    let data: any;
    data = {
      deal: this.deal,
      company: this.company,
      affiliate: entity,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
      documentSource: this.data?.documentSource,
    };
    this.windowService
      .openWindowDeprecated(
        AddAffiliateComponent,
        data,
        this.windowConfigService.createConfig(
          windowConf,
          isNil(entity) ? this.componentName.ADD_AFFILIATE : this.componentName.EDIT_AFFILIATE,
        ),
      )
      .then((affiliateWindow) => {
        affiliateWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.AFFILIATE,
          );
          this.affiliates = [];
          this.getAffiliates();
          /* this.shareholderService.getCompanyAffiliates(this.deal.id).subscribe(
                  res => {
                    this.affiliates = res;
                  }
                ) */
        });
      });
  }

  viewHistory(affiliate) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: affiliate, entityName: EntityEnum.AFFILIATE };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateAffiliates: Affiliate[] = this.table.first != 0 ? this.affiliates.slice(0, this.table.first) : [];
      let page: Affiliate[] = this.affiliates.slice(this.table.first, this.table.first + 5);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateAffiliates.push(entry);
      });
      this.table.value = duplicateAffiliates;
      this.table.totalRecords = this.affiliates.length;
    } else {
      this.table.value = this.affiliates;
      this.table.totalRecords = this.affiliates.length;
    }
  }

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.affiliates;
      this.table.totalRecords = this.affiliates.length;
    }
  }

  updateAffiliateVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.AFFILIATE_STABLE)
      .subscribe();
  }
}
