import {
  AfterViewChecked,
  ChangeDetectorRef,
  Component,
  ElementRef,
  OnInit,
  PipeTransform,
  Renderer2,
  ViewChild,
} from '@angular/core';
import {
  NotificationStatusEnum,
  PageQuery,
  EntityAuditEnum,
  FooterFieldConfig,
  ComponentIdentifierForVisibilityEnum,
  TableVisibilityPropertiesDto,
  EntityEnum,
  NotificationTypeEnum,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Cashflow } from 'src/app/investment-cashflows/models/cashflow';
import { CashflowFilter } from 'src/app/investment-cashflows/models/cashflow-filter';
import { PermissionService } from 'src/app/utils/services/permission.service';
import CashflowDialogComponent from 'src/app/investment-cashflows/components/cashflow-dialog/cashflow-dialog.component';
import { InvestmentCashflowsService } from '../../services/investment-cashflows.service';
import { SearchService } from '../../../utils/services/search.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUND,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { isNil } from 'lodash';
import { CASHFLOWS_CONFIG, CASHFLOWS_DOCS_CONFIG, TableConfig } from '../../cashflow-config';
import { CashflowSums } from 'src/app/investment-cashflows/models/cashflow-sums';
import { firstValueFrom, noop } from 'rxjs';
import { CashflowParameters } from '../../models/cashflow-parameters';
import { TableDirective, AuditComponent, GeneralConfigUtils, FooterUtils, GLOBAL_DOCUMENTS_CONFIG } from 'utils-lib';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { TableUtil } from '../../../utils/models/table-util';
import { CashflowDocumentsComponent } from '../cashflow-documents/cashflow-documents.component';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { ImportFileData } from '../../../utils/models/import-file-data';
import { ImportFileWindowComponent } from '../../../utils/components/import-file-window/import-file-window.component';
import { IMPORT_WINDOW } from '../../../utils/components/import-file-window/import-window-config';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumn } from '../../../utils/models/table-column';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { marked } from 'marked';
import { DomSanitizer } from '@angular/platform-browser';
import { InstrumentsService } from 'src/app/instruments/services/instruments.service';
import { InstrumentTypeEnum } from 'src/app/instruments/models/instrument-type-enum';
import { Sidebar } from 'primeng/sidebar';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';
import { CashflowFields } from '../../models/cashflow-fields';
import { CashflowFieldsService } from '../../services/cashflow-fields.service';
import { CashflowFieldSingularValue } from '../../models/CashflowFieldSingularValue';
import { DocumentsListComponent } from '../../../documents/components/documents-list/documents-list.component';
import { AiInsightDTO } from '../../../ia-chat/models/AiInsightDTO';
import { HttpErrorResponse } from '@angular/common/http';
import { FundLiberationService } from '../../../fund-liberation/services/fund-liberation.service';

@Component({
  selector: 'cashflows-list',
  templateUrl: './cashflows-list.component.html',
  styleUrls: ['./cashflows-list.component.css'],
  providers: [InvestmentCashflowsService],
})
export class CashflowsListComponent extends AuditComponent implements OnInit, AfterViewChecked {
  @ViewChild('tr') tr;
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  cashflows: Cashflow[] = [];
  cashflowFieldValuesMap = new Map<string, CashflowFieldSingularValue[]>();

  timeLineCashFlows: Cashflow[] = [];
  cashflowsParameters: CashflowParameters = new CashflowParameters();
  formControlProperties: formControlProperty[] = [
    { name: 'companies', isPresent: false, value: 'Companies', content: [], field: 'name' },
    { name: 'endDate', isPresent: false, value: 'End Date', content: [], field: 'name' },
    { name: 'fund', isPresent: false, value: 'Fund', content: [], field: 'name' },
    { name: 'startDate', isPresent: false, value: 'Start Date', content: [], field: null },
    { name: 'transactionNature', isPresent: false, value: 'Transaction Nature', content: [], field: 'code' },
    { name: 'includeValuation', isPresent: false, value: 'Include Valuation', content: [], field: null },
    { name: 'lastValuation', isPresent: false, value: 'Last Valuation', content: [], field: null },
    { name: 'valuationOnly', isPresent: false, value: 'Valuation Only', content: [], field: null },
    { name: 'instruments', isPresent: false, value: 'Instruments', content: [], field: 'name' },
    { name: 'instrumentType', isPresent: false, value: 'Instrument Type', content: [], field: 'label' },
  ];

