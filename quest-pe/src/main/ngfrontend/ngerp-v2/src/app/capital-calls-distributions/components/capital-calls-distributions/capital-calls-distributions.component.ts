import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import { CapitalCallAndDistribution } from '../../models/capital-calls-distribution';
import { CapitalCallsAndDistributionsService } from '../../services/capital-calls-and-distributions.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUND,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { isNil } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { AuditComponent, ContentUtil, FilterService, FooterUtils, GeneralConfigUtils, TableDirective } from 'utils-lib';
import { AddCapitalCallsDistComponent } from '../add-capital-calls-dist/add-capital-calls-dist.component';
import { ADD_ACTIVITY_CONFIG } from '../../../crm-activity/crm-activity.config';
import {
  ComponentIdentifierForVisibilityEnum,
  EntityEnum,
  FooterFieldConfig,
  FundName,
  NotificationStatusEnum,
  NotificationTypeEnum,
} from 'models-lib';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { noop } from 'rxjs';
import { TableUtil } from '../../../utils/models/table-util';
import { TableConfig } from '../../capital-call-distribution.config';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { ImportFileData } from '../../../utils/models/import-file-data';
import { ImportFileWindowComponent } from '../../../utils/components/import-file-window/import-file-window.component';
import { IMPORT_WINDOW } from '../../../utils/components/import-file-window/import-window-config';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { TableColumn } from '../../../utils/models/table-column';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TableColumnFilterUtilService } from '../../../utils/services/table/TableColumnFilterUtilService';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { CapitalCallsFilter } from '../../models/capital-calls-dist-filter';
import { marked } from 'marked';
import { DomSanitizer } from '@angular/platform-browser';
import { Sidebar } from 'primeng/sidebar';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';

@Component({
  selector: 'app-capital-calls-distributions',
  templateUrl: './capital-calls-distributions.component.html',
  styleUrls: ['./capital-calls-distributions.component.css'],
})
export class CapitalCallsDistributionsComponent extends AuditComponent implements OnInit {
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('filter', { static: true }) filter;
  @Input() fund: FundName;
  @Input() hasUpdateAccess: boolean = false;

  tableDirective: TableDirective;
  filterForm: FormGroup = this.fb.group({
    investors: [[]],
    funds: [[]],
    typeCashflow: [[]],
    startDate: [],
    endDate: [],
    lastResidualValue: [],
  });

