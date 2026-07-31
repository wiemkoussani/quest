import {
  AfterViewChecked,
  AfterViewInit,
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
} from '@angular/core';
import { SelectItem } from 'primeng/api';
import { Portfolio } from 'src/app/portfolio-company/models/portfolio';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_PORTFOLIO,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { DealDetailsComponent } from 'src/app/pipeline/components/deal-details/deal-details.component';
import { PortfolioService } from 'src/app/portfolio-company/services/portfolio.service';
import { SearchService } from '../../../utils/services/search.service';
import { CURRENCIES, DEAL_DETAILS_CONFIG, TableConfig } from '../../portfolio-company.config';
import {
  AuditComponent,
  FilterService,
  LARGE,
  TableDirective,
  TableColumnEditorWindowComponent,
  X_SMALL,
  FooterUtils,
  GeneralConfigUtils,
} from 'utils-lib';
import { OverlayPanel } from 'primeng/overlaypanel';
import { Calendar } from 'primeng/calendar';
import { AutoComplete } from 'primeng/autocomplete';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { TableUtil } from '../../../utils/models/table-util';
import {
  DealVisibility,
  EntityAuditEnum,
  PageQuery,
  PortfolioFilter,
  ComponentIdentifierForVisibilityEnum,
  HeaderConfig,
} from 'models-lib';
import { config, noop, Observable } from 'rxjs';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { isNil } from 'lodash';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { PortfolioHistoryComponent } from '../portfolio-history/portfolio-history.component';
import { VALUATION_CONFIG } from 'src/app/valuation/valuation-config';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { ImportFileData } from '../../../utils/models/import-file-data';
import { ImportFileWindowComponent } from '../../../utils/components/import-file-window/import-file-window.component';
import { IMPORT_WINDOW } from '../../../utils/components/import-file-window/import-window-config';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumn } from '../../../utils/models/table-column';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { CountryTreeComponent } from '../../../utils/components/country-tree/country-tree.component';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { SectorsTreeComponent } from '../../../utils/components/sectors-tree/sectors-tree.component';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { TranslateService } from '@ngx-translate/core';
import { PipelineService } from 'src/app/pipeline/services/pipeline.service';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';
import { Sidebar } from 'primeng/sidebar';