  filterForm: FormGroup;
  sums: CashflowSums = new CashflowSums();
  sumsMap: Map<string, number> = new Map();
  tableDirective: TableDirective;
  displayFilter: boolean;
  displayUpload: boolean = false;
  uploadOn: boolean;
  tableUtil: TableUtil;
  displayList: boolean = false;
  componentName: any;
  tableMode: boolean = true;
  cashflowTranslationData: any = true;
  items: any;
  tableColumnsAsInput: TableColumn[] = [];
  waitingForExport = false;
  totalOfFilteredElements = 0;
  currentSavedSearchName = '';
  isGptLoading: boolean = false;
  cashflowAiAnalysis: any = null;
  AfterFirstViewChecked = 0;
  Operations = Operations;
  protected readonly ConfigUtil = GeneralConfigUtils;
  protected readonly TableConfig = TableConfig;
  visibilityConfigs: TableVisibilityPropertiesDto[] = [];
  instrumentsList = [];
  instrumentTypes = [];
  cashflowFieldsList: CashflowFields[];
  cashflowFieldsMap = new Map<string, CashflowFields>();
  specialCashFlowFooterConfig: any;
  subFundList = [];
  investmentScopeList: any[] = [
    { label: 'Catalogue', value: 'CATALOGUE' },
    { label: 'Hors Catalogue', value: 'HORS_CATALOGUE' },
    { label: 'Libre', value: 'LIBRE' },
  ];
  translateItems: any;
  invRate: number;

  constructor(
    private translateService: TranslateService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private exportBackendService: ExportBackendService,
    private cashflowsService: InvestmentCashflowsService,
    private fb: UntypedFormBuilder,
    private globalMessageService: GlobalMessageService,
    private permissionService: PermissionService,
    public searchService: SearchService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    sharedService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
    private render: Renderer2,
    private filterCalculatorService: FilterCalculatorService,
    private sanitizer: DomSanitizer,
    private instrumentService: InstrumentsService,
    private translate: TranslateService,
    private scrollUpService: ScrollUpService,
    private cashflowFieldsService: CashflowFieldsService,
    private cdRef: ChangeDetectorRef,
    public fundLiberationService: FundLiberationService,
  ) {
    super(sharedService);

    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.translateService.get('COMMON').subscribe((res) => {
      this.translateItems = res;
    });
  }

  ngAfterViewChecked() {
    if (this.tableDirective && this.AfterFirstViewChecked === 0) {
      this.tableDirective.onTableColumnUpdate.subscribe(() => {
        this.tableColumnsAsInput = this.tableDirective.tableColumns;
        this.cdRef.detectChanges();
      });
      this.tableColumnsAsInput = this.tableDirective.tableColumns;
      this.cdRef.detectChanges();
      this.AfterFirstViewChecked++;
    }
  }

  async ngOnInit() {
    this.filterForm = this.fb.group({
      companies: [[]],
      endDate: [],
      fund: [[]],
      subFund: [[]],
      startDate: [],
      transactionNature: [[]],
      lastValuation: [false],
      valuationOnly: [this.isValuationCashflows()],
      includeValuation: [false],
      visibilityConfig: null,
      instrumentType: [[]],
      instruments: [[]],
      investmentScope: [[]],
    });
    await this.getAllCashflowFields();
    this.specialCashFlowFooterConfig = TableConfig.specialCashFlowFooter(this.cashflowFieldsList);
    this.initButtons().then();
    this.translateService.get('CASHFLOW').subscribe((res) => {
      this.cashflowTranslationData = res;
    });

    this.data.isValuationRelated = this.isValuationCashflows();
    if (this.data.fundRelated) this.filterForm.patchValue({ fund: [this.data.fund] });
    if (this.data.dealRelated && !isNil(this.data.fund)) {
      let funds = [this.data.fund];
      if (this.data.cofunds != null) {
        funds.push(...this.data.cofunds);
      }
      this.filterForm.patchValue({
        fund: funds,
        companies: [this.data.company],
      });
    }
    this.cashflowsService.setFields(this.data);
    await this.cashflowsService
      .getParameters(this.isValuationCashflows())
      .toPromise()
      .then((res) => {
        this.cashflowsParameters.investmentCashflowTypes = res['investmentCashflowType'];
      });
    const columns = await this.cashflowsService.getCashflowTableColumns();
    if (this.isExitTermsCashflows()) {
      this.cashflowsParameters.investmentCashflowTypes = this.data.investmentCashflowTypes.filter(
        (param) => param.instrument == 'EQUITY' && param['type'] == 'DIVESTMENT',
      );
      this.cashflowsService.setValuationFilterFields(this.cashflowsParameters.investmentCashflowTypes);

      this.tableUtil = new TableUtil(
        this.cashflowsService.loadCashFlowPage,
        () => columns,
        TableConfig.converter,
        TableConfig.getFieldMapping(),
      );
      this.displayList = true;
      return;
    }
    if (this.isValuationCashflows()) {
      this.tableUtil = new TableUtil(
        this.cashflowsService.loadCashFlowPage,
        () => columns,
        TableConfig.converter,
        TableConfig.getFieldMapping(),
      );
      this.displayList = true;
      return;
    }
    this.displayList = true;
    this.tableUtil = new TableUtil(
      this.cashflowsService.loadCashFlowPage,
      () => columns,
      TableConfig.converter,
      TableConfig.getFieldMapping(),
    );
    this.getInstrumentsList();
    this.setInstrumentTypes();
    this.getSubFundList();
  }