  capitalCallsAndDistributions: CapitalCallAndDistribution[] = [];
  uploadOn: boolean = false;
  totalAmount: number = 0;
  isGlobal: boolean = true;
  cashflowTypes: any;
  displayFilter: boolean = false;
  componentName: any;
  items = [];
  tableUtil: TableUtil;
  capitalCallTemplates: TableColumn[] = [];
  ConfigUtil = GeneralConfigUtils;
  Operations = Operations;
  isGptLoading: boolean = false;
  capCallsAiAnalysis: any = null;
  ContentUtil = ContentUtil;
  waitingForExport = false;
  currentSavedSearchName = '';
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'investors', isPresent: false, value: 'Investors', content: [], field: 'name' },
    { name: 'funds', isPresent: false, value: 'Funds', content: [], field: 'name' },
    { name: 'typeCashflow', isPresent: false, value: 'Type Cashflow', content: [], field: 'code' },
    { name: 'startDate', isPresent: false, value: 'Start Date', content: [], field: 'officeName' },
    { name: 'endDate', isPresent: false, value: 'End Date', content: [], field: 'name' },
    { name: 'lastResidualValue', isPresent: false, value: 'Last Residual Value', content: [], field: 'name' },
  ];
  protected readonly TableConfig = TableConfig;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  constructor(
    private translateService: TranslateService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private exportBackendService: ExportBackendService,
    private tableColumnFilterUtilService: TableColumnFilterUtilService,
    private fb: UntypedFormBuilder,
    public searchService: SearchService,
    private capitalCallsAndDistributionsService: CapitalCallsAndDistributionsService,
    private confirmationDialogService: ConfirmationDialogService,
    private filterService: FilterService,
    private windowService: WindowService,
    private globalMessageService: GlobalMessageService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private windowConfigService: WindowConfigService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sanitizer: DomSanitizer,
    sharedService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
    public permissionService: PermissionService,
    public filterCalculatorService: FilterCalculatorService,
    private scrollUpService: ScrollUpService,
  ) {
    super(sharedService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    this.capitalCallTemplates = TableConfig.getCCDTableColumns(this.featureToggleService);
    this.initButtons();
    if (!isNil(this.fund)) {
      this.isGlobal = false;
      this.capitalCallsAndDistributionsService.fund = this.fund;
      this.capitalCallsAndDistributionsService.readOnly = this.data.readOnly;
      this.capitalCallsAndDistributionsService.revisionId = this.data.revisionId;
      this.filterForm.patchValue({ funds: [this.fund] });

      this.capitalCallsAndDistributionsService.filter.next(this.filterForm.value);
    }

    this.tableUtil = new TableUtil(
      this.capitalCallsAndDistributionsService.getCapitalCallsAndDistPage,
      this.getTableColumns,
      null,
      TableConfig.getFieldMapping(),
    );
    this.getParameters();
  }
  getParameters() {
    this.capitalCallsAndDistributionsService
      .getParameters()
      .subscribe((res) => (this.cashflowTypes = res['typeCashflow']));
  }

  calculateTotals(data) {
    this.totalAmount = 0;
    data.map((entity) => {
      if (entity != undefined) {
        this.totalAmount += entity.amount;
      }
    });
  }

  addCapitalCall() {
    let data = { fund: this.fund };
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.manageCapitalCalls;
    this.windowService
      .openWindowDeprecated(
        AddCapitalCallsDistComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_NEW_CAPIAL),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.saveCapitalCall(res);
        });
      });
  }

  saveCapitalCall(destribution: any) {
    if (isNil(destribution.amount)) {
      destribution.amount = 0;
    }
    this.capitalCallsAndDistributionsService.saveCapitalCall(destribution).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Capital call and distribution saved successfully',
        'Success',
      );
      this.capitalCallsAndDistributions[this.tableDirective.totalRecords] = res;
      this.tableDirective.totalRecords++;
      this.tableDirective.reloadTable();
    });
  }

  editCapitalCall(capitalCall: CapitalCallAndDistribution, index: number) {
    let data: any = { capitalCall };
    if (capitalCall != null) {
      data = { ...data, isReadOnlyAccessRights: !this.isCapitalCallsEditable(capitalCall), fund: this.fund };
    }
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.manageCapitalCalls;
    this.windowService
      .openWindowDeprecated(
        AddCapitalCallsDistComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_CAPIAL),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.saveCapitalCall(res);
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Edit,
            EntityEnum.CAPITALCALLANDDIST,
          );
          this.capitalCallsAndDistributions[index] = res;
          this.tableDirective.reloadTable();
        });
      });
  }

  deleteCapitalCall(capitalCall: CapitalCallAndDistribution) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this Capital call ?')
      .subscribe(() => {
        this.capitalCallsAndDistributionsService.deleteCapitalCall(capitalCall.id).subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Delete,
            EntityEnum.CAPITALCALLANDDIST,
          );
          this.capitalCallsAndDistributions = this.capitalCallsAndDistributions.filter((c) => c.id != capitalCall.id);
        });
      });
  }

  export() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'capital-calls-and-dists',
        this.capitalCallsAndDistributionsService.filter.getValue(),
        this.tableDirective.tableColumns,
        'capital-call.csv',
      )
      .subscribe((_) => (this.waitingForExport = false));
  }

  editDblClickEventHandler(capitalCall: CapitalCallAndDistribution, index: number) {
    if (this.isGlobal || (!this.isGlobal && this.hasUpdateOperationAccess())) {
      this.editCapitalCall(capitalCall, index);
    }
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  viewCapCallAndDistHistory(capitalCall) {
    let title = 'Revisions';
    var data = { entity: capitalCall, entityName: 'CapitalCallAndDist' };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  openFileImportWindow() {
    let data = new ImportFileData('CAPITALCALL', true, 'CapitalCallAndDists');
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
          }, 500);
        });
      });
  }

  setFormValue(savedForm: { formPatcher: any; name: string }) {
    this.cleanForm();
    this.updateSavedSearchInfoName(savedForm.name);
    this.filterForm.patchValue({
      ...savedForm.formPatcher,
      startDate: savedForm.formPatcher.startDate != null ? new Date(savedForm.formPatcher.startDate) : null,
      endDate: savedForm.formPatcher.endDate != null ? new Date(savedForm.formPatcher.endDate) : null,
    });
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  async initButtons() {
    this.items = [];
    if (this.hasPermission('importCapitalCall')) {
      this.items.push({
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.IMPORT').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-cloud-upload',
        command: () => {
          this.openFileImportWindow();
        },
      });
    }
    if (this.hasPermission('exportCapitalCall')) {
      this.items.push({
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.isGlobal,
        icon: 'fa fa-cloud-download',
        command: () => {
          this.export();
        },
      });
    }
    this.items.push({
      tooltipOptions: {
        tooltipLabel: 'column modifier',
        tooltipPosition: 'top',
      },
      visible: true,
      icon: 'fas fa-glasses',
      command: () =>
        this.tableColumnVisibilityModifier
          .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.CAPITALCALLS)
          .subscribe(),
    });
  }

  closeSideBar() {
    this.displayFilter = false;
  }

  isFooterSpecialVisible(tableColumn: TableColumn, footerConfigs: Partial<FooterFieldConfig>[]) {
    return FooterUtils.isFooterSpecialVisible(tableColumn, footerConfigs);
  }

  isEmptyFooterVisible(tableColumn: TableColumn, footerConfig: Partial<FooterFieldConfig>[]) {
    return FooterUtils.isEmptyFooterVisible(tableColumn, footerConfig);
  }

  getFooterTransformer(tableColumn: TableColumn, footerConfigs: Partial<FooterFieldConfig>[]) {
    return FooterUtils.getFooterTransformer(tableColumn, footerConfigs);
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  public getTableColumns = () => {
    let tableColumns = TableConfig.getCCDTableColumns(this.featureToggleService);
    if (!this.isGlobal) {
      tableColumns = this.tableColumnFilterUtilService.removeElementWithKeyEqual(tableColumns, 'header', [
        TableConfig.fund,
      ]);
    }
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.CAPITALCALLS,
      tableColumns,
    );
  };

  isCapitalCallsViewable(capitalCalls) {
    return capitalCalls.permissionLevel > 1;
  }

  isCapitalCallsEditable(capitalCalls) {
    return capitalCalls.permissionLevel > 2;
  }

  isCapitalCallsDeletable(capitalCalls): boolean {
    return capitalCalls.permissionLevel === 4;
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  closeFilterSideBar() {
    this.displayFilter = false;
  }
  reloadTable() {
    this.tableDirective.reloadTable();
  }

  onFilterClick() {
    this.updateQTableFilter(this.filterForm.value);
    this.updateFilterCounter();
    this.reloadTable();
    this.closeSideBar();
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.updateQTableFilter(this.filterForm.value);
    this.reloadTable();
  }

  onResetFilter() {
    this.cleanForm();
    this.closeSideBar();
    this.reloadTable();
    this.updateFilterCounter();
    this.updateSavedSearchInfoName('');
  }

  onToggle(event: Event, overlayPanel: any) {
    overlayPanel.toggle(event);
  }

  onPanelShow() {
    this.isGptLoading = true;
    this.analyseCapCallUsingAi();
  }

  analyseCapCallUsingAi(): void {
    this.capitalCallsAndDistributionsService.getCapitalCallAndDistsGptAnalysis(this.fund.id).subscribe(
      async (res: string) => {
        const fixedCharsesult = this.fixParagraphWrongChars(res);
        const highlightedResult = this.highlightKeywords(fixedCharsesult);
        const rawHtml = await marked(highlightedResult);
        this.capCallsAiAnalysis = this.sanitizer.bypassSecurityTrustHtml(rawHtml);
        this.isGptLoading = false;
      },
      (error: any) => {
        console.error('Error fetching valuations analysis', error);
        this.isGptLoading = false;
      },
    );
  }

  highlightKeywords(text: string): string {
    const increaseRegex = /\b(increase|increasing|increased)\b/gi;
    const decreaseRegex = /\b(decrease|decreasing|decreased)\b/gi;

    return text
      .replace(increaseRegex, '<span style="color:#046104;">$&</span>')
      .replace(decreaseRegex, '<span style="color:#a50303;">$&</span>');
  }

  fixParagraphWrongChars(input: string): string {
    const replacements: { [key: string]: string } = {
      'Ã¨': 'è',
      'Ã©': 'é',
      'Ã ': 'à',
      'Ã§': 'ç',
      Ãª: 'ê',
      'Ã»': 'û',
      'Ã´': 'ô',
      'Ã®': 'î',
      'Ã¢': 'â',
      'Ã«': 'ë',
      'Ã¯': 'ï',
      'Ã¼': 'ü',
      'Ã¶': 'ö',
      'Ã¹': 'ù',
      'â€™': '’',
      'â€œ': '“',
      'â€': '”',
      'â€“': '–',
      'â€”': '—',
      'â€¢': '•',
      'â€¦': '…',
      Â: '',
      'Ã‰': 'É',
    };

    let fixedParagraph = input;

    for (const [wrongChar, correctChar] of Object.entries(replacements)) {
      const regex = new RegExp(wrongChar, 'g');
      fixedParagraph = fixedParagraph.replace(regex, correctChar);
    }

    return fixedParagraph;
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  private updateSavedSearchInfoName(name: string) {
    this.currentSavedSearchName = name;
  }

  private updateQTableFilter(filter: CapitalCallsFilter) {
    this.capitalCallsAndDistributionsService.filter.next(filter);
  }

  private cleanForm() {
    this.filterForm.patchValue({
      investors: [],
      funds: [],
      typeCashflow: [],
      startDate: null,
      endDate: null,
      lastResidualValue: false,
    });
    if (!isNil(this.fund)) this.filterForm.patchValue({ funds: [this.fund] });
  }
}
