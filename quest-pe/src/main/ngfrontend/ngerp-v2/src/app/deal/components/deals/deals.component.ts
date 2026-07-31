import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { SearchService } from '../../../utils/services/search.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_PIPELINE,
  Window,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { AddDealComponent } from '../add-deal/add-deal.component';
import { PermissionService } from '../../../utils/services/permission.service';
import { DealDetailsComponent } from '../../../pipeline/components/deal-details/deal-details.component';
import { DealService } from '../../services/deal.service';
import { TableConfig } from '../../deal.config';
import { DEAL, MEDIUM, TableDirective } from 'utils-lib';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import {
  ComponentIdentifierForVisibilityEnum,
  Deal,
  DealFilter,
  DealVisibility,
  EntityAuditEnum,
  NotificationStatusEnum,
  Status,
} from 'models-lib';
import { TableUtil } from '../../../utils/models/table-util';
import { LoadingBarService } from '@ngx-loading-bar/core';
import { isNil } from 'lodash';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { switchMap, takeUntil } from 'rxjs/operators';
import { Observable, Subject } from 'rxjs';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { TranslateService } from '@ngx-translate/core';
import { ImportFileData } from '../../../utils/models/import-file-data';
import { ImportFileWindowComponent } from '../../../utils/components/import-file-window/import-file-window.component';
import { IMPORT_WINDOW } from '../../../utils/components/import-file-window/import-window-config';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { CountryTreeComponent } from '../../../utils/components/country-tree/country-tree.component';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { SectorsTreeComponent } from '../../../utils/components/sectors-tree/sectors-tree.component';
import { EntityComponentBuilderService } from '../../../utils/services/entity-component-builder.service';
import { ClickableColumnsFormPickerService } from '../../../utils/services/table/clickable-columns-form-picker.service';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { FilterCalculatorService } from 'src/app/utils/services/table/filterCalculator';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { PipelineService } from 'src/app/pipeline/services/pipeline.service';
import { DealDetailsHeaderComponent } from 'src/app/pipeline/components/deal-details/deal-details-header/deal-details-header.component';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';
import { Sidebar } from 'primeng/sidebar';

@Component({
  selector: 'deals',
  templateUrl: './deals.component.html',
  styleUrls: ['./deals.component.css'],
  providers: [],
})
export class DealsComponent extends Window implements OnInit {
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('container', { read: ViewContainerRef, static: true }) TableColumEditorContainer: ViewContainerRef;
  @ViewChild('countryTreeComponent') countryTreeComponent: CountryTreeComponent;
  @ViewChild('sectorTreeComponent') sectorTreeComponent: SectorsTreeComponent;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  tableDirective: TableDirective;
  filterForm: FormGroup = this.fb.group({
    dealTemperature: [[]],
    funds: [[]],
    africinvestSector: [[]],
    locations: [[]],
    officeInCharge: [[]],
    sector: [[]],
    status: [[]],
    ruleId: -1,
    applyAccessRights: true,
  });
  dealsList: Deal[] = [];
  displaySearch: boolean = false;

  dealStatus: any[] = [];
  selectedWorkflowVersion: {
    workflowId: number;
    workflowVersion: string;
    pipeline: Status[];
  };
  isWorkflowDialogVisible: boolean = false;

  dealSnapshot: Deal = new Deal();
  filterParams: any;
  tableUtil = new TableUtil(
    this.dealService.loadDealsPage,
    this.dealService.getDealsTableColumns,
    TableConfig.converter,
    TableConfig.getFieldMapping(),
  );
  destroyed$: Subject<{}> = new Subject();
  uploadOn: boolean;
  backgroundColorOpacity: number = 0.1;
  details: any;
  componentName: any;
  items: any;