  async getAllCashflowFields(): Promise<void> {
    try {
      const res = await this.cashflowFieldsService.getActiveAndNonPrincipalCashflowFields().toPromise();
      this.cashflowFieldsList = res;
      this.cashflowFieldsList.forEach((cashflowField) => {
        this.cashflowFieldsMap.set(cashflowField.labelKey, cashflowField);
      });
    } catch (error) {
      console.error(error);
    }
  }
  async getInvestmentRateParam(): Promise<void> {
    try {
      const res = await this.cashflowsService.getInvestmentRateParam().toPromise();
      this.invRate = res;
    } catch (error) {
      console.error(error);
    }
  }
  getValuesList(cashflow: Cashflow, fieldLabelKey: string) {
    let valueList = [];
    cashflow.cashflowFieldValues.forEach((fieldValue) => {
      let field = fieldValue.cashflowField;
      if (field.labelKey == fieldLabelKey && field.active) {
        valueList = fieldValue.values;
      }
    });
    return valueList;
  }
  getFieldValue(
    cashflow: Cashflow,
    fieldLabelKey: string,
    entityType?: 'COMPANY' | 'FUND' | 'INSTRUMENT' | 'SEARCH' | 'FILE',
  ): any {
    let  valueList = this.getValuesList(cashflow, fieldLabelKey);
    let field = this.cashflowFieldsMap.get(fieldLabelKey);
    return this.cashflowFieldsService.getFieldValue(cashflow, field, valueList, entityType);
  }
  initVisibilityConfigs() {
    this.tableColumnEditorBackendService
      .getTableVisibilityDetails(ComponentIdentifierForVisibilityEnum.CASHFLOW)
      .subscribe((visibilityConfigs) => (this.visibilityConfigs = visibilityConfigs));
  }