@Component({
  selector: 'app-portfolio-list',
  templateUrl: './portfolio-list.component.html',
  styleUrls: ['./portfolio-list.component.css'],
})
export class PortfolioListComponent extends AuditComponent implements OnInit, AfterViewInit, AfterViewChecked {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;
  @ViewChild('countryTreeComponent') countryTreeComponent: CountryTreeComponent;
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('calendar', { static: false }) calendar: Calendar;
  @ViewChild('autocomplete', { static: false }) autocomplete: AutoComplete;
  @ViewChild('sectorsTreeComponent') sectorsTreeComponent: SectorsTreeComponent;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  portfolios: Portfolio[] = [];
  currencies: SelectItem[] = CURRENCIES;
  currency: string = 'fcy';
  filterDate: Date;
  displayFilter: boolean = false;
  displayUpload: boolean = false;
  filterParams: any;
  importFile: any;
  progressValue: number = 0;
  portfolioSnapshot: Portfolio = new Portfolio();
  ID: string;
  totalPortfolioPerf: Portfolio = new Portfolio();
  filterForm: FormGroup = this.fb.group({
    africinvestSector: [[]],
    countries: [[]],
    endExitDate: [],
    endInvestDate: [],
    fund: [[]],
    offices: [[]],
    sector: [[]],
    startExitDate: [],
    startInvestDate: [],
    followOn: false,
  });
  tableDirective: TableDirective;
  tableUtil: TableUtil = new TableUtil(
    this.portfolioService.loadPortfolioPage,
    this.portfolioService.getTableColumns,
    TableConfig.converter,
    TableConfig.getFieldMapping(),
  );
  uploadOn: boolean = false;
  valuationDates: any[] = [];
  calendarOption: boolean = false;
  backgroundColorOpacity: number = 0.1;
  items: {}[];
  tableColumns: TableColumn[] = [];
  MinColNumber = 3;
  Operations = Operations;
  waitingForExport = false;
  currentSavedSearchName = '';
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'sector', isPresent: false, value: 'Sectors', content: [], field: 'name' },
    { name: 'fund', isPresent: false, value: 'Funds', content: [], field: 'name' },
    { name: 'countries', isPresent: false, value: 'Countries', content: [], field: 'name' },
    { name: 'offices', isPresent: false, value: 'Offices', content: [], field: 'officeName' },
    { name: 'endExitDate', isPresent: false, value: 'End Exit Date', content: [], field: 'name' },
    { name: 'endInvestDate', isPresent: false, value: 'End Invest Date', content: [], field: 'name' },
    { name: 'startExitDate', isPresent: false, value: 'Start Exit Date', content: [], field: 'name' },
    { name: 'startInvestDate', isPresent: false, value: 'Start Invest Date', content: [], field: 'name' },
    { name: 'followOn', isPresent: false, value: 'Follow On', content: [], field: 'name' },
  ];
  details: any;
  tableColumnsHeadersConfigs = TableConfig.getHeaderConfigs();
  private fieldConfigs = TableConfig.getFieldConfigs(this.featureToggleService);
  private footerConfigs = TableConfig.getFooterConfigs(this.featureToggleService);

  constructor(
    sharedService: SharedAuditService,
    private filterCalculatorService: FilterCalculatorService,
    private exportBackendService: ExportBackendService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private fb: UntypedFormBuilder,
    private componentFactoryResolver: ComponentFactoryResolver,
    public portfolioService: PortfolioService,
    private windowService: WindowService,
    private permissionService: PermissionService,
    public searchService: SearchService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    public featureToggleService: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private overviewService: DealCompanyOverviewService,
    private confirmationDialogService: ConfirmationDialogService,
    private parameterStorageService: ParameterStorageService,
    private accessRightService: AccessRightsService,
    private translateService: TranslateService,
    private pipelineService: PipelineService,
    private scrollUpService: ScrollUpService,
  ) {
    super(sharedService);
    this.ID = `_${Math.random().toString(36).substr(2, 9)}`;
    this.getTranslation();
  }

  get x() {
    return this.filterForm.get('followOn').value;
  }

  set x(event) {
    this.filterForm.patchValue({ followOn: event });
  }

  ngAfterViewChecked(): void {
    for (let index = 0; index < this.tableColumnsHeadersConfigs.length; index++) {
      const headerConf = this.tableColumnsHeadersConfigs[index];
      let realVisibleCols = this.tableColumns.filter(
        (col) => !col.invisible && headerConf.templates.some((temp) => temp === col.template),
      );
      if (realVisibleCols.length > 0 && realVisibleCols.length <= this.MinColNumber) {
        headerConf.icon = '';
      }
    }
  }

  ngOnInit() {
    this.initButtons();
    this.portfolioService.portfolioType = this.data.portfolioType;
    if (!this.data.isGlobal) {
      this.filterForm.patchValue({ fund: [this.data.fund] });
    }
    this.getTrimesterDate();
    this.updateQTableFilter(this.filterForm.value);
    this.filterParams = this.parameterStorageService.dealFilterParameters;
    this.getAllHistoryValuationDates();
  }

  ngAfterViewInit() {
    this.tableColumns = this.tableDirective.tableColumns;
    this.tableColumnsHeadersConfigs.forEach((colConfig) => this.toggleButton(colConfig));
  }

  getTranslation() {
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }

  onFilterClick() {
    this.updateFilterCounter();
    this.closeFilterSideBar();
    this.updateQTableFilter(this.filterForm.value);
    this.reloadTable();
  }

  getTrimesterDate() {
    let date = new Date();
    let month = date.getMonth();
    let year = date.getFullYear();
    if (month <= 2) this.filterDate = new Date(year - 1, 11, 31);
    else if (month <= 5 && month >= 3) this.filterDate = new Date(year, 2, 31);
    else if (month <= 8 && month >= 6) this.filterDate = new Date(year, 5, 30);
    else if (month <= 11 && month >= 9) this.filterDate = new Date(year, 8, 30);
  }

  async editPortfolio(portfolio) {
    let data = this.createPortfolioData(portfolio);

    await this.setPortfolioViewVisibility(data);

    if (data.visibility == DealVisibility.NONE) {
      return this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
    }

    await this.setPortfolioAccessRightsPermissions(portfolio);

    if (portfolio.permissionLevel > 1) {
      this.openDealDetailsWindow(portfolio, data);
    } else {
      this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
    }
  }

  createPortfolioData(portfolio: any): any {
    return {
      id: portfolio.id,
      operation: 'profile',
      operationOrigin: 'portfolio',
    };
  }

  async setPortfolioViewVisibility(data) {
    await this.overviewService
      .checkDealVisibility(data.id)
      .toPromise()
      .then((res) => {
        data.visibility = res.visibility;
      });
  }

  async setPortfolioAccessRightsPermissions(portfolio) {
    if (!portfolio.permissionLevel || portfolio.permissionLevel == 0) {
      await this.getPrivilegeSets(portfolio.id)
        .toPromise()
        .then((res) => {
          portfolio.permissionLevel = res.level;
          portfolio.viewSet = res.viewSet;
          portfolio.editSet = res.editSet;
        });
    }
  }

  getPrivilegeSets(id: number): Observable<any> {
    return this.accessRightService.getPrivilegeSetByModuleNameAndId('pipeline', id);
  }

  getPortfolioPermissionLevel(id: number): Observable<any> {
    return this.accessRightService.getDealHistoryPrivilegeLevel(id);
  }

  openDealDetailsWindow(portfolio, data) {
    let windowConf = { ...LARGE };
    windowConf.title = 'Deal Details';
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.editPortfolio;

    let deal = {
      ...data,
      permissionLevel: portfolio.permissionLevel,
      viewSet: portfolio.viewSet,
      editSet: portfolio.editSet,
    };

    this.windowService
      .openWindowDeprecated(
        DealDetailsComponent,
        deal,
        this.windowConfigService.createConfig(windowConf, `${portfolio.company}_${portfolio.funds}`),
      )
      .then((changes) => {
        changes.onDataChange.subscribe((updatedDeal) => {
          if (updatedDeal) {
            this.pipelineService.getDealDetailsById(updatedDeal.id).subscribe((res) => {
              const newTitle = res?.name;
              changes.updateTitle(newTitle);
              if (changes.componentRef && changes.componentRef.instance) {
                changes.componentRef.instance.handleDataUpdate(res);
              }
            });
          }
          this.tableDirective.reloadTable();
        });
      });
  }

  viewHistory(portfolio) {
    let title = 'Revisions';
    var data = {
      entity: portfolio,
      operation: 'profile',
      operationOrigin: 'portfolio',
      entityName: EntityAuditEnum.PORTFOLIO,
    };
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  run() {
    this.portfolioService.currency = this.currency;
    this.tableDirective.reloadTable();
  }

  cleanForm() {
    this.filterForm.patchValue({
      africinvestSector: [],
      countries: [],
      endExitDate: null,
      endInvestDate: null,
      fund: this.data.isGlobal ? noop() : [this.data.fund],
      offices: [],
      sector: [],
      startExitDate: null,
      startInvestDate: null,
      followOn: false,
    });
    this.countryTreeComponent.resetTree();
    this.sectorsTreeComponent.resetTree();
  }

  export() {
    let otherParams = this.portfolioService.getPageParams();
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'funds/export-portfolios/deals',
        this.portfolioService.filter.getValue(),
        this.tableDirective.tableColumns.filter((col) => col.header != ''),
        'Portfolio.csv',
        otherParams,
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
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

  async showPanel(event, portfolio: Portfolio, overlaypanel: OverlayPanel) {
    await this.setPortfolioHisotryAccessRightsPermissions(portfolio);
    this.portfolioSnapshot = portfolio;
    this.converter(this.portfolioSnapshot);
    overlaypanel.toggle(event);
  }

  async setPortfolioHisotryAccessRightsPermissions(deal) {
    if (!deal.historyPermissionLevel || deal.historyPermissionLevel == 0) {
      await this.getPortfolioPermissionLevel(deal.id)
        .toPromise()
        .then((res) => {
          deal.historyPermissionLevel = res;
        });
    }
  }

  public converter = (entry): Portfolio => {
    let portfolio = entry;
    portfolio.setPortfoliosectorsDisplayName(entry);
    return portfolio;
  };

  showAlert(event, portfolio: Portfolio, overlaypanel: OverlayPanel) {
    if (portfolio.portfolioInformation.missedInformation) {
      this.portfolioSnapshot = portfolio;
      overlaypanel.toggle(event);
    }
  }

  getAllHistoryValuationDates() {
    this.portfolioService.getAllValuationHistoryDate().subscribe((res) => {
      let labels = [];
      res.map((date) => {
        let valDate: any = {};
        valDate.value = new Date(date);
        valDate.label = new Date(date).toLocaleDateString('en-GB');
        if (labels.indexOf(valDate.label) < 0) {
          this.valuationDates.push(valDate);
          labels.push(valDate.label);
        }
      });
      let finaleOption = { label: 'Select From Calendar', value: 'calendar' };
      this.valuationDates.push(finaleOption);
      if (this.valuationDates.length != 1) {
        this.portfolioService.date = this.valuationDates[0].value.getTime();
        this.autocomplete.writeValue(this.valuationDates[0]);
      } else {
        let valDate: any = {};
        valDate.value = new Date();
        valDate.label = new Date().toLocaleDateString('en-GB');
        this.autocomplete.writeValue(valDate);
      }
    });
  }

  getDate(event) {
    if (event.value.value == 'calendar') {
      this.calendarOption = true;
      this.portfolioService.date = null;
      setTimeout(() => {
        this.calendar.showOverlay();
      }, 500);
    } else {
      this.calendarOption = false;
      this.portfolioService.date = event.value.value.getTime();
      this.tableDirective.reloadTable();
    }
  }

  editDblClickEventHandler(portfolio) {
    this.data.isGlobal || (!this.data.isGlobal && this.hasUpdateOperationAccess())
      ? this.editPortfolio(portfolio)
      : noop();
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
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

  showHistory(portfolio) {
    let title = `${portfolio.company}_${portfolio.funds}` + ` History`;
    let data = { dealId: portfolio.id, isReadOnlyAccessRights: !this.isDealHistoryEditable(portfolio) };
    this.windowService
      .openWindow(PortfolioHistoryComponent, data, this.windowConfigService.createConfig(VALUATION_CONFIG, title))
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.tableDirective.reloadTable();
        });
      });
  }

  onPageLoad() {
    this.tableDirective.onPage.subscribe((res) => this.updateQTableFilter(this.filterForm.value));
  }

  setFormValue(event: any) {
    let formValue = {
      ...event,
      startExitDate: event.startExitDate ? new Date(event.startExitDate) : null,
      startInvestDate: event.startInvestDate ? new Date(event.startInvestDate) : null,
      endExitDate: event.endExitDate ? new Date(event.endExitDate) : null,
      endInvestDate: event.endInvestDate ? new Date(event.endInvestDate) : null,
    };
    this.filterForm.patchValue(formValue);
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: 'column modifier',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fas fa-glasses',
        command: () => {
          this.openTableColumnEditor();
        },
      },
    ];
  }

  openTableColumnEditor = () => {
    this.windowService
      .openWindow(
        TableColumnEditorWindowComponent,
        { tableColumns: this.tableDirective.tableColumns, tableType: ComponentIdentifierForVisibilityEnum.PORTFOLIO },
        this.windowConfigService.createConfig({ ...X_SMALL }, 'Column Editor'),
      )
      .then((addContactWindow) => {
        addContactWindow.onDataChange.subscribe((tableColumnFromTableColumnEditor) => {
          this.tableColumnEditorBackendService
            .updateTemplate(tableColumnFromTableColumnEditor, ComponentIdentifierForVisibilityEnum.PORTFOLIO)
            .subscribe();
          let CurrentTableColumn = this.tableDirective.tableColumns.find(
            (tableColum) => tableColum.template === tableColumnFromTableColumnEditor.template,
          );

          CurrentTableColumn.invisible = tableColumnFromTableColumnEditor.invisible;
          CurrentTableColumn.toggledInvisible = CurrentTableColumn.invisible;

          let headerConfig = this.tableColumnsHeadersConfigs.find((config) =>
            config.templates.some((template) => template === tableColumnFromTableColumnEditor.template),
          );

          let realVisibleCols = this.tableColumns.filter(
            (col) => !col.invisible && headerConfig.templates.some((temp) => temp === col.template),
          );

          let frontVisibleCols = this.tableColumns.filter(
            (col) =>
              !col.invisible && !col.toggledInvisible && headerConfig.templates.some((temp) => temp === col.template),
          );

          if (!headerConfig.plusButtonClicked) {
            this.updateTableWhenPlusButtonClicked(frontVisibleCols, tableColumnFromTableColumnEditor, realVisibleCols);
          }
          if (realVisibleCols.length <= this.MinColNumber) {
            headerConfig.icon = '';
          } else {
            headerConfig.plusButtonClicked
              ? (headerConfig.icon = 'fa fa-minus-square-o')
              : (headerConfig.icon = 'fa fa-plus-square-o');
          }
        });
      });
  };

  updateTableWhenPlusButtonClicked(
    frontVisibleCols: TableColumn[],
    tableColumnFromTableColumnEditor: TableColumn,
    realVisibleCols: TableColumn[],
  ) {
    let colToUpdate = frontVisibleCols.filter((col) => col.template !== tableColumnFromTableColumnEditor.template);
    if (frontVisibleCols.length > this.MinColNumber) {
      colToUpdate[0].toggledInvisible = true;
    }
    if (frontVisibleCols.length < this.MinColNumber) {
      let toUpdateFrom = realVisibleCols.filter((col) => !frontVisibleCols.includes(col));
      let j = 0;
      for (let i = frontVisibleCols.length; i < this.MinColNumber; i++) {
        if (toUpdateFrom[j]) {
          toUpdateFrom[j].toggledInvisible = false;
          j++;
        }
      }
    }
  }

  isHeaderVisible(headerConfig: HeaderConfig) {
    return this.colspanNumber(headerConfig) > 0;
  }

  colspanNumber(headerConfig: HeaderConfig) {
    return this.tableColumns.filter(
      (col) =>
        !col.invisible &&
        !col.toggledInvisible &&
        col.clientVisible &&
        headerConfig.templates.some((temp) => temp === col.template),
    ).length;
  }

  toggleButton(headerConfig: HeaderConfig) {
    if (headerConfig.icon == '') return;
    let visibleCols = this.tableColumns.filter(
      (col) => !col.invisible && headerConfig.templates.some((temp) => temp === col.template),
    );
    if (visibleCols.length <= this.MinColNumber) {
      headerConfig.icon = '';
      headerConfig.plusButtonClicked = false;
      return;
    }
    if (headerConfig.plusButtonClicked) {
      headerConfig.icon = 'fa fa-plus-square-o';
      headerConfig.plusButtonClicked = !headerConfig.plusButtonClicked;
      visibleCols.splice(0, visibleCols.length - this.MinColNumber).forEach((col) => (col.toggledInvisible = true));
    } else {
      headerConfig.icon = 'fa fa-minus-square-o';
      headerConfig.plusButtonClicked = !headerConfig.plusButtonClicked;
      visibleCols.forEach((col) => (col.toggledInvisible = false));
    }
  }

  logger(data) {
    console.log(data);
  }

  isDealHistoryViewable(deal): boolean {
    return deal.historyPermissionLevel > 1;
  }

  isDealHistoryEditable(deal): boolean {
    return deal.historyPermissionLevel > 2;
  }

  onSavedSearchFilterClick(savedForm: { formPatcher: any; name: string }) {
    this.setFormValue(savedForm.formPatcher);
    this.countryTreeComponent.setCountriesFromSavedSearch(savedForm.formPatcher.countries);
    this.sectorsTreeComponent.selectSearch(savedForm.formPatcher.sector);
    this.updateSavedSearchInfoName(savedForm.name);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  closeFilterSideBar() {
    this.displayFilter = false;
  }

  onResetFilter() {
    this.cleanForm();
    this.updateQTableFilter(new PortfolioFilter());
    this.updateFilterCounter();
    this.updateSavedSearchInfoName('');
    this.reloadTable();
    this.closeFilterSideBar();
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.updateQTableFilter(this.filterForm.value);
    this.reloadTable();
  }

  isFooterSpecialVisible(tableColumn: TableColumn) {
    return FooterUtils.isFooterSpecialVisible(tableColumn, this.fieldConfigs);
  }

  isEmptyFooterVisible(tableColumn: TableColumn) {
    return FooterUtils.isEmptyFooterVisible(tableColumn, this.fieldConfigs);
  }

  getToolTipTransformedValue(tableColumn: TableColumn, entity: unknown) {
    return FooterUtils.getToolTipTransformedValue(this.footerConfigs, tableColumn, entity);
  }

  getFieldTransformedValue(tableColumn: TableColumn, entity: unknown) {
    let f = GeneralConfigUtils.getFieldTransformedValue(this.fieldConfigs, tableColumn, entity);
    return f;
  }

  private updateQTableFilter(portfolioFilter: PortfolioFilter) {
    this.portfolioService.filter.next(portfolioFilter);
    this.portfolioService.displayedFollowOn = this.filterForm.get('followOn').value;
  }

  private updateSavedSearchInfoName(name: string) {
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
}