  Operations = Operations;
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'dealTemperature', isPresent: false, value: 'Deal Temperature', content: [], field: null },
    { name: 'funds', isPresent: false, value: 'Funds', content: [], field: 'name' },
    { name: 'africinvestSector', isPresent: false, value: 'Sectors', content: [], field: 'name' },
    { name: 'locations', isPresent: false, value: 'Locations', content: [], field: 'name' },
    { name: 'officeInCharge', isPresent: false, value: 'Office In Charge', content: [], field: 'officeName' },
    { name: 'sector', isPresent: false, value: 'Sector', content: [], field: 'name' },
    { name: 'status', isPresent: false, value: 'Deal Status', content: [], field: 'label' },
  ];
  currentSavedSearchName = '';
  waitingForExport = false;

  constructor(
    private loadingBar: LoadingBarService,
    private filterCalculatorService: FilterCalculatorService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private fb: UntypedFormBuilder,
    private windowConfigService: WindowConfigService,
    private dealService: DealService,
    private cfr: ComponentFactoryResolver,
    public searchService: SearchService,
    private windowService: WindowService,
    private permissionService: PermissionService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    public featureToggleService: FeatureToggleService,
    public globalDeleteService: GlobalDeleteService,
    private overviewService: DealCompanyOverviewService,
    private translateService: TranslateService,
    private parameterStorageService: ParameterStorageService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private exportBackendService: ExportBackendService,
    private entityComponentBuilderService: EntityComponentBuilderService,
    private clickableColumnsFormPickerService: ClickableColumnsFormPickerService,
    private accessRightService: AccessRightsService,
    private pipelineService: PipelineService,
    private scrollUpService: ScrollUpService,
  ) {
    super();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }

  get initialElements() {
    return this.filterParams.pipelineStatusList.map((elem) => elem['pipeline']).flat();
  }

  ngOnInit(): void {
    this.filterForm.valueChanges.subscribe((value) => {
      console.log('Form changed:', value);
    });
    this.initButtons().then();
    this.initializeFilter();
    this.dealService.dealType = this.data.dealType;
    this.initParamsOnFailure();
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.reloadPage();
      });
  }

  initializeFilter() {
    if (!isNil(this.data.ruleId)) {
      this.filterForm.patchValue({ ruleId: this.data.ruleId });
    }

    if (!isNil(this.data.applyAccessRights)) {
      this.filterForm.patchValue({ applyAccessRights: this.data.applyAccessRights });
    }

    let dealFilter = new DealFilter();
    dealFilter.convertFormToFilter(this.filterForm.value);
    this.dealService.filter.next(dealFilter);
  }

  filter() {
    this.closeFilterSideBar();
    this.updateQTableFilter();
    this.reloadTable();
    this.updateFilterCounter();
  }

  filterFollowOn(event) {
    this.dealService.displayFollowOn = event.checked;
    this.tableDirective.reloadTable();
  }

  onResetFilter() {
    this.closeFilterSideBar();
    this.cleanForm();
    this.updateQTableFilter();
    this.reloadTable();
    this.updateFilterCounter();
    this.updateSavedSearchName('');
  }

  cleanForm() {
    this.filterForm.patchValue(
      {
        dealTemperature: [],
        funds: [],
        africinvestSector: [],
        locations: [],
        officeInCharge: [],
        sector: [],
        status: [],
      },
      { onlySelf: true, emitEvent: true },
    );
    this.countryTreeComponent.resetTree();
    this.sectorTreeComponent.resetTree();
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  addDeal() {
    this.windowService.openWindowDeprecated(
      AddDealComponent,
      null,
      this.windowConfigService.createConfig(MEDIUM, this.componentName.NEW_COMPANY_AND_DEAL),
    );
  }

  async editDeal(deal) {
    if (!this.hasPermission('editDeal')) {
      return this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_EDIT_DEALS);
    }

    await this.setDealViewVisibility(deal);
    if (deal.visibility === DealVisibility.NONE) {
      return this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
    }

    await this.setDealAccessRightsPermissions(deal);
    if (deal.permissionLevel > 1) {
      this.openDealDetailsWindow(deal);
    } else {
      this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
    }
  }

  async setDealViewVisibility(deal) {
    await this.overviewService
      .checkDealVisibility(deal.id)
      .toPromise()
      .then((res) => {
        deal.visibility = res.visibility;
      });
  }

  async setDealAccessRightsPermissions(deal) {
    if (!deal.permissionLevel || deal.permissionLevel == 0) {
      await this.getPrivilegeSets(deal.id)
        .toPromise()
        .then((res) => {
          deal.permissionLevel = res.level;
          deal.viewSet = res.viewSet;
          deal.editSet = res.editSet;
        });
    }
  }

  openDealDetailsWindow(deal) {
    let title = this.buildDealTitle(deal);

    deal.operation = 'profile';
    deal.operationOrigin = 'pipeline';

    let windowConf = { ...DEAL };

    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editDeal;
    this.windowService
      .openWindowDeprecated(DealDetailsComponent, deal, this.windowConfigService.createConfig(windowConf, title))
      .then((dealWindow) => {
        dealWindow.onDataChange.subscribe((updatedDeal) => {
          if (updatedDeal) {
            this.pipelineService.getDealDetailsById(updatedDeal.id).subscribe((res) => {
              const newTitle = res?.name;
              dealWindow.updateTitle(newTitle);
              if (dealWindow.componentRef && dealWindow.componentRef.instance) {
                dealWindow.componentRef.instance.handleDataUpdate(res);
              }
            });
          }
        });
        dealWindow.onClose.subscribe((res) => {
          this.windowService.removeFromActiveWindow(dealWindow);
          this.tableDirective.reloadPage();
        });
      });
  }

  buildDealTitle(deal) {
    let title = deal.companyShortName;

    if (!isNil(deal.investmentEntities.firstInvestment)) {
      if (!isNil(deal.investmentEntities.firstInvestment.investmentEntity)) {
        title += `_${deal.investmentEntities.firstInvestment.investmentEntity.name}`;
      }
    }

    if (!isNil(deal.investmentEntities.coInvestments)) {
      deal.investmentEntities.coInvestments.forEach((investment) => {
        title += `_${investment.investmentEntity.name}`;
      });
    }

    return title;
  }

  viewHistory(deal) {
    let title = 'Revisions';
    const data = {
      entity: deal,
      operation: 'profile',
      operationOrigin: 'pipeline',
      entityName: EntityAuditEnum.DEAL,
    };
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  deleteDeal(dealId) {
    this.confirmationDialogService.displayConfirmModal('Are you sure you want to delete this deal ?').subscribe(() => {
      this.dealService.removeDeal(dealId).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Deal deleted",',
          'Success',
        );
        setTimeout(() => {
          this.tableDirective.reloadPage();
        }, 500);
      });
    });
  }

  exportDeals() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'deal-export',
        this.dealService.filter.getValue(),
        this.tableDirective.tableColumns.filter((col) => col.header != ''),
        'Deal.csv',
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  updateDealStatusParameter() {
    if (this.selectedWorkflowVersion != null) {
      this.filterParams.selectedPipeline = this.selectedWorkflowVersion.pipeline;
    }
    this.isWorkflowDialogVisible = false;
  }

  openFileImportWindow() {
    let data = new ImportFileData('DEAL', true, 'deals');
    let windowConf = { ...IMPORT_WINDOW };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.importData;
    this.windowService
      .openWindow(
        ImportFileWindowComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Import ${data.importName} File`),
      )
      .then((window) => {
        window.onDataChange.subscribe((close) => {
          setTimeout(() => {
            this.tableDirective.reloadPage();
          }, 1000);
        });
      });
  }

  hexToRgb(hex) {
    var result = /^#?([a-f\d]{2})([a-f\d]{2})([a-f\d]{2})$/i.exec(hex);
    var rgb = result
      ? {
          r: parseInt(result[1], 16),
          g: parseInt(result[2], 16),
          b: parseInt(result[3], 16),
        }
      : null;
    return rgb != null ? `rgb(${rgb.r},${rgb.g},${rgb.b},${this.backgroundColorOpacity})` : null;
  }

  setFormValue(savedForm: { formPatcher: any; name: string }) {
    this.cleanForm();
    this.filterForm.patchValue(savedForm.formPatcher);
    this.updateSavedSearchName(savedForm.name);
    this.countryTreeComponent.setCountriesFromSavedSearch(savedForm.formPatcher.locations);
    this.sectorTreeComponent.setSectorsFromSavedSearch(savedForm.formPatcher.sector);
    this.updateFilterCounter();
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.IMPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.hasPermission('importDeals'),
        icon: 'fa fa-cloud-upload',
        command: () => {
          this.openFileImportWindow();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.hasPermission('exportDealsToExcel'),
        icon: 'fa fa-cloud-download',
        command: () => {
          this.exportDeals();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: 'column modifier',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fas fa-glasses',
        command: () =>
          this.tableColumnVisibilityModifier
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.DEALS)
            .subscribe(),
      },
    ];
    this.items = this.items.filter((item) => item.visible);
  }

  closeSideBar() {
    this.displaySearch = false;
  }

  async showPanel(event, overlaypanel: OverlayPanel, deal) {
    await this.setDealAccessRightsPermissions(deal);
    overlaypanel.toggle(event);
  }

  onCompanyClick(deal: any) {
    let companyId$ = this.dealService.getCompanyIdFromDealId(deal.id);
    let companyDetailsWindowConfig$ = companyId$.pipe(
      switchMap((dealId) => this.entityComponentBuilderService.buildCompanyEntityComponent(dealId)),
    );
    companyDetailsWindowConfig$.toPromise().then((componentConfig) => {
      this.windowService.openWindowDeprecated(
        componentConfig.component,
        componentConfig.data,
        componentConfig.windowConfig,
      );
    });
  }

  onFundClick(fund: clickableFundDetails) {
    this.entityComponentBuilderService.openFundWindowDetails(fund.id).then();
  }

  isDealDeletable(deal): boolean {
    return deal.permissionLevel === 4;
  }

  onCountryPatched(countries: any) {
    this.displaySearch = true;
    this.countryTreeComponent.setCountriesFromSavedSearch(countries);
    this.filterForm.patchValue({ locations: countries });
  }

  patchFiler(deal) {
    this.displaySearch = true;
    this.clickableColumnsFormPickerService.patchFormList(
      this.initialElements,
      deal.dealStatus,
      'status',
      'label',
      this.filterForm,
    );
  }

  onSavedSearchInfoCancel() {
    this.closeSideBar();
    this.cleanForm();
    this.updateSavedSearchName('');
    this.updateQTableFilter();
    this.updateFilterCounter();
    this.reloadTable();
  }

  onSavedSearchFilterClick(event: any) {
    this.setFormValue(event);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  getPrivilegeSets(id: number): Observable<any> {
    return this.accessRightService.getPrivilegeSetByModuleNameAndId('pipeline', id);
  }

  onIconClick(fund) {
    if (this.hasPermission('editFund') && fund.id !== -1) {
      this.onFundClick(fund);
    }
  }

  private initParamsOnFailure() {
    if (!this.parameterStorageService.dealFilterParameters) {
      this.parameterStorageService.dealFilterParameters$.asObservable().subscribe((filterParams) => {
        this.filterParams = filterParams;
        this.intiParameters();
      });
    } else {
      this.intiParameters();
    }
  }

  private intiParameters() {
    this.filterParams = this.parameterStorageService.dealFilterParameters;
    this.selectedWorkflowVersion = this.filterParams.pipelineStatusList[0];
    this.filterParams.selectedPipeline = this.selectedWorkflowVersion.pipeline;
  }

  private updateQTableFilter() {
    let dealFilter = new DealFilter();
    dealFilter.convertFormToFilter(this.filterForm.value);
    this.dealService.filter.next(dealFilter);
  }

  private updateSavedSearchName(name: string) {
    this.currentSavedSearchName = name;
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  private reloadTable() {
    this.tableDirective.reloadTable();
  }

  private closeFilterSideBar() {
    this.displaySearch = false;
  }
}

interface clickableFundDetails {
  name: string;
  id: number;
}