  filter(dealRelated: boolean, isFilter: boolean, lastValuation?: any) {
    if (dealRelated) {
      console.log('dealRelated', dealRelated);
      this.filterForm.value.lastValuation = isFilter ? lastValuation : lastValuation?.checked;
      this.isValuationCashflows() && this.filterForm?.value.transactionNature.length == 0
        ? (this.filterForm.value.transactionNature = [...this.cashflowsParameters.investmentCashflowTypes])
        : noop();
      this.cashflowsService.filter.next(this.filterForm.value);
    }
    this.reloadTable();
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  calculateTotals(data) {
    this.sumsMap = new Map();
    data.map((cashflow) => {
      this.cashflowFieldsList.forEach((field) => {
        if (field.fieldType == 'NUMBER') {
          this.updateTotals(cashflow, field);
        } else if (field.fieldType == 'MULTICURRENCY') {
          this.updateTotals(cashflow, field, 'INSTRUMENT');
          this.updateTotals(cashflow, field, 'FUND');
          this.updateTotals(cashflow, field, 'COMPANY');
        }
      });
    });
  }

  updateTotals(cashflow: Cashflow, field: CashflowFields, entityType?: 'INSTRUMENT' | 'FUND' | 'COMPANY') {
    let key = this.getTemplateNameFromLabel(field.label, entityType);
    if (!this.sumsMap.has(key)) {
      this.sumsMap.set(key, 0);
    }
    let oldSum = this.sumsMap.get(key);
    let value: number = parseFloat(this.getFieldValue(cashflow, field.labelKey, entityType));
    if (!isNaN(value)) {
      this.sumsMap.set(key, oldSum + value);
    }
  }

  addCashflow() {
    let windowConf = { ...CASHFLOWS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.addFundCashflow;
    let cashflow: Cashflow = new Cashflow();
    !isNil(this.data.fund) ? (cashflow.fund = this.data.fund) : noop();
    cashflow.company = this.data.company != undefined ? this.data.company : null;
    let isValuationCashflow = this.isValuationCashflows();
    let data: any = {
      cashflow,
      dealRelated: this.data.dealRelated,
      isValuation: isValuationCashflow,
      fund: this.data.fund,
      cofunds: this.data.cofunds,
      documentSource: this.data?.documentSource,
      relatedToEntity: this.data?.relatedToEntity,
    };
    this.windowService
      .openWindowDeprecated(
        CashflowDialogComponent,
        data,
        this.windowConfigService.createConfig(
          windowConf,
          isValuationCashflow ? this.componentName.ADD_VALUATION : this.componentName.ADD_FUND_CASHFLOW,
        ),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.saveCashflow(res, addWindow);
        });
      });
  }

  saveCashflow(cashflow, window) {
    this.cashflowsService.saveCashflow(cashflow).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.CASHFLOW,
        );
        window.close();
        this.tableDirective.reloadTable();
      },
      async (error) => {
        if (error.error == 'INVESTMENT_THRESHOLD_EXCEEDED') {
          await this.getInvestmentRateParam();
          let notifMessage = this.translateItems.TOTAL_INVESTED_AMOUNT_EXCEEDS_FUND_COMMITMENT_LIMIT;
          let rate = `${this.invRate * 100}%`;
          notifMessage = notifMessage.replace('${Rate}', rate);
          this.globalMessageService.NotificationPopupGeneratorCustomMessage(
            NotificationStatusEnum.Error,
            NotificationTypeEnum.Save,
            EntityEnum.CASHFLOW,
            notifMessage,
          );
        }
      },
    );
  }

  hasPermissionToEdit() {
    return this.isValuationCashflows()
      ? this.hasPermission('editPortfolioValuation')
      : this.hasPermission('editFundCashflow');
  }

  editCashflow(cashflow: Cashflow) {
    let windowConf = { ...CASHFLOWS_CONFIG };
    let permissionLevel = cashflow.permissionLevel;
    windowConf.tutoInfo = INTRO_CONFIG_FUND.addFundCashflow;
    if (
      this.isValuationCashflows()
        ? this.hasPermission('editPortfolioValuation')
        : this.hasPermission('editFundCashflow')
    ) {
      this.cashflowsService.getFundCashflow(cashflow.id).subscribe((res: Cashflow) => {
        let cashflow: Cashflow = new Cashflow();
        cashflow.convertTo(res);
        let aux: Cashflow = Object.assign(new Cashflow(), cashflow);
        //!isNil(this.data.fund) ? (aux.fund = this.data.fund) : noop();
        let isValuationCashflow = this.isValuationCashflows();
        let data: any = {
          cashflow: aux,
          duplicate: true,
          dealRelated: this.data.dealRelated,
          isValuation: isValuationCashflow,
          documentSource: this.data?.documentSource,
          relatedToEntity: this.data?.relatedToEntity,
        };
        if (!isNil(cashflow.selectedLoanPortion)) {
          data.portion = cashflow.selectedLoanPortion;
          data.receivableRelated = true;
        }
        cashflow.permissionLevel = permissionLevel;
        data = { ...data, isReadOnlyAccessRights: !this.isCashflowEditable(cashflow) };

        this.windowService
          .openWindowDeprecated(
            CashflowDialogComponent,
            data,
            this.windowConfigService.createConfig(
              windowConf,
              isValuationCashflow ? this.componentName.EDIT_VALUATION : this.componentName.EDIT_FUND_CASHFLOW,
            ),
          )
          .then((editWindow) => {
            editWindow.onDataChange.subscribe((res) => {
              this.saveCashflow(res, editWindow);
            });
          });
        this.filter(data.dealRelated, true, false);
      });
    }
  }

  hasPermissionToDelete() {
    return this.isValuationCashflows()
      ? this.hasPermission('removePortfolioValuation')
      : this.hasPermission('removeFundCashflow');
  }

  deleteCashflow(cashflow: Cashflow) {
    if (
      this.isValuationCashflows()
        ? this.hasPermission('removePortfolioValuation')
        : this.hasPermission('removeFundCashflow')
    ) {
      this.confirmationDialogService
        .displayConfirmModal('Do you really want to delete this Cashflow?')
        .subscribe(() => {
          this.cashflowsService.deleteCashflow(cashflow.id).subscribe(
            (res) => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                'Cashflow deleted',
                'Success',
              );
              this.tableDirective.reloadPage();
            },
            (err) => {
              console.log(err);
              if (err.status == 400) {
                this.confirmationDialogService.displayAlertModal(
                  'Sorry, you can not delete this cashflow because it is related to another receivable',
                );
              }
            },
          );
        });
    } else {
      this.confirmationDialogService.displayAlertModal('Sorry, you do not have permission to remove fund cashflow');
    }
  }

  exportCashflows() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'fund-cashflows',
        this.cashflowsService.filter.getValue(),
        this.tableDirective.tableColumns,
        this.isValuationCashflows() ? 'Valuation.csv' : 'Cashflows.csv',
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  isValuationCashflows(): boolean {
    return !isNil(this.data.isPortfolioValuation) && this.data.isPortfolioValuation;
  }

  isExitTermsCashflows(): boolean {
    return !isNil(this.data.exitTermsRelated) && this.data.exitTermsRelated;
  }

  downloadAttachements(cashflow: Cashflow) {
    console.log(cashflow);
    let data: any = { documents: cashflow.documents };
    this.windowService
      .openWindowDeprecated(
        CashflowDocumentsComponent,
        data,
        this.windowConfigService.createConfig(CASHFLOWS_DOCS_CONFIG, 'Download Attachement'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {});
      });
  }

  hasNoAttachements(cashflow: Cashflow): boolean {
    return isNil(cashflow.documents) || cashflow.documents.length == 0;
  }

  getRelatedComponentListTitle(): string {
    return this.isValuationCashflows() || this.isExitTermsCashflows()
      ? this.isValuationCashflows()
        ? this.componentName.VALUATION_LIST
        : this.componentName.EXIT_TERMS
      : this.componentName.CASHFLOW_LIST;
  }

  editDblClickEventHandler(cashflow: Cashflow) {
    ((this.data.isGlobal || (this.data.fundRelated && this.hasUpdateOperationAccess())) &&
      !this.isValuationCashflows()) ||
    ((this.data.dealRelated || this.isValuationCashflows()) && !this.isExitTermsCashflows())
      ? this.editCashflow(cashflow)
      : noop();
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }

  async onValuationInclusion(event) {
    var hasValuationTransactionNatures: boolean = this.cashflowsParameters.investmentCashflowTypes.some(
      (invType) => invType['type'] == 'VALUATION',
    );
    if (event && !hasValuationTransactionNatures) {
      await this.cashflowsService
        .getParameters(true)
        .toPromise()
        .then((res) => {
          this.cashflowsParameters.investmentCashflowTypes.push(...res['investmentCashflowType']);
        });
    }
    if (!event) this.filterForm.patchValue({ lastValuation: false });
    if (!event && hasValuationTransactionNatures)
      this.cashflowsParameters.investmentCashflowTypes = this.cashflowsParameters.investmentCashflowTypes.filter(
        (invType) => invType['type'] != 'VALUATION',
      );
  }

  isLastValuationShownForCashflows(): boolean {
    return !this.isValuationCashflows() && !this.isExitTermsCashflows() && this.filterForm?.value.includeValuation;
  }

  viewHistory(cashflow?) {
    const title = 'Revisions';
    const data = { entity: cashflow, entityName: EntityAuditEnum.DEALVALUATION };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  openFileImportWindow() {
    let data = this.data?.isPortfolioValuation
      ? new ImportFileData('VALUATION', true, 'VALUATIONS')
      : new ImportFileData('FUNDCASHFLOW', true, 'CASHFLOWS');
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

  showTable() {
    this.tableMode = true;
  }

  showTimeline() {
    this.tableMode = false;
  }

  getIcon(cashflow: Cashflow): string {
    let type = cashflow.transactionNature.type;
    switch (type) {
      case 'INVESTMENT':
        return 'pi pi-chart-line';
      case 'CURRENT_PROCEEDS':
        return 'pi pi-money-bill';
      case 'DIVESTMENT':
        return 'pi pi-chart-bar';
      case 'VALUATION':
        return 'pi pi-dollar';
      case 'FEE':
        return 'pi pi-credit-card';
      default:
        return '';
    }
  }

  getIconColor(cashflow: Cashflow): string {
    let type = cashflow.transactionNature.type;
    switch (type) {
      case 'INVESTMENT':
        return 'green';
      case 'CURRENT_PROCEEDS':
        return 'blue';
      case 'DIVESTMENT':
        return 'orange';
      case 'VALUATION':
        return 'yellow';
      case 'FEE':
        return 'red';
      default:
        return '';
    }
  }

  refresh(data) {
    this.timeLineCashFlows = data;
  }

  setFormValueOnSavedSearchChange(savedForm: { formPatcher: any; name: string }) {
    let currentCompanies, currentFund;
    if (!this.data.isGlobal) {
      currentCompanies = this.filterForm.get('companies')?.value;
      currentFund = this.filterForm.get('fund')?.value;
    }
    console.log(this.filterForm.contains('subFund'));

    this.cleanForm();
    const patchData = {
      ...savedForm.formPatcher,
      endDate: savedForm.formPatcher.endDate != null ? new Date(savedForm.formPatcher.endDate) : null,
      startDate: savedForm.formPatcher.startDate != null ? new Date(savedForm.formPatcher.startDate) : null,
    };
    if (!this.data.isGlobal) {
      patchData.companies = currentCompanies;
      patchData.fund = currentFund;
    }
    this.filterForm.patchValue(patchData);

    this.updateSavedSearchInfoName(savedForm.name);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  async initButtons() {
    this.items = [];
    if (
      this.isValuationCashflows()
        ? this.hasPermission('exportPortfolioValuationToExcel')
        : this.hasPermission('exportFundCashflowToExcel')
    ) {
      this.items.push({
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-cloud-download',
        command: () => {
          this.exportCashflows();
        },
      });
    }
    if (
      this.isValuationCashflows()
        ? this.hasPermission('importPortfolioValuationToExcel')
        : this.hasPermission('importFundCashflowToExcel')
    ) {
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
    this.items = [
      ...this.items,

      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.TABLE').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-table',
        command: () => {
          this.showTable();
        },
      },

      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.TIMELINE').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'pi pi-sort-numeric-down-alt',
        command: () => {
          this.showTimeline();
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
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.CASHFLOW)
            .subscribe(),
      },
    ];
  }

  closeSideBar() {
    this.displayFilter = false;
  }

  isFooterSpecialVisible(tableColumn: TableColumn, footerConfigs: FooterFieldConfig[]) {
    return FooterUtils.isFooterSpecialVisible(tableColumn, footerConfigs);
  }

  getField(tableColumn: TableColumn, footerConfigs: FooterFieldConfig[]) {
    return FooterUtils.getField(tableColumn, footerConfigs);
  }

  isEmptyFooterVisible(tableColumn: TableColumn, footerConfig: FooterFieldConfig[]) {
    return FooterUtils.isEmptyFooterVisible(tableColumn, footerConfig);
  }

  getFooterTransformer(tableColumn: TableColumn, footerConfigs: FooterFieldConfig[]) {
    return FooterUtils.getFooterTransformer(tableColumn, footerConfigs);
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  isCashflowViewable(cashflow) {
    return cashflow.permissionLevel > 1;
  }

  isCashflowEditable(cashflow) {
    return cashflow.permissionLevel > 2;
  }

  isCashflowDeletable(cashflow): boolean {
    return cashflow.permissionLevel === 4;
  }

  isAddButtonVisible(): boolean {
    const notExitTermsRelated = !this.data?.exitTermsRelated;
    const hasRelevantPermission = this.isValuationCashflows()
      ? this.hasPermission('addPortfolioValuation')
      : this.hasPermission('addFundCashflow');
    const isFeatureToggleVisibility = this.getFeatureToggleVisibility();
    return notExitTermsRelated && hasRelevantPermission && isFeatureToggleVisibility;
  }

  getFeatureToggleVisibility(): boolean {
    if (this.isValuationCashflows()) {
      return this.data.isGlobal
        ? this.featureToggleService.isVisible('COMPONENT_NAME.ADD_VALUATION_GLOBAL')
        : this.featureToggleService.isVisible('COMPONENT_NAME.ADD_VALUATION');
    }
    return this.data.isGlobal
      ? this.featureToggleService.isVisible('COMPONENT_NAME.ADD_FUND_CASHFLOW_GLOBAL')
      : this.featureToggleService.isVisible('COMPONENT_NAME.ADD_FUND_CASHFLOW');
  }

  getAddButtonLabel(): string {
    if (this.isValuationCashflows()) {
      return this.data.isGlobal
        ? this.translateService.instant('COMPONENT_NAME.ADD_VALUATION_GLOBAL')
        : this.translateService.instant('COMPONENT_NAME.ADD_VALUATION');
    }
    return this.data.isGlobal
      ? this.translateService.instant('COMPONENT_NAME.ADD_FUND_CASHFLOW_GLOBAL')
      : this.translateService.instant('COMPONENT_NAME.ADD_FUND_CASHFLOW');
  }

  reloadTable() {
    this.tableDirective.reloadTable();
  }

  onFilterClick() {
    this.updateTableColumnVisibility();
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
    this.analyseCashflowUsingAi();
  }

  analyseCashflowUsingAi(): void {
    this.cashflowsService.getCashflowAnalysis(this.data.id, this.data.fund.id).subscribe(
      async (res: AiInsightDTO) => {
        const fixedCharsesult = this.fixParagraphWrongChars(res.analysisContent);
        const highlightedResult = this.highlightKeywords(fixedCharsesult);
        const rawHtml = await marked(highlightedResult);
        this.cashflowAiAnalysis = this.sanitizer.bypassSecurityTrustHtml(rawHtml);
        this.isGptLoading = false;
      },
      (error: HttpErrorResponse) => {
        this.showErrorWithNotification(error);
        this.isGptLoading = false;
        this.cashflowAiAnalysis = null;
      },
    );
  }

  private showErrorWithNotification(error: HttpErrorResponse) {
    console.error('Error fetching cashflow analysis', error?.error);
    let errorMessage = 'Could not generate insight! Please try again later';
    if (error?.error?.status === 503) {
      errorMessage = 'Oops! The AI service is temporarily unavailable. Please try again later.';
    }
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Error,
      errorMessage,
      'Insight Generation Failed',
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

  private updateQTableFilter(filter: CashflowFilter) {
    this.isValuationCashflows() && filter.transactionNature.length == 0
      ? (filter.transactionNature = [...this.cashflowsParameters.investmentCashflowTypes])
      : noop();
    if (filter.instrumentType != null) {
      filter.instrumentType = filter.instrumentType.map((type) => type.value);
    }
    if (filter.investmentScope != null) {
      filter.investmentScope = filter.investmentScope.map((scope) => scope.value);
    }
    this.cashflowsService.filter.next(filter);
  }

  private cleanForm() {
    this.filterForm = this.fb.group({
      companies: [[]],
      endDate: [],
      fund: [[]],
      subFund: [[]],
      startDate: [],
      transactionNature: [[]],
      lastValuation: [false],
      valuationOnly: [this.isValuationCashflows()],
      includeValuation: [false],
      visibilityConfig: null,
      instrumentType: [[]],
      instruments: [[]],
      investmentScope: [[]],
    });
    if (this.data.fundRelated) this.filterForm.patchValue({ fund: [this.data.fund] });
    if (this.data.dealRelated) {
      let funds = [this.data.fund];
      if (this.data.cofunds != null) {
        funds.push(...this.data.cofunds);
      }
      this.filterForm.patchValue({ fund: funds, companies: [this.data.company] });
    }
    if (!this.isValuationCashflows())
      this.cashflowsParameters.investmentCashflowTypes = this.cashflowsParameters.investmentCashflowTypes.filter(
        (invType) => invType['type'] != 'VALUATION',
      );
  }

  updateTableColumnVisibility() {
    let config = this.filterForm.value.visibilityConfig;
    config = this.visibilityConfigs.find((visibilityConfig) => visibilityConfig.id == config?.id);
    if (config != null) {
      this.tableColumnVisibilityModifier.applyVisibilityConfig(this.tableDirective, config);
    } else {
      this.tableColumnVisibilityModifier.resetVisibilityConfig(this.tableDirective);
    }
  }

  getInstrumentsList() {
    if (this.data?.company?.id != null) this.instrumentService.companyId = this.data?.company.id;
    else this.instrumentService.companyId = null;
    this.instrumentService.getInstrumentPage(new PageQuery(1, 99999, 0)).subscribe((res) => {
      this.instrumentsList = res.results;
    });
  }
  setInstrumentTypes() {
    let translationData = this.translate.instant('INSTRUMENT');
    this.instrumentTypes = [
      {
        value: InstrumentTypeEnum.ACTION,
        label: translationData.TYPE.ACTION,
      },
      {
        value: InstrumentTypeEnum.BOND,
        label: translationData.TYPE.BOND,
      },
      {
        value: InstrumentTypeEnum.LOAN,
        label: translationData.TYPE.LOAN,
      },
      {
        value: InstrumentTypeEnum.OBLIGATION,
        label: translationData.TYPE.OBLIGATION,
      },
      {
        value: InstrumentTypeEnum.GRANT,
        label: translationData.TYPE.GRANT,
      },
      {
        value: InstrumentTypeEnum.INVEST_VEHICLE_ACTION,
        label: translationData.TYPE.INVEST_VEHICLE_ACTION,
      },
      {
        value: InstrumentTypeEnum.OFF_BALANCE_SHEET,
        label: translationData.TYPE.OFF_BALANCE_SHEET,
      },
    ];
  }

  getFieldNameFromLabel(label: string): string {
    if (!label) return '';

    return label
      .trim()
      .toLowerCase()
      .split(/\s+/)
      .map((word, index) => (index === 0 ? word : word.charAt(0).toUpperCase() + word.slice(1)))
      .join('');
  }
  getTemplateNameFromLabel(label: string, entityType?: 'COMPANY' | 'FUND' | 'INSTRUMENT'): string {
    let templateName = this.getFieldNameFromLabel(label);
    switch (entityType) {
      case 'COMPANY':
        return `${templateName}Cc`;
      case 'FUND':
        return `${templateName}Fc`;
      case 'INSTRUMENT':
        return `${templateName}Ic`;
      default:
        return templateName;
    }
  }

  showDocumentsList(data?) {
    this.windowService
      .openWindowDeprecated(
        DocumentsListComponent,
        { viewMode: true, documents: data },
        this.windowConfigService.createConfig(GLOBAL_DOCUMENTS_CONFIG, ' Documents List'),
      )
      .then((documentsList) => {});
  }

  getTransformedValue(sumsMap: Map<string, number>, key: string, transformer?: PipeTransform): string {
    if (sumsMap.has(key) && !isNil(sumsMap.get(key))) {
      return transformer ? transformer.transform(sumsMap.get(key)) : sumsMap.get(key);
    }
    return '';
  }

  snakeToTitleCase(value: string): string {
    if (value == null || value == '') {
      return '';
    }
    return value
      .toLowerCase()
      .split('_')
      .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
      .join(' ');
  }
  getSector(company: any) {
    let sector;
    let companyGroupIndustry = company.companyGroupIndustry;
    let predominantSecondarySectorId = company.predominantSecondarySectorId;

    if (companyGroupIndustry?.length == 1) {
      sector = companyGroupIndustry[0].name;
    } else if (predominantSecondarySectorId != null) {
      let predominantSectorList = companyGroupIndustry.filter((industry) => {
        return industry.id == predominantSecondarySectorId;
      });
      if (predominantSectorList?.length > 0) {
        sector = predominantSectorList[0].name;
      }
    } else {
      sector = '';
    }
    return sector;
  }

  async getSubFundList() {
    try {
      let res = await firstValueFrom(this.fundLiberationService.getSubFundsList());
      this.subFundList = res.map((subFund) => ({
        ...subFund,
        displayedValue: `${subFund.fund.name}-${String(subFund.releaseYear)}`,
      }));
      if (this.data.dealRelated && !isNil(this.data.fund)) {
        this.subFundList = this.subFundList.filter((subFund) => subFund.fund.name == this.data.fund.name);
      }
      console.log(this.subFundList);
    } catch (error) {
      console.error('error when loading SubFundList', error);
    }
  }
}
