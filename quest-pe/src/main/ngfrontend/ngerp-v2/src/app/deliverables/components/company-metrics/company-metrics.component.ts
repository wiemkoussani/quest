import {
  Component,
  ElementRef,
  EventEmitter,
  HostListener,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
  AfterViewInit,
} from '@angular/core';
import { from, noop, Observable, of, throwError } from 'rxjs';
import { catchError, switchMap, tap } from 'rxjs/operators';
import { MetricInstanceService } from '../../services/metric-instance.service';
import { isNil, isUndefined } from 'lodash';
import { MetricValue } from '../../models/metric-value';
import { DomHandler } from 'primeng/dom';
import { SelectItem, TreeNode } from 'primeng/api';
import { MetricsTypeEnum } from '../../models/Enumerations/metric.type.enum';
import { MetricTemplateInstance } from '../../models/MetricTemplateInstance';
import {
  ConfirmationDialogService,
  DynamicWindowComponent,
  INTRO_CONFIG_PIPELINE,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { AddMetricTemplateInstanceComponent } from '../add-metric-template-instance/add-metric-template-instance.component';
import { TemplateService } from '../../services/template.service';
import { MetricPeriodAddComponent } from '../metric-period-add/metric-period-add.component';
import { AuditComponent, LARGE, MEDIUM, NumberFormatPipe } from 'utils-lib';
import { MetricConfigAddComponent } from '../metric-config-add/metric-config-add.component';
import { MetricConfiguration } from '../../models/metric-configuration';
import { MetricFilterParams } from '../../models/metric-filter-params';
import { MetricFilter } from '../../models/metric-filter';
import { OverlayPanel } from 'primeng/overlaypanel';
import { Table } from 'primeng/table';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { MetricTemplateInstanceListComponent } from '../metric-template-instance-list/metric-template-instance-list.component';
import { FormBuilderService } from '../../services/form-builder.service';
import { RootElementService } from '../../services/template/containersElement/root-element.service';
import { MetricIdentifiers } from '../../models/metric-identifiers';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { ScenarioPeriod } from '../../models/scenario-period';
import { NotificationStatusEnum, Parameter } from 'models-lib';
import { Template } from '../../models/template';
import { MetricExcelLikeUtilsService } from '../../services/metric-excel-like-utils.service';
import { NAVIGATION_DIRECTION } from '../../models/Enumerations/navigation-direction.enum';
import { MetricMapReadAtPipe } from '../../pipes/metric-map-read-at.pipe';
import { MetricReviewsService } from '../../services/metric-reviews.service';
import { DatePipe } from '@angular/common';
import { ExcelLikeTableComponent } from '../excel-like-table/excel-like-table.component';
import { MetricService } from '../../services/metric-service.service';
import { AddTemplateGroupComponent } from '../add-template-group/add-template-group.component';
import { CATALOG_CONFIG } from '../../config/catalog-config';
import { CatalogListComponent } from '../catalog/catalog-list/catalog-list.component';
import { FormElementSchema, FormSchema } from '../../models/form-schema';
import { AddFromCalculatedMetricComponent } from '../templates/template-builder/add-from-calculated-metric/add-from-calculated-metric.component';
import { CompanyMetricResponsibleComponent } from '../company-metric-responsible/company-metric-responsible.component';
import { ReviewDetailsComponent } from '../review-details/review-details.component';
import { FullScreenUtilsService } from '../../../utils/services/full-screen-utils.service';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { CURRENCIES } from '../../../portfolio-company/portfolio-company.config';
import { DealMetricInfo } from '../../../pipeline/models/DealMetricInfo';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import * as Highcharts from 'highcharts';
import { marked } from 'marked';
import { DomSanitizer } from '@angular/platform-browser';
import { AiInsightDTO } from '../../../ia-chat/models/AiInsightDTO';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-company-metrics',
  templateUrl: './company-metrics.component.html',
  styleUrls: ['./company-metrics.component.css'],
})
export class CompanyMetricsComponent extends AuditComponent implements OnInit, AfterViewInit {
  lastScrollEvent: any;
  @Input() indicatorDisplay = false;
  @Input() data;
  @ViewChild('templateSchemaViewContainerRef', {
    read: ViewContainerRef,
    static: true,
  })
  templateSchemaViewContainerRef: ViewContainerRef;
  @ViewChild('addId', { read: ViewContainerRef, static: true }) addId: ViewContainerRef;
  @ViewChild('MetricsTable', { static: true }) table: Table;
  @ViewChild('op', { static: true }) op: OverlayPanel;
  @ViewChild('container', { read: ViewContainerRef, static: false }) container: ViewContainerRef;
  selectedCategory: any = null;
  selectedDropDownCategory: any = { label: 'All', value: null };
  categoriesList: SelectItem[] = [this.selectedDropDownCategory];
  items = [];
  importExportItems = [];
  reviewItems = [];
  filter: MetricFilter;
  isFilterOpened: boolean = false;
  totalRecords: number;
  companies: string;
  uploadOn: boolean = false;
  isHiddenIdentifierForCompanyPortal: boolean = true;
  isHiddenIdentifierForInvestorPortal: boolean = true;
  randomId: string;
  headers: any[] = [{}];
  metrics: any[] = [];
  metricsMap: Map<string, MetricValue[]> = new Map();
  disabledIdentifiers: Map<string, string[]> = new Map();
  suggestions: any[];
  units: any[];
  currencies: any[];
  params: MetricFilterParams;
  emptyTable: Boolean = true;
  ID: string;
  excelMode: Boolean = true;
  atEntryMetrics: boolean = false;
  listIdentifiers: string[] = [];
  invalidForexRatePeriods: string[] = [];
  identifierRateMap: Map<string, String> = new Map();
  scenarioPeriod: ScenarioPeriod = new ScenarioPeriod();
  associatedPeriod: string[] = [];
  associatedScenario: Parameter[] = [];
  defaultPeriod = false;
  defaultScenario = false;
  previousIdentifier: ScenarioPeriod;
  displayFilterAtEntry: boolean = false;
  definitions: any[];
  definition: any;
  metricDefinition: String;
  filterForm: FormGroup = this.formBuilder.group({
    templates: [[]],
    scenarios: [[]],
    years: [[]],
    periodicity: [[]],
    entreeDate: null,
    unselectedMetrics: [[]],
    unselectedGroups: [[]],
  });
  leftButtonVisible: boolean = false;
  rightButtonVisible: boolean = true;
  previousFilterState: Map<string, any[]> = new Map<string, any[]>([
    ['templates', []],
    ['scenarios', []],
    ['years', []],
    ['periodicity', []],
  ]);
  metricsHasCrossFormula: MetricValue[] = [];
  existedTemplates: any[] = [];
  parsedResultAtEntry = false;
  allInvalidCells: string[] = [];
  selectedTemplate: any;
  selectedScenarios: any;
  selectedYears: any;
  selectedPeriodicity: any;
  NAVIGATION_DIRECTION = NAVIGATION_DIRECTION;
  submitted: boolean = false;
  newIdentifierDate: Date = new Date();
  formulaOverlayTimeout = null;
  isExcelLikeLoading: boolean = false;
  formulaOverlayInfo: {
    crossFormulaDependenciesInfo: {
      metric: string;
      operation: string;
      periodIdentifiers: string[];
      template: string;
    }[];
    mutated: boolean;
    metric: MetricValue;
  } = {
    crossFormulaDependenciesInfo: [],
    mutated: null,
    metric: null,
  };
  selectedEntreeDate: any;
  isInitEntreeDates: boolean = true;
  hasUpdateAccess: boolean = true;
  cols: any[] = [];
  hasSpecificMetrics: boolean = false;
  isAddMetricFormVisible: boolean = false;
  metricParameters: any = { reportingFormat: [] };
  reportingFormatMap: Map<string, string> = new Map();
  @ViewChild('templateRefSpecificMetricName', { static: false }) specificMetricNameInput: ElementRef<HTMLInputElement>;
  moreOptionsIdentifier: any = null;
  atEntry: string;
  atExit: string;
  specificMetricFormat: { value: string }[] = [];
  allCellsAreNotFocus: boolean = true;
  uploadReviewOn: boolean = false;
  isFullScreen: boolean = false;
  label: string;
  translateData: any;
  details: any;
  yesOrNoOptions = [
    { label: 'Yes', value: 'yes' },
    { label: 'No', value: 'no' },
    { label: 'N.A.', value: null },
  ];
  previousVal: any;
  reset = false;
  currencyTypes: SelectItem[] = [
    { label: 'Fund Ccy', value: 'fcy' },
    { label: 'Local Ccy', value: 'lcy' },
  ];
  selectedCurrency: string;
  isCurrencySelectEnabled: boolean = false;
  currencySelectTooltip: string = 'Disabled';
  dealMetricInfo: DealMetricInfo = new DealMetricInfo();
  currencyName: string;

  Highcharts: typeof Highcharts = Highcharts;
  chartConstructor: string = 'chart';
  lineChartOptions = {
    chart: {
      height: 200,
      width: 700,
    },
    title: {
      text: null,
    },
    yAxis: {
      title: {
        text: null,
      },
    },
    xAxis: {
      accessibility: {
        rangeDescription: 'Range: 2010 to 2022',
      },
      allowDecimals: false,
    },
    tooltip: {
      pointFormat: '{series.name}: <b>{point.y}</b>',
    },
    legend: {
      itemWidth: 150,
      layout: 'horizontal',
      maxHeight: 40,
      Width: 700,
      align: 'center',
      verticalAlign: 'bottom',
      y: 20,
      navigation: {
        activeColor: '#3E576F',
        animation: true,
        arrowSize: 12,
        inactiveColor: '#CCC',
        style: {
          fontWeight: 'bold',
          color: '#333',
          fontSize: '12px',
        },
      },
      itemStyle: {
        color: '#000000',
        fontWeight: 'bold',
        textOverflow: 'ellipsis',
        maxWidth: '100px',
      },
    },
    plotOptions: {
      series: {
        label: {
          connectorAllowed: false,
        },
        pointStart: 2010,
      },
    },
    series: [],
    responsive: {
      rules: [
        {
          condition: {
            maxWidth: 500,
          },
          chartOptions: {
            legend: {
              layout: 'horizontal',
              align: 'center',
              verticalAlign: 'bottom',
            },
          },
        },
      ],
    },
  };
  isLoaded: boolean = false;
  categoriesTree: any = [
    {
      label: 'All',
      children: [],
    },
  ];
  selectedMetricValue: any[] = [];
  colors: string[] = [
    '#4899c7',
    '#5a6f5e',
    '#7192ab',
    '#424146',
    '#7f8b4b',
    '#8a8f92',
    '#ebcd91',
    '#de9c2b',
    '#b13363',
    '#5cbdaa',
    '#bfe287',
    '#52b6c4',
    '#85a1ee',
    '#d3cec8',
    '#beac9e',
  ];
  currentColorIndex: number = 0;
  metricsData: any;
  @Output() viewInitialized = new EventEmitter<void>();
  loadedMetricsByCompany: any;
  metricsAnalysis: any = null;
  isLoading: boolean = false;
  isEntreeDateCalendarInputHidden: boolean = true;
  rowGroupMetadata: any;
  expandedRows: any = {};
  loading: boolean = true;
  virtualMetrics: any[] = [];
  frozenCols: any[] = [];
  specificMetricForm: any = { name: null, reportingFormat: null };
  @ViewChild('addSpecificBtnRef1', { static: false }) addSpecificBtnRef1: any;
  @ViewChild('addSpecificBtnRef2', { static: false }) addSpecificBtnRef2: any;
  pTableScrollHeight: string = '350px';
  protected readonly noop = noop;
  protected readonly CURRENCIES = CURRENCIES;

  constructor(
    private translateService: TranslateService,
    private metricInstanceService: MetricInstanceService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private permissionService: PermissionService,
    private confirmationDialogService: ConfirmationDialogService,
    private templateService: TemplateService,
    private formBuilderService: FormBuilderService,
    private containerService: RootElementService,
    private moduleLoadService: ModuleLoadService,
    private globalMessageService: GlobalMessageService,
    private formBuilder: UntypedFormBuilder,
    private domHandler: DomHandler,
    public utils: MetricExcelLikeUtilsService,
    private metricMapReadAtPipe: MetricMapReadAtPipe,
    private metricReviewsService: MetricReviewsService,
    private datePipe: DatePipe,
    private numberFormatPipe: NumberFormatPipe,
    private metricService: MetricService,
    private fullScreenService: FullScreenUtilsService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sanitizer: DomSanitizer,
  ) {
    super(sharedService);
    this.params = new MetricFilterParams();
    this.filter = new MetricFilter();
    this.ID = MetricExcelLikeUtilsService.generateID();
    this.importExportItems = this.getImportExportItems();
    this.reviewItems = this.getReviewsItems();
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateData = res;
    });
    this.translateService.get('METRICS').subscribe((res) => {
      this.metricsData = res;
    });
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }

  private static parenthesizeToMinusFormat(entriesMap: Map<number, any[]>) {
    entriesMap.forEach((values, key) => {
      values.map((value) => {
        if (value.value.includes('(')) {
          value.value = value.value.replace('(', '-');
          value.value = value.value.replace(')', '');
        }
      });
    });
  }

  private static commaToDotFormat(entriesMap: Map<number, any[]>) {
    entriesMap.forEach((values, key) => {
      values.map((value) => {
        value.value = value.value.replace(',', '.');
      });
    });
  }

  @HostListener('document:keydown.escape', ['$event']) onKeydownHandler(event: KeyboardEvent) {
    if (this.isFullScreen) {
      this.fullScreen();
    }
  }

  async ngOnInit() {
    this.initButtons();
    this.isExcelLikeLoading = true;
    if (!this.data.isGlobal) {
      this.isFilterOpened = false;
    }
    await this.getDealMetricInfo();
    await this.loadViewParams();
    await this.manageFilterInit();
    this.getCCYButtonsStatusAndCurrencyName();
    this.initializeReportingFormatMap();
    this.metricService.getMetricParameters().subscribe((res) => {
      this.metricParameters.levels = res.levels;
      this.metricParameters.quantityTypes = res.quantityTypes;
      this.metricParameters.reportingFormat = this.constructObj(res.reportingFormat);
      this.specificMetricFormat = this.constructObj(['DECIMAL']);
      this.specificMetricForm.reportingFormat = this.metricParameters.reportingFormat.find(
        (value) => value.value == 'Decimal',
      );
    });
    this.translateService.get('METRICS').subscribe((translation) => {
      this.label =
        this.selectedCategory == null ? translation.ADD_METRIC : `${translation.ADD} ${this.selectedCategory}`;
    });
    //REMOVED FOR SERVICE DUPLICATION
    // this.changeMetricCategory();
    await this.loadCategoriesTreeSelect();
    this.SetIndicatorsMAp();
  }

  ngAfterViewInit() {
    super.ngAfterViewInit();
    this.viewInitialized.emit();
  }

  initializeReportingFormatMap() {
    this.reportingFormatMap.set('DATE', 'Date');
    this.reportingFormatMap.set('DECIMAL', 'Decimal');
    this.reportingFormatMap.set('AMOUT_WITH_CURRENCY', 'Amount with currency');
    this.reportingFormatMap.set('NUMBER_WITH_UNIT', 'Number with unit');
    this.reportingFormatMap.set('SELECTION', 'Selection');
    this.reportingFormatMap.set('TEXT', 'Text');
    this.reportingFormatMap.set('YES_NO', 'Yes/No');
    this.reportingFormatMap.set('Date', 'DATE');
    this.reportingFormatMap.set('Decimal', 'DECIMAL');
    this.reportingFormatMap.set('Amount with currency', 'AMOUT_WITH_CURRENCY');
    this.reportingFormatMap.set('Number with unit', 'NUMBER_WITH_UNIT');
    this.reportingFormatMap.set('Selection', 'SELECTION');
    this.reportingFormatMap.set('Text', 'TEXT');
    this.reportingFormatMap.set('Yes/No', 'YES_NO');
  }

  constructObj(formats: string[]) {
    const obj: { value: string }[] = [];
    formats.map((format) => {
      obj.push({ value: this.reportingFormatMap.get(format) });
    });
    return obj;
  }

  public onClosingDateLockClick() {
    this.dealMetricInfo.companyClosingDateDisabled = !this.dealMetricInfo.companyClosingDateDisabled;
    this.metricInstanceService
      .saveCompanyClosingDate(this.data.company.id, null, this.dealMetricInfo.companyClosingDateDisabled)
      .subscribe((res) => {
        this.dealMetricInfo.companyClosingDateDisabled = res.closingDateDisabled;
      });
  }

  public updateCompanyClosingDate() {
    this.metricInstanceService
      .saveCompanyClosingDate(
        this.data.company.id,
        this.dealMetricInfo.companyClosingDate,
        this.dealMetricInfo.companyClosingDateDisabled,
      )
      .subscribe((res) => {
        this.dealMetricInfo.companyClosingDate = new Date(res.closingDate);
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Closing Date saved.',
          'Success',
        );
        this.loadMetricsByCompany().subscribe(
          () => {},
          () => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Something went wrong error',
              'Something went wrong error',
            );
            this.isExcelLikeLoading = false;
          },
          () => {
            this.isExcelLikeLoading = false;
          },
        );
      });
  }

  loadMetricsByCompany(reviewUpdate: boolean = false): Observable<any> {
    this.params.dealMetricInfo = this.dealMetricInfo;
    const getMetricsFunction: Observable<any> = this.data.isGlobal
      ? this.metricInstanceService.getMetricsByCompany(this.data.company.id, this.selectedCategory, this.params)
      : this.metricInstanceService.getEntryMetricsByCompany(this.data.company.id, this.selectedCategory);
    return getMetricsFunction.pipe(
      tap((res) => {
        this.loadedMetricsByCompany = res;
        if (this.isInitEntreeDates || reviewUpdate) {
          this.initEntreeDates(res);
        }

        const excelLikeData = res.excelLikeData;
        this.hasSpecificMetrics = res.hasSpecificMetrics;
        this.atEntry = res.atEntryIdentifier;
        this.atExit = res.atExitIdentifier;
        this.headers = [];
        this.metrics = [];
        this.listIdentifiers = [];
        this.invalidForexRatePeriods = res.invalidForexRatePeriods;
        this.identifierRateMap = new Map(Object.entries(res.identifierRateMap || {}));
        this.metricsMap.clear();
        if (excelLikeData != null) {
          Object.keys(excelLikeData).forEach((key) => {
            !this.data.isGlobal ? this.getAllExistedTemplates(excelLikeData[key]) : noop();
            this.metricsMap.set(key, excelLikeData[key]);
            this.listIdentifiers.push(key);
          });
        }
        this.createTableSchema(res.emptyGroups, res.sortedIdentifiers);
        this.formatFields();
        this.emptyTable = this.metrics.length == 0;
        this.emptyTable ? (this.headers = []) : noop();
        this.virtualMetrics = Array.from({ length: this.metrics.length });
        this.disabledIdentifiers = new Map<string, string[]>(Object.entries(res.disabledIdentifiers));
      }),
    );
  }

  async extractFilterParamsByRules() {
    if (!isNil(this.data.company)) {
      await this.getFilterParameters().toPromise();
      this.metricInstanceService.filter.next(this.filter);
      if (this.params.templates.length > 0) {
      }
      await this.getMetricRule(this.data.company.id)
        .toPromise()
        .then(async () => {
          this.setAssociatePeriod();
          if (!this.data.isGlobal && !this.parsedResultAtEntry) {
            await this.createAllNonExistedMetricsAtEntry();
          }
        });
    }
  }

  getFilterParameters() {
    let rootObs: Observable<any> = this.data.isGlobal
      ? this.metricInstanceService.getMetricParams(this.data.company.id, this.selectedCategory)
      : this.metricInstanceService.getEntryMetricParams(this.data.company.id);
    return rootObs.pipe(
      tap((res) => {
        this.params = new MetricFilterParams();
        this.params.templates = [...res.templates];
        this.params.scenarios = [...res.scenario];
        res.templates.map((template) => {
          this.params.templateItems.push({ label: template.name, value: template });
        });
        res.scenario.map((scenario) => {
          this.params.scenarioItems.push({ label: scenario.value, value: scenario });
        });
        this.params.templatesDetails = res.templatesVerbose;
      }),
    );
  }

  formatFields() {
    this.metricsMap.forEach((metrics) => {
      metrics
        .filter((metric) => metric.format == MetricsTypeEnum.DATE && !isNil(metric.value))
        .map((metric) => (metric.value = new Date(metric.value)));
    });
  }

  addMetric() {
    let metric: MetricTemplateInstance = new MetricTemplateInstance();
    metric.company = this.data.company;
    let data = {
      metric,
      company: null,
      context: 'EDIT',
      relatedRule: this.data.relatedRule,
      forcedVisibility: this.data.forcedVisibility,
      category: this.selectedCategory,
      companyId: this.data.company.id,
    };
    let title: string;
    this.translateService.get('COMPONENT_NAME').subscribe((translation) => {
      title = translation.ADD_NEW_METRIC;
    });
    this.windowService
      .openWindowDeprecated(
        AddMetricTemplateInstanceComponent,
        data,
        this.windowConfigService.createConfig(MEDIUM, title),
      )
      .then((window: DynamicWindowComponent) => {
        window.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Metric saved',
            'Success',
          );
          if (this.container.length == 0) {
            this.loadMetricsByCompany().subscribe(
              () => {},
              () => {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Error,
                  'Something went wrong error',
                  'Something went wrong error',
                );
              },
              () => {
                this.isExcelLikeLoading = false;
              },
            );
          } else {
            this.insertMetricInstanceListComponent(this.selectedCategory);
          }
        });
      });
  }

  changeMetricCategory() {
    this.filter = new MetricFilter();
    this.selectedTemplate = [];
    this.isInitEntreeDates = true;
    this.isExcelLikeLoading = true;
    this.metrics = [];
    this.selectedCategory =
      this.selectedDropDownCategory == null
        ? null
        : this.selectedDropDownCategory.value?.value || this.selectedDropDownCategory.value;
    this.extractFilterParamsByRules().then(() => {
      // this.filterForm.controls['templates'].patchValue([]);
      // this.filterForm.controls['scenarios'].patchValue([]);
      // this.filterForm.controls['years'].patchValue([]);
      // this.filterForm.controls['periodicity'].patchValue([]);
      this.setPreviousFilterState();
      if (this.excelMode) {
        this.loadMetricsByCompany().subscribe(
          () => {},
          () => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Something went wrong error',
              'Something went wrong error',
            );
          },
          () => {
            this.isExcelLikeLoading = false;
          },
        );
      } else {
        this.insertMetricInstanceListComponent(this.selectedCategory);
        this.isExcelLikeLoading = false;
      }
    });
  }

  showUploadSection() {
    this.uploadOn = !this.uploadOn;
  }

  showUploadReviewSection() {
    this.uploadReviewOn = !this.uploadReviewOn;
  }

  createTableSchema(emptyGroups: any[], sortedIdentifiers: string[]) {
    let index: number = 0;
    this.headers = sortedIdentifiers;
    let metricsByTemplate: Map<string, string[]> = new Map();
    let groupsByTemplate: Map<string, string[]> = new Map();
    this.metricsMap.forEach((value, key) => {
      value.map((metric) => {
        !metricsByTemplate.has(metric.template) ? metricsByTemplate.set(metric.template, []) : noop();
        !groupsByTemplate.has(metric.template) ? groupsByTemplate.set(metric.template, []) : noop();
        if (!groupsByTemplate.get(metric.template).includes(metric.group)) {
          let rowGroupObj: any = { groupIndicator: metric.group };
          this.metrics.push(rowGroupObj);
          groupsByTemplate.get(metric.template).push(metric.group);
        }
        if (!metricsByTemplate.get(metric.template).includes(metric.label)) {
          let rowObj: any = {
            template: metric.template,
            category: metric.category,
            metric: metric.label,
            duplicate: false,
            dataId: metric.templateDataId,
            period: key,
            hasFormula: metric.hasFormula,
            group: metric.group,
            key: metric.key,
            definitions: metric.definitions,
            required: metric.required,
            format: metric.format,
            mutable: metric.mutable,
            withUnit: metric.withUnit,
          };
          this.metrics.push(rowObj);
          metricsByTemplate.get(metric.template).push(metric.label);
          metric.index = index; //
          index++; //
        } else {
          if (
            this.metrics.some(
              (row) => row.template == metric.template && row.metric == metric.label && row.period == key,
            )
          ) {
            this.metrics
              .filter((row) => row.template == metric.template && row.metric == metric.label && row.period == key)
              .map((metric) => (metric.duplicate = true));
            let rowObj: any = {
              template: metric.template,
              category: metric.category,
              metric: metric.label,
              duplicate: true,
              dataId: metric.templateDataId,
              period: key,
              hasFormula: metric.hasFormula,
              group: metric.group,
              key: metric.key,
              definitions: metric.definitions,
              required: metric.required,
              format: metric.format,
              mutable: metric.mutable,
              withUnit: metric.withUnit,
            };
            this.metrics.push(rowObj);
          }
        }
      });
    });
    this.updateRowGroupMetaData();
    this.metrics = this.addMetricGroupAsRow(this.metrics);
    this.metrics = this.addEmptyGroups(this.metrics, emptyGroups);
    const categoryIsNotAll = this.selectedCategory != 'null' && this.selectedCategory != null;
    if (categoryIsNotAll) {
      const thereIsNoSpecificMetricInSelectedCategory = this.params.templates.every(
        (value) => !value.name.includes('Specific To'),
      );
      if (thereIsNoSpecificMetricInSelectedCategory) {
        this.metrics.push({
          isButton: true,
          label: `Add Specific To ${this.data.company.shortName} - ${this.selectedCategory}`,
        });
      } else {
        const groupIndex = this.getGroupIndicatorIndexOfTheSpecificMetric();
        let nextGroupIndex = -1;
        if (groupIndex != -1) {
          for (let i = groupIndex + 1; i < this.metrics.length; i++) {
            if (this.metrics[i].groupIndicator != undefined) {
              nextGroupIndex = i;
              break;
            }
          }
          if (nextGroupIndex != -1) {
            // In case the specific group is in the middle, we add the button just before the next group
            this.metrics.splice(nextGroupIndex - 1, 0, {
              isButton: true,
              label: `Add Specific To ${this.data.company.shortName} - ${this.selectedCategory}`,
            });
          } else {
            this.metrics.push({
              isButton: true,
              label: `Add Specific To ${this.data.company.shortName} - ${this.selectedCategory}`,
            });
          }
        }
      }
    }
    this.loadDataOnScroll(this.lastScrollEvent);
    this.cols = this.headers.map((value) => {
      return { field: value, header: value };
    });
    this.cols.splice(0, 0, { field: 'metrics', header: '' });
    this.cols.splice(this.cols.length, 0, { field: 'new', header: '' });
    this.frozenCols.push(this.cols[0]);
  }

  getNgModel(rowData, header) {
    return this.metricMapReadAtPipe.transform(this.metricsMap, rowData, header);
  }

  getDateFromFirstMetric(header) {
    if (this.metricsMap.get(header) != undefined) {
      let res = '';
      if (this.metricsMap.get(header)[0].reviewId != null) {
        res += 'Review ';
      }
      res += this.datePipe.transform(this.metricsMap.get(header)[0].date, 'dd/MM/yyyy');
      return res;
    }
    return null;
  }

  checkForexRateInfoValidityForMetric(header): boolean {
    return this.invalidForexRatePeriods.includes(header);
  }

  getRelatedIdentifierRate(header): any {
    let correspondingIdentifier = this.identifierRateMap.get(header);
    if (!isNil(correspondingIdentifier)) {
      return {
        value: correspondingIdentifier,
        icon: 'pi pi-info-circle',
        tooltip: `${this.details.CURRENT_RATE_DATE}: ${this.reformatDatePattern(correspondingIdentifier)}`,
        severity: 'info',
      };
    }
    return {
      value: 'N/A',
      icon: 'pi pi-exclamation-triangle',
      tooltip: this.details.FOREX_ALERT_MESSAGE,
      severity: 'warn',
    };
  }

  reformatDatePattern(dateStr: String): String {
    return dateStr.replace(/^(\d{4})-(\d{2})-(\d{2})$/, '$3/$2/$1');
  }

  hasMetricTemplateData(header) {
    return (
      this.metricsMap.get(header.header).length != 0 && this.metricsMap.get(header.header)[0].templateDataId != null
    );
  }

  search(event: any, rowData, header, index) {
    let aux: any[] = this.getNgModel(rowData, header).suggestions.filter((opt) =>
      opt.toLowerCase().includes(event.query.toLowerCase()),
    );
    this.suggestions = [...aux];
  }

  searchUnit(rowData, header, index) {
    this.getNgModel(rowData, header).currencyUnit
      ? (this.suggestions = [...this.currencies])
      : (this.suggestions = [...this.units]);
  }

  updateMetricValue(rowData, header, metricValue) {
    metricValue.companyId = this.data.company.id;
    metricValue.category = this.selectedCategory;
    metricValue.identifier = header;
    if (metricValue.hasFormula) {
      metricValue.mutated = true;
    }
    this.metricInstanceService
      .saveMetricValueWithConversion(metricValue, this.dealMetricInfo)
      .subscribe((templateDataId) => {
        this.metricsMap
          .get(header)
          .filter((metricValue) => metricValue.template == rowData.template)
          .map((metricValue) => (metricValue.templateDataId = templateDataId));
        if (this.allCellsAreNotFocus) {
          this.refresh();
        }
      });
  }

  updateYesNoValue(rowData, header) {
    this.allCellsAreNotFocus = true;
    const metricValue = this.getNgModel(rowData, header);
    this.updateMetricValue(rowData, header, metricValue);
  }

  updateValue(rowData, header) {
    if (this.isDisabledIdentifier(rowData.category, header)) return;
    this.allCellsAreNotFocus = true;
    const metricValue = this.getNgModel(rowData, header);
    if (!metricValue.key.includes('SELECTION') && !metricValue.key.includes('YES_NO')) {
      this.updateMetricValue(rowData, header, metricValue);
    }
    //show alert message if invalid forex rate
    if (
      this.dealMetricInfo?.isFCY &&
      this.invalidForexRatePeriods.includes(metricValue.identifier) &&
      metricValue.format.includes('DECIMAL')
    ) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Please check yur Forex Rate Info',
        'Can not insert value',
      );
    }
  }

  setNgModel(rowData, header, event, save = false) {
    if (this.getNgModel(rowData, header).format == MetricsTypeEnum.YES_NO) {
      this.getNgModel(rowData, header).value = event;
    } else {
      ![MetricsTypeEnum.YES_NO, MetricsTypeEnum.DATE].includes(this.getNgModel(rowData, header).format)
        ? (this.getNgModel(rowData, header).value = event)
        : noop();
      let clone: MetricValue = null;
      if (this.getNgModel(rowData, header).format == MetricsTypeEnum.DATE) {
        clone = Object.assign(new MetricValue(), this.getNgModel(rowData, header));
        clone.value.setHours(23, 0, 0, 0);
        clone.value = JSON.stringify(clone.value).substring(1, JSON.stringify(clone.value).length - 1);
      }
      if (this.getNgModel(rowData, header).format == MetricsTypeEnum.DECIMAL) {
        this.getNgModel(rowData, header).value =
          this.getNgModel(rowData, header).value == null ? null : this.getNgModel(rowData, header).value;
        this.getNgModel(rowData, header).format = MetricsTypeEnum.DECIMAL;
        this.getNgModel(rowData, header).currencyUnit = true;
      }
      if (!isNil(clone)) {
        const old = this.getNgModel(rowData, header);
        Object.assign(old, clone);
      }
      const metricValue = this.getNgModel(rowData, header);
      if (
        metricValue.required &&
        (metricValue.value == null || (metricValue.value == '' && metricValue.key.includes('TEXT')))
      ) {
        this.allInvalidCells.push(rowData.key + header);
      } else {
        this.allInvalidCells = this.allInvalidCells.filter((el) => el != rowData.key + header);
        if (save || metricValue.key.includes('SELECTION')) {
          metricValue.companyId = this.data.company.id;
          metricValue.category = this.selectedCategory;
          metricValue.identifier = header;
          this.metricInstanceService
            .saveMetricValueWithConversion(metricValue, this.dealMetricInfo)
            .subscribe(() => {});
        }
      }
    }
  }

  setNgModelUnit(rowData, header, event) {
    this.getNgModel(rowData, header).unit = event;
    this.metricInstanceService.saveMetricUnit(this.getNgModel(rowData, header)).subscribe();
  }

  clear(rowData, header, index) {
    this.metricInstanceService.saveMetricValue(this.getNgModel(rowData, header)).subscribe();
  }

  addIdentifier() {
    let data: any = {};
    let windowConf = { ...MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.managePeriodIdentifier;
    data.companyId = this.data.company.id;
    data.relatedRule = this.data.relatedRule;
    !this.data.isGlobal ? (data.isEntry = true) : noop();
    data.isGlobal = true;
    data.category = this.selectedCategory;
    data.usedIdentifiers = this.listIdentifiers;
    data.forcedVisibility = this.data.forcedVisibility;
    let dtos: MetricIdentifiers[] = [];
    this.windowService
      .openWindowDeprecated(
        MetricPeriodAddComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Add Period Identifier`),
      )
      .then((window: DynamicWindowComponent) => {
        window.onDataChange.subscribe(async (period) => {
          let periodIdentifier = period[0];
          periodIdentifier.periodType = periodIdentifier.periodType.toUpperCase();
          if (periodIdentifier.periodType == 'HALF YEAR') {
            periodIdentifier.periodType = 'HALF_YEAR';
          }
          if (periodIdentifier.periodOrDate != undefined) {
            periodIdentifier.periodOrDate = periodIdentifier.periodOrDate.toUpperCase();
          }
          this.metricInstanceService
            .addSpreadsheetIdentifier(this.data.company.id, this.selectedCategory, periodIdentifier)
            .subscribe(
              () => {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Success,
                  'Identifier added',
                  'Success',
                );
                periodIdentifier.identifier = '';
                this.loadMetricsByCompany().subscribe(
                  () => {},
                  () => {
                    this.globalMessageService.customNotificationPopupGenerator(
                      NotificationStatusEnum.Error,
                      'Something went wrong error',
                      'Something went wrong error',
                    );
                  },
                  () => {
                    this.isExcelLikeLoading = false;
                  },
                );
                this.resetTableColumns();
              },
              (error) => {
                const errorMessage = error.status == 400 ? 'Identifier already exists' : 'Something went wrong error';
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Error,
                  'errorMessage',
                  'errorMessage',
                );
              },
            );
        });
      });
  }

  openConfigurationWindow() {
    let dtoList: MetricIdentifiers[] = [];
    this.windowService
      .openWindowDeprecated(
        MetricConfigAddComponent,
        {
          companyId: this.data.company.id,
          isGlobal: this.data.isGlobal,
          category: this.selectedCategory,
          usedIdentifiers: this.listIdentifiers,
          isAll: this.selectedCategory,
        },
        this.windowConfigService.createConfig(MEDIUM, `Grid Configuration`),
      )
      .then((window: DynamicWindowComponent) => {
        window.onDataChange.subscribe(
          async (configAndPeriod: { config: MetricConfiguration; periods: ScenarioPeriod[] }) => {
            if (configAndPeriod.periods.length != 0 && this.data.isGlobal) {
              if (
                (this.params.templates.length == 0 || isNil(this.params.templates)) &&
                configAndPeriod.config.templates.length == 0
              ) {
                this.confirmationDialogService.displayAlertModal('Please consider adding templates in configuration');
                return;
              }
              this.filter.templates = configAndPeriod.config.templates;
              const root: Observable<any> = this.metricInstanceService.saveMetricConfiguration(
                this.data.company.id,
                configAndPeriod.config,
              );
              root.subscribe(() => {
                this.isExcelLikeLoading = true;
                this.headers = [];
                this.metrics = [];
                this.metricsMap.clear();
                this.getFilterParameters().subscribe(() => {
                  this.loadMetricsByCompany().subscribe(
                    () => {},
                    () => {
                      this.globalMessageService.customNotificationPopupGenerator(
                        NotificationStatusEnum.Error,
                        'Something went wrong error',
                        'Something went wrong error',
                      );
                    },
                    () => {
                      this.isExcelLikeLoading = false;
                    },
                  );
                });
              });
            } else if (
              configAndPeriod.periods.length == 0 &&
              !this.data.isGlobal &&
              configAndPeriod.config.templates.length != 0
            ) {
              let rootObs: Observable<any> = this.metricInstanceService.saveEntryMetricConfiguration(
                this.data.company.id,
                configAndPeriod.config,
              );
              let periodAtEntry = new ScenarioPeriod();
              periodAtEntry.identifier = 'At Entry';
              periodAtEntry.periodOrDate = 'At Entry';
              let period: any[] = [];
              period.push(periodAtEntry);
              await Promise.all([
                await rootObs
                  .pipe(
                    tap((_) => {
                      this.getFilterParameters().subscribe();
                      this.headers = [];
                      this.metrics = [];
                      this.metricsMap.clear();
                    }),
                  )
                  .toPromise()
                  .then((res) =>
                    this.loadMetricsByCompany().subscribe(
                      () => {},
                      () => {
                        this.globalMessageService.customNotificationPopupGenerator(
                          NotificationStatusEnum.Error,
                          'Something went wrong error',
                          'Something went wrong error',
                        );
                      },
                      () => {
                        this.isExcelLikeLoading = false;
                      },
                    ),
                  ),
                period.map(async (per) => {
                  let dto: MetricIdentifiers = new MetricIdentifiers();
                  dto.identifier = per.identifier;
                  dto.category = this.selectedCategory;
                  dtoList.push(dto);
                  await this.generateTemplateInstancesFromTemplates(per, configAndPeriod.config.templates).then(
                    (instances) => {
                      dto.metricTemplateInstances = [...instances];
                      dtoList.push(dto);
                    },
                  );
                  this.metricInstanceService
                    .saveMetricConfigIdentifiersSet(this.data.company.id, this.selectedCategory, dtoList)
                    .pipe(switchMap((_) => this.loadMetricsByCompany()))
                    .toPromise()
                    .then((res) => (this.displayFilterAtEntry = !(this.emptyTable && !this.data.isGlobal)));
                }),
              ]);
            } else {
              let rootObs: Observable<any> = this.data.isGlobal
                ? this.metricInstanceService.saveMetricConfiguration(this.data.company.id, configAndPeriod.config)
                : this.metricInstanceService.saveEntryMetricConfiguration(this.data.company.id, configAndPeriod.config);
              rootObs
                .pipe(
                  tap((_) => {
                    this.getFilterParameters().subscribe(() => {
                      this.headers = [];
                      this.metrics = [];
                      this.metricsMap.clear();
                      this.filterForm.controls['templates'].patchValue([]);
                      this.filterForm.controls['scenarios'].patchValue([]);
                      this.filterForm.controls['years'].patchValue([]);
                      this.filterForm.controls['periodicity'].patchValue([]);
                      // this.setPreviousFilterState();
                      this.filter = new MetricFilter();
                      this.loadMetricsByCompany().subscribe(
                        () => {},
                        () => {
                          this.globalMessageService.customNotificationPopupGenerator(
                            NotificationStatusEnum.Error,
                            'Something went wrong error',
                            'Something went wrong error',
                          );
                        },
                        () => {
                          this.isExcelLikeLoading = false;
                        },
                      );
                    });
                  }),
                )
                .subscribe();
            }
          },
        );
      });
  }

  async generateTemplateInstancesFromTemplates(period, templates: Template[]): Promise<MetricTemplateInstance[]> {
    let templateInstances: MetricTemplateInstance[] = [];
    await Promise.all(
      templates.map(async (template) => {
        if (
          (this.selectedCategory != null && template.categoryParam.value == this.selectedCategory) ||
          this.selectedCategory == null
        ) {
          let metric: MetricTemplateInstance = new MetricTemplateInstance();
          metric.period.convertTitleCaseToEnum(period);
          metric.company = this.data.company;
          metric.templateDto = template;
          metric.document = null;
          await this.templateService
            .getLastTemplateInstance(template.id)
            .toPromise()
            .then((res: any) => {
              if (!isNil(res)) {
                // let schemaKeyToFormElementMap = this.formBuilderService.renderAll(JSON.parse(res.representation), this.templateSchemaViewContainerRef, this.containerService.getMap());
                metric.templateInstanceId = res.id;
                metric.templateData = '{}';
                metric.category = template.categoryParam.value;
                templateInstances.push(metric);
              }
            });
        }
      }),
    );
    return templateInstances;
  }

  resetFilter() {
    this.filter = new MetricFilter();
    this.metricInstanceService.filter.next(this.filter);
    this.loadMetricsByCompany().subscribe(
      () => {},
      () => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Something went wrong error',
          'Something went wrong error',
        );
      },
      () => {
        this.isExcelLikeLoading = false;
      },
    );
  }

  convertFormToFilter = (formValue: any): Observable<MetricFilter> => {
    this.filter.templates = [...formValue.templates];
    this.filter.scenario = [...formValue.scenarios];
    this.filter.years = [...formValue.years];
    this.filter.unselectedMetrics = [...formValue.unselectedMetrics];
    this.filter.unselectedGroups = [...formValue.unselectedGroups];
    this.filter.periodicity = [...formValue.periodicity];

    // let periods: PeriodTypeEnum[] = [];
    // formValue.periodicity.map(periodObj => {
    //     periods.push(periodObj.value);
    // });
    // this.filter.periodicity = [...periods];
    this.metricInstanceService.filter.next(this.filter);
    return of(null);
  };

  updateRowGroupMetaData() {
    this.metrics = this.metrics.filter((metric) => {
      return metric.groupIndicator == undefined;
    });
    this.rowGroupMetadata = {};
    if (this.metrics) {
      for (let i = 0; i < this.metrics.length; i++) {
        let rowData = this.metrics[i];
        let group = rowData.group;
        if (i == 0) {
          this.rowGroupMetadata[group] = { index: 0, size: 1 };
        } else {
          let previousRowData = this.metrics[i - 1];
          let previousRowGroup = previousRowData.group;
          if (group === previousRowGroup) {
            this.rowGroupMetadata[group].size++;
          } else {
            this.rowGroupMetadata[group] = { index: i, size: 1 };
          }
        }
      }
    }
    this.metrics.forEach((metrics) => {
      this.expandedRows[metrics.group] = 1;
    });
  }

  onTemplateChange(event) {
    this.isInitEntreeDates = true;
    this.params.entreeDates.splice(0, this.params.entreeDates.length);
    this.isExcelLikeLoading = true;
    this.metrics = [];
    if (
      !isNil(this.data.relatedRule) &&
      this.previousFilterState.get('templates').length < this.filterForm.controls['templates'].value.length
    ) {
      event.value.map((template) => {
        this.data.relatedRule
          .filter((rule) => rule.template.id == template.id)
          .map((targetRule) => {
            isNil(
              this.filterForm.controls['periodicity'].value.find(
                (period) => period.value == targetRule.period.toUpperCase().replace(' ', '_'),
              ),
            )
              ? this.filterForm.controls['periodicity'].patchValue([
                  ...this.filterForm.controls['periodicity'].value,
                  this.params.periodicity.find(
                    (option) => option.value == targetRule.period.toUpperCase().replace(' ', '_'),
                  ),
                ])
              : noop();
            isNil(this.filterForm.controls['scenarios'].value.find((scenario) => scenario.id == targetRule.scenario.id))
              ? this.filterForm.controls['scenarios'].patchValue([
                  ...this.filterForm.controls['scenarios'].value,
                  this.params.scenarioItems.find((option) => option.value.id == targetRule.scenario.id).value,
                ])
              : noop();
          });
      });
    }
    this.setPreviousFilterState();
  }

  onScenarioChange(event) {
    if (
      !isNil(this.data.relatedRule) &&
      this.previousFilterState.get('scenarios').length < this.filterForm.controls['scenarios'].value.length
    ) {
      event.value.map((scenario) => {
        this.data.relatedRule
          .filter((rule) => rule.scenario.id == scenario.id)
          .map((targetRule) => {
            isNil(
              this.filterForm.controls['periodicity'].value.find(
                (period) => period.value == targetRule.period.toUpperCase().replace(' ', '_'),
              ),
            )
              ? this.filterForm.controls['periodicity'].patchValue([
                  ...this.filterForm.controls['periodicity'].value,
                  this.params.periodicity.find(
                    (option) => option.value == targetRule.period.toUpperCase().replace(' ', '_'),
                  ),
                ])
              : noop();
            isNil(this.filterForm.controls['templates'].value.find((template) => template.id == targetRule.template.id))
              ? this.filterForm.controls['templates'].patchValue([
                  ...this.filterForm.controls['templates'].value,
                  this.params.templateItems.find((option) => option.value.id == targetRule.template.id).value,
                ])
              : noop();
          });
      });
    }
    this.setPreviousFilterState();
  }

  onItemCancel(item: SelectItem, field: string) {
    let selectedItems: any[] = this.filterForm.controls[field].value;
    if (selectedItems.indexOf(item) != -1) {
      selectedItems.splice(selectedItems.indexOf(item), 1);
    }
    this.filterForm.controls[field].patchValue([...selectedItems]);
  }

  onPeriodicityChange(event) {
    if (
      !isNil(this.data.relatedRule) &&
      this.previousFilterState.get('periodicity').length < this.filterForm.controls['periodicity'].value.length
    ) {
      event.value.map((period) => {
        this.data.relatedRule
          .filter(
            (rule) => rule.period == `${period.value[0]}${period.value.substr(1).toLowerCase().replace('_', ' ')}`,
          )
          .map((targetRule) => {
            let scen = this.filterForm.controls['scenarios'].value.find(
              (scenario) => scenario.id == targetRule.scenario.id,
            );
            isNil(scen) ? delete targetRule.scenario['type'] : noop();
            let per = this.filterForm.controls['templates'].value.find(
              (template) => template.id == targetRule.template.id,
            );
            isNil(per) ? delete targetRule.template.categoryParam : noop();
            isNil(scen)
              ? this.filterForm.controls['scenarios'].patchValue([
                  ...this.filterForm.controls['scenarios'].value,
                  this.params.scenarioItems.find((option) => option.value.id == targetRule.scenario.id).value,
                ])
              : noop();
            isNil(per)
              ? this.filterForm.controls['templates'].patchValue([
                  ...this.filterForm.controls['templates'].value,
                  this.params.templateItems.find((option) => option.value.id == targetRule.template.id).value,
                ])
              : noop();
          });
      });
    }
    this.setPreviousFilterState();
  }

  hasHistory(rowData) {
    let history: string = null;
    Array.from(this.metricsMap.values()).map((metrics) =>
      metrics
        .filter((metric) => metric.label == rowData.metric && metric.template == rowData.template)
        .map((res) => (history = res.labelHistory)),
    );
    return history;
  }

  getHistory(rowData) {
    return `Previously called ${this.hasHistory(rowData)}`;
  }

  hasMetricsByPeriod(period: string) {
    return this.metricsMap.get(period).length != 0 && period.length != 0;
  }

  onPaste(event, header, rowData) {
    const index = this.metrics.indexOf(rowData);

    let clipboardData = event.clipboardData;
    let pastedText: string = clipboardData.getData('text');
    let values: string[] = pastedText.trim().split('\n');
    let row: number = index;
    let col: number = this.headers.indexOf(header);
    let entriesMap: Map<number, any[]> = new Map();
    let firstRowColIndex = 0;
    while (pastedText.indexOf('\t') == 0) {
      let valueObj: any = { value: 0, index: firstRowColIndex };
      entriesMap.set(firstRowColIndex, [valueObj]);
      firstRowColIndex++;
      pastedText = pastedText.replace('\t', '');
    }
    values.map((rowValue, index) => {
      rowValue.split('\t').map((value, ind) => {
        if (value != '' || (value == '' && ind == 0)) {
          let valueObj: any = { value: value.trim(), index: index == 0 ? firstRowColIndex + ind : ind };
          isNil(entriesMap.get(index)) ? entriesMap.set(index, [valueObj]) : entriesMap.get(index).push(valueObj);
        }
      });
    });
    CompanyMetricsComponent.parenthesizeToMinusFormat(entriesMap);
    CompanyMetricsComponent.commaToDotFormat(entriesMap);
    const metricValueList: MetricValue[] = [];
    const headers: Set<String> = new Set();
    entriesMap.forEach((values, key) => {
      values.map((value) => {
        let targetCol = this.headers[col + value.index];
        headers.add(targetCol);
        if (!isNil(this.getNgModel(this.metrics[row + key], targetCol))) {
          if (this.getNgModel(this.metrics[row + key], targetCol).format == MetricsTypeEnum.DATE) {
            let dateParts = value.value.split('/');
            this.getNgModel(this.metrics[row + key], targetCol).value = new Date(
              +dateParts[2],
              +dateParts[1] - 1,
              +dateParts[0],
            );
          } else {
            this.getNgModel(this.metrics[row + key], targetCol).value = value.value;
          }
          let clone: MetricValue = null;
          if (this.getNgModel(this.metrics[row + key], targetCol).format == MetricsTypeEnum.DATE) {
            clone = Object.assign(new MetricValue(), this.getNgModel(this.metrics[row + key], targetCol));
            clone.value.setHours(23, 0, 0, 0);
            clone.value = JSON.stringify(clone.value).substring(1, JSON.stringify(clone.value).length - 1);
          }
          const metricValue = isNil(clone) ? this.getNgModel(this.metrics[row + key], targetCol) : clone;
          metricValue.companyId = this.data.company.id;
          metricValue.category = this.selectedCategory;
          metricValue.identifier = targetCol;
          metricValueList.push(metricValue);
        }
      });
    });
    this.metricInstanceService
      .saveMultipleMetricValue(metricValueList, this.dealMetricInfo)
      .subscribe((identifierToTemplateDataId) => {
        metricValueList.map((updatedMetricValue) => {
          Object.keys(identifierToTemplateDataId).map((identifier) => {
            this.metricsMap
              .get(identifier)
              .filter((metricValue) => metricValue.template == updatedMetricValue.template)
              .map((metricValue) => (metricValue.templateDataId = identifierToTemplateDataId[identifier]));
          });
        });
        this.refresh();
      });
  }

  onKeyTab(col: number, row: number, event?) {
    let htmlElement: HTMLElement = undefined;
    let rowDebut: number = row + 1;
    while (isUndefined(htmlElement) && col <= this.listIdentifiers.length) {
      for (let i = rowDebut; i < this.metrics.length; i++) {
        if (
          (!isNil(this.getNgModel(this.metrics[i], this.headers[col]).value) && isUndefined(htmlElement)) ||
          (!isNil(this.getNgModel(this.metrics[i], this.headers[col]).templateDataId) && isUndefined(htmlElement))
        ) {
          htmlElement = document.getElementById(`td-${this.ID}-${col}-${i}`);
          htmlElement.click();
          break;
        }
      }
      col++;
      rowDebut = 0;
      if (!isUndefined(htmlElement)) {
        break;
      }
    }
    /*     if(unitSelected &&  this.getNgModel(this.metrics[row],this.headers[col],row).unit != null && this.getNgModel(this.metrics[row],this.headers[col],row).mutable){
                   event.stopPropagation();
                }else{
                     this.table.editingCell = eltTd;
                  } */
    this.table.editingCell = htmlElement;
  }

  navigate(col: number, row: number, direction: NAVIGATION_DIRECTION, event?) {
    let eltTd: HTMLElement = undefined;
    let hasUnit: Boolean = false;
    let mutable: Boolean = false;
    let format: MetricsTypeEnum = null;
    let colDebut: number = [NAVIGATION_DIRECTION.RIGHT, NAVIGATION_DIRECTION.LEFT].includes(direction)
      ? direction == NAVIGATION_DIRECTION.RIGHT
        ? col + 1
        : col - 1
      : col;
    let rowDebut: number = [NAVIGATION_DIRECTION.UP, NAVIGATION_DIRECTION.DOWN].includes(direction)
      ? direction == NAVIGATION_DIRECTION.UP
        ? row - 1
        : row + 1
      : row;
    if (direction == NAVIGATION_DIRECTION.RIGHT || direction == NAVIGATION_DIRECTION.DOWN) {
      while (isUndefined(eltTd) && rowDebut <= this.metrics.length) {
        for (let i = colDebut; i < this.headers.length; i++) {
          if (!isNil(this.getNgModel(this.metrics[rowDebut], this.headers[i]).templateDataId) && isUndefined(eltTd)) {
            eltTd = document.getElementById(`td-${this.ID}-${i}-${rowDebut}`);
            format = this.getNgModel(this.metrics[rowDebut], this.headers[i]).format;
            hasUnit = !isNil(this.getNgModel(this.metrics[rowDebut], this.headers[i]).unit);
            mutable = this.getNgModel(this.metrics[rowDebut], this.headers[i]).mutable;
          }
        }
        rowDebut++;
        colDebut = 0;
      }
    } else if (direction == NAVIGATION_DIRECTION.LEFT || direction == NAVIGATION_DIRECTION.UP) {
      while (isUndefined(eltTd) && rowDebut >= 0) {
        for (let i = colDebut; i >= 0; i--) {
          if (!isNil(this.getNgModel(this.metrics[rowDebut], this.headers[i]).templateDataId) && isUndefined(eltTd)) {
            eltTd = document.getElementById(`td-${this.ID}-${i}-${rowDebut}`);
            format = this.getNgModel(this.metrics[rowDebut], this.headers[i]).format;
            hasUnit = !isNil(this.getNgModel(this.metrics[rowDebut], this.headers[i]).unit);
            mutable = this.getNgModel(this.metrics[rowDebut], this.headers[i]).mutable;
          }
        }
        rowDebut--;
        colDebut = this.headers.length - 1;
      }
    }
    if (!isNil(eltTd)) {
      DomHandler.addClass(eltTd, 'ui-editing-cell');
      this.table.editingCell = eltTd;
      setTimeout(() => {
        if (format == MetricsTypeEnum.DECIMAL) {
          this.table.el.nativeElement.domHandler.invokeElementMethod(
            hasUnit
              ? this.table.editingCell.firstElementChild.firstElementChild.firstElementChild.firstElementChild
              : this.table.editingCell.firstElementChild.firstElementChild,
            'focus',
          );
        } else if (format == MetricsTypeEnum.SELECTION || format == MetricsTypeEnum.DATE) {
          this.table.el.nativeElement.domHandler.invokeElementMethod(
            this.table.editingCell.firstElementChild.firstElementChild.firstElementChild.firstElementChild,
            'focus',
          );
        } else if (format == MetricsTypeEnum.YES_NO) {
          this.table.el.nativeElement.domHandler.invokeElementMethod(
            this.table.editingCell.firstElementChild.firstElementChild.firstElementChild.firstElementChild
              .firstElementChild.firstElementChild,
            'focus',
          );
        }
      }, 50);
    }
  }

  showExcelAndTableMode(mode: string) {
    if (mode == 'table') {
      this.excelMode = false;
      this.isFilterOpened = false;
      this.insertMetricInstanceListComponent(this.selectedCategory);
    } else {
      this.excelMode = true;
      this.isFilterOpened = false;
      this.isExcelLikeLoading = true;
      this.extractFilterParamsByRules().then(() => {
        this.metricInstanceService.filter.next(this.filter);
        this.loadMetricsByCompany().subscribe(
          () => {},
          () => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Something went wrong error',
              'Something went wrong error',
            );
          },
          () => {
            this.refreshMetricsByCompany();
            this.isExcelLikeLoading = false;
          },
        );
      });
    }
  }

  insertMetricInstanceListComponent(selectedCategory?: string) {
    this.container.clear();
    this.moduleLoadService.loadModule(MetricTemplateInstanceListComponent).then(() => {
      const metricListFactory = this.moduleLoadService.cfr.resolveComponentFactory(MetricTemplateInstanceListComponent);
      const metricTemplateInstanceListComponent = metricListFactory.create(this.container.parentInjector);
      let data = { ...this.data, company: this.data.company, isGlobal: false, isNotPorfolioSubMenu: true };
      metricTemplateInstanceListComponent.instance.selectedCategory = selectedCategory;
      metricTemplateInstanceListComponent.instance.data = data;
      metricTemplateInstanceListComponent.instance.entryField = this.atEntryMetrics;
      metricTemplateInstanceListComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      metricTemplateInstanceListComponent.instance.dealRelated = true;
      this.container.insert(metricTemplateInstanceListComponent.hostView);
    });
  }

  displayIdentifierAdder() {
    return this.data.isGlobal || (!this.data.isGlobal && !this.headers.includes('At Entry'));
  }

  getMetricRule(companyId: number) {
    return this.metricInstanceService.getMetricRulesByCompany(companyId, this.selectedCategory).pipe(
      tap((res) => {
        if (res != null) {
          this.data.relatedRule = res.templatePeriods;
          this.data.forcedVisibility = res.forcedVisibilityRule;
        }
      }),
    );
  }

  hidePeriod(period: any) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to hide this period ?').subscribe(() => {
      let identifier: MetricIdentifiers = new MetricIdentifiers();
      identifier.category = this.selectedCategory;
      identifier.identifier = period.header;
      this.metricInstanceService
        .hidePeriod(this.data.company.id, this.selectedCategory, {
          identifier: identifier.identifier,
          modeType: 'ERP',
        })
        .pipe(switchMap((_) => this.loadMetricsByCompany()))
        .subscribe(() => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Period deleted successfully',
            'Success',
          );
        });
    });
  }

  hidePeriodByModeType(period: any, modeType: string) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to hide this period ?').subscribe(() => {
      let identifier: MetricIdentifiers = new MetricIdentifiers();
      identifier.identifier = period;
      identifier.modeType = modeType;
      this.metricInstanceService.hidePeriod(this.data.company.id, this.selectedCategory, identifier).subscribe(() => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Period deleted successfully',
          'Success',
        );
      });
    });
  }

  getRowGroupLength() {
    return this.data.isGlobal || (!this.data.isGlobal && !this.headers.includes('At Entry'))
      ? this.headers.length + 2
      : this.headers.length + 1;
  }

  assertCompletedImport(event) {
    this.extractFilterParamsByRules();
    this.metricInstanceService.filter.next(this.filter);
    this.reloadCompanyMetrics();
  }

  reloadCompanyMetrics() {
    if (this.excelMode) {
      this.loadMetricsByCompany().subscribe(
        () => {},
        () => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Something went wrong error',
            'Something went wrong error',
          );
        },
        () => {
          this.isExcelLikeLoading = false;
        },
      );
    } else {
      this.insertMetricInstanceListComponent(this.selectedCategory);
    }
  }

  nextPageYearsFilter() {
    if (this.rightButtonVisible) {
      this.params.years = MetricExcelLikeUtilsService.generateYearsFilter(
        this.params.years[this.params.years.length - 1].value - 1,
      );
      this.leftButtonVisible = true;
      if (this.params.years.find((year) => year.value == 1972)) {
        this.rightButtonVisible = false;
      }
    }
  }

  previousPageYearsFilter() {
    if (this.leftButtonVisible) {
      this.params.years = MetricExcelLikeUtilsService.generateYearsFilter(this.params.years[0].value + 10);
      if (this.params.years[0].value == new Date().getFullYear()) {
        this.leftButtonVisible = false;
      }
      if (!this.rightButtonVisible) {
        this.rightButtonVisible = true;
      }
    }
  }

  setAssociatePeriod() {
    if (!this.data.isGlobal) {
      this.scenarioPeriod.identifier = 'At Entry';
      this.scenarioPeriod.periodOrDate = 'AT_ENTRY';
      this.atEntryMetrics = true;
    } else {
      this.data.relatedRule.map((choice) => {
        if (choice.period != null) {
          this.associatedPeriod.push(choice.period);
        } else if (choice.period == null) {
          this.defaultPeriod = true;
        }
        if (choice.scenario != null) {
          this.associatedScenario.push(choice.scenario);
        } else if (choice.scenario == null) {
          this.defaultScenario = true;
        }
      });
      if (this.defaultPeriod || this.data.forcedVisibility == true) {
        this.associatedPeriod = ['Month', 'Quarter', 'Half year', 'Annual'];
      } else if (this.associatedPeriod.length > 1) {
        this.associatedPeriod.filter((period, index) => this.associatedPeriod.indexOf(period) === index);
      }
      this.associatedPeriod = this.associatedPeriod.filter(
        (period, index) => this.associatedPeriod.indexOf(period) === index,
      );

      if (this.defaultScenario || this.data.forcedVisibility == true) {
        this.associatedScenario = [];
      } else if (this.associatedScenario.length > 1) {
        this.associatedScenario = this.associatedScenario.filter(
          (elem, index, self) =>
            self.findIndex((t) => {
              return t.id === elem.id;
            }) === index,
        );
      }
    }

    if (this.associatedScenario != null) {
      let scenarios: Parameter[] = [...this.associatedScenario];
      this.associatedScenario = [...scenarios];
    } else {
      this.associatedScenario = [];
    }
    let periods: string[] = [];
    if (this.associatedPeriod.length != 0) {
      this.associatedPeriod.map((period) => periods.push(period));
    }
    this.associatedPeriod = periods;
  }

  addPeriodToMetrics(periodIdentifier: ScenarioPeriod) {
    periodIdentifier.periodType = periodIdentifier.periodType.toUpperCase();
    if (periodIdentifier.periodType == 'HALF YEAR') {
      periodIdentifier.periodType = 'HALF_YEAR';
    }
    if (periodIdentifier.periodOrDate != undefined) {
      periodIdentifier.periodOrDate = periodIdentifier.periodOrDate.toUpperCase();
    }
    this.metricInstanceService
      .addSpreadsheetIdentifier(this.data.company.id, this.selectedCategory, periodIdentifier)
      .subscribe(
        (res) => {
          if (!res) {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Identifier added',
              'Success',
            );
          } else {
            this.confirmationDialogService.displayAlertModal(this.metricsData.UNHIDE);
          }
          periodIdentifier.identifier = '';
          this.loadMetricsByCompany().subscribe(
            () => {},
            () => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Error,
                'Something went wrong error',
                'Something went wrong error',
              );
            },
            () => {
              this.isExcelLikeLoading = false;
            },
          );
          this.resetTableColumns();
        },
        (error) => {
          const errorMessage = error.status == 400 ? 'Identifier already exists' : 'Something went wrong error';
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'errorMessage',
            'errorMessage',
          );
        },
      );
  }

  clearFilter(filterLabel: string) {
    this.filterForm.controls[filterLabel].patchValue([]);
    this.previousFilterState.set(filterLabel, []);
  }

  setPreviousFilterState() {
    // this.previousFilterState.set('templates', [...this.filterForm.controls['templates'].value]);
    this.previousFilterState.set('scenarios', [...this.filterForm.controls['scenarios'].value]);
    this.previousFilterState.set('periodicity', [...this.filterForm.controls['periodicity'].value]);
  }

  toggle(event, entity: any) {
    this.setDefinition(entity);
    this.op.toggle(event);
  }

  setDefinition(entity: any) {
    this.definitions =
      isNil(entity.definitions) || (!isNil(entity.definitions) && entity.definitions.length == 0)
        ? null
        : entity.definitions;
    this.definition = this.definitions.find((def) => def.definition != null && def.definition != '');
    if (this.definitions.filter((def) => def.definition != '').length > 1) {
      this.definition.multipleLang = true;
    }
  }

  hasDefinition(rowData: any): boolean {
    if (isNil(rowData.definitions)) {
      return false;
    } else if (isNil(rowData.definitions[0]) || isNil(rowData.definitions[1])) {
      return false;
    } else if (rowData.definitions[0].definition == '' || rowData.definitions[1].definition == '') {
      return false;
    }
    return rowData.definitions.length > 0;
  }

  onMouseWheel() {
    if (!isUndefined(this.op)) {
      if (this.op.overlayVisible) {
        this.op.hide();
      }
    }
  }

  changeDefinitionLang(lang: 'EN' | 'FR') {
    const _def = this.definitions.find((def) => def.language == lang);
    if (_def != null && _def.definition != null && _def.definition != '') {
      this.definition = this.definitions.find((def) => def.language == lang);
    }
    if (this.definitions.filter((def) => def.definition != '').length > 1) {
      this.definition.multipleLang = true;
    }
  }

  getAllExistedTemplates(metrics: any) {
    metrics.map((metric) => {
      if (this.existedTemplates.indexOf(metric.template) < 0) {
        this.existedTemplates.push(metric.template);
      }
    });
  }

  async createAllNonExistedMetricsAtEntry() {
    let templatesToAdd: Template[] = [];
    let dtoList: MetricIdentifiers[] = [];
    this.params.templates.map((temp) => {
      if (this.existedTemplates.indexOf(temp.name) < 0) {
        templatesToAdd.push(temp);
      }
    });
    let period: ScenarioPeriod = new ScenarioPeriod();
    period.identifier = 'At Entry';
    period.periodOrDate = 'At Entry';
    let dto: MetricIdentifiers = new MetricIdentifiers();
    dto.identifier = period.identifier;
    dto.category = this.selectedCategory;
    dtoList.push(dto);
    if (!this.parsedResultAtEntry && templatesToAdd.length > 0) {
      await this.metricInstanceService
        .checkExistMetricsTemplateInstancesAtEntry(templatesToAdd, this.data.company.id)
        .toPromise()
        .then((res) => {
          templatesToAdd = [...res];
        });
      if (templatesToAdd.length == 0) {
        return;
      }
      await this.generateTemplateInstancesFromTemplates(period, templatesToAdd).then((instances) => {
        dto.metricTemplateInstances = [...instances];
        dtoList.push(dto);
      });
      this.metricInstanceService
        .saveMetricConfigIdentifiersSet(this.data.company.id, this.selectedCategory, dtoList)
        .pipe(switchMap((_) => this.loadMetricsByCompany()))
        .toPromise()
        .then((res) => (this.displayFilterAtEntry = !(this.emptyTable && !this.data.isGlobal)));
      this.parsedResultAtEntry = true;
    }
  }

  isFinancialOrImpactDataRelated(): boolean {
    return this.data.isGlobal && !isNil(this.data.relatedTo);
  }

  convert() {
    let filterVar: MetricFilter = this.metricInstanceService.filter.getValue();
    this.filter.templates = [...filterVar.templates];
  }

  addReview(header: any) {
    if (this.filter.templates[0] != undefined) {
      this.metricInstanceService
        .getLastMetricInstance(this.data.company.id, this.filter.templates[0].id, header.header)
        .subscribe((metric: any) => {
          const data = {
            templateSchema: JSON.parse(metric.templateInstance.representation),
            submission: metric.templateInstanceData,
            displayMode: !isNil(metric.templateInstance.displayMode)
              ? metric.templateInstance.displayMode
              : 'FULLGROUP_HALFMETRIC',
            companyId: metric.company.id,
            metricTemplateInstanceId: metric.id,
            addReview: true,
            sourceDate: metric.sourceDate,
            dependencies: null,
          };
          this.metricInstanceService.getReviewsByMetricTemplateInstance(metric.id).subscribe((reviews) => {
            return this.windowService
              .openWindowDeprecated(
                ExcelLikeTableComponent,
                {
                  metricId: metric.id,
                  templateInstanceId: metric.templateInstanceId,
                },
                this.windowConfigService.createConfig(
                  LARGE,
                  `REVIEWS OF ${metric.company.shortName}  ${metric.period.identifier} - ${metric.templateDto.name}`,
                ),
              )
              .then((window) =>
                window.onDataChange.subscribe((res) => {
                  if (!isNil(res.valuesUpdated) && res.valuesUpdated == true) this.refresh();
                  else this.loadMetricsByCompany(true).subscribe();
                }),
              );
          });
        });
    }
  }

  showPanel(event, overlayPanel: OverlayPanel) {
    overlayPanel.toggle(event);
  }

  recalculateFormula(event, rowData, header) {
    event.stopPropagation();
    const metric: MetricValue = this.getNgModel(rowData, header);
    this.metricInstanceService.reCalculateFormula(metric).subscribe(() => {
      this.refresh();
    });
  }

  onEntreeDateChange($event: any, src?: any) {
    if ($event.value.value == 'Select from Calendar') {
      this.isEntreeDateCalendarInputHidden = false;
    } else {
      if (src != 'pCalendar') {
        this.isEntreeDateCalendarInputHidden = true;
      }
      this.filter.entreeDate = $event.value.value;
      this.selectedEntreeDate = $event.value;
      this.filterForm.controls['entreeDate'].patchValue($event.value.value);
    }
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  handleTemplatesChange($event) {
    const templates = [];
    $event.selectedTemplates.map((value) => {
      templates.push({ id: value.id });
    });
    this.filterForm.patchValue({
      templates,
      unselectedMetrics: $event.unselectedMetrics,
      unselectedGroups: $event.unselectedGroups,
    });
    // this.filterForm.patchValue({unselectedMetrics: $event.unselectedMetrics});
    // this.onTemplateChange({value: $event});
  }

  handleScenariosChange($event) {
    this.filterForm.patchValue({ scenarios: $event });
    // this.onTemplateChange({value: $event});
  }

  handleYearsChange($event) {
    const years = [];
    $event.map((value) => {
      years.push(value.name);
    });
    this.filterForm.patchValue({ years });
    // this.onTemplateChange({value: $event});
  }

  handlePeriodicityChange($event) {
    const periodicity = [];
    $event.map((value) => {
      periodicity.push(value.name);
    });
    this.filterForm.patchValue({ periodicity });
    // this.onTemplateChange({value: $event});
  }

  loadDataOnScroll($event: any) {
    if (isNil($event)) {
      $event = { first: 0 };
    }
    this.lastScrollEvent = $event;
    this.loading = true;
    setTimeout(() => {
      let loadedMetrics = this.metrics.slice($event.first, $event.first + $event.rows);
      Array.prototype.splice.apply(this.virtualMetrics, [...[$event.first, $event.rows], ...loadedMetrics]);
      this.virtualMetrics = [...this.virtualMetrics];
      this.refreshSpecificMetricsButtons();
      console.info({ metrics: this.metrics });
      console.info({ virtualMetrics: this.virtualMetrics });
      this.loading = false;
    }, 300);
  }

  onClickExcelLikeRowButton(buttonLabel: string) {
    this.isAddMetricFormVisible = true;
    setTimeout(() => {
      this.specificMetricNameInput.nativeElement.focus();
    }, 400);
  }

  addSpecificMetric() {
    if (
      !isNil(this.specificMetricForm.name) &&
      this.specificMetricForm.name != '' &&
      !isNil(this.specificMetricForm.reportingFormat)
    ) {
      this.specificMetricForm.reportingFormat = this.reportingFormatMap.get(
        this.specificMetricForm.reportingFormat.value,
      );
      this.specificMetricForm.categoryLabel = this.selectedCategory;
      this.metricService
        .addCompanySpecificMetric(this.data.company.id, this.specificMetricForm)
        .subscribe((excelLikeRow: { info: any; values: any }) => {
          this.getFilterParameters().subscribe(() => {
            if (
              this.metrics.some((value) => {
                if (!isNil(value.groupIndicator)) {
                  return value.groupIndicator.includes('Specific To') && !value.isButton;
                }
              })
            ) {
              Object.keys(excelLikeRow.values).forEach((period) => {
                if (this.metricsMap.get(period) != undefined) {
                  this.metricsMap.get(period).push(excelLikeRow.values[period]);
                }
              });
              excelLikeRow.info.metric = excelLikeRow.info.label;
              const addButtonIndexV = this.virtualMetrics.findIndex((value) => value.isButton);
              const addButtonIndex = this.metrics.findIndex((value) => value.isButton);
              this.virtualMetrics.splice(addButtonIndexV, 0, excelLikeRow.info);
              this.metrics.splice(addButtonIndex, 0, excelLikeRow.info);
              this.refreshSpecificMetricsButtons();
              this.specificMetricForm.name = null;
              this.specificMetricForm.reportingFormat = this.metricParameters.reportingFormat.find(
                (value) => value.value == 'Decimal',
              );
              this.isAddMetricFormVisible = false;
              this.loadMetricsByCompany().subscribe();
            } else {
              this.loadMetricsByCompany().subscribe();
              this.specificMetricForm.name = null;
              this.specificMetricForm.reportingFormat = this.metricParameters.reportingFormat.find(
                (value) => value.value == 'Decimal',
              );
              this.isAddMetricFormVisible = false;
            }
          });
        });
    }
  }

  showMoreOptionOverlay(event, moreOptions: OverlayPanel, header) {
    this.moreOptionsIdentifier = header.header;
    moreOptions.toggle(event);
    this.metricInstanceService
      .isIdentifierHidden(header.header, this.data.company.id, this.selectedCategory)
      .subscribe((res) => {
        this.isHiddenIdentifierForCompanyPortal = res.isHiddenIdentifierForCompanyPortal;
        this.isHiddenIdentifierForInvestorPortal = res.isHiddenIdentifierForInvestorPortal;
      });
  }

  showOverlay(event, overlayPanel: any, rowData) {
    if (!this.isSpecific(rowData.template) && !this.isSpecific(rowData.groupIndicator)) {
      overlayPanel.rowData = rowData;
      overlayPanel.toggle(event);
    }
  }

  markAsAtEntry(moreOptions: OverlayPanel) {
    const revokeRequest = this.atEntry == this.moreOptionsIdentifier;
    this.metricInstanceService
      .setPeriodMark({
        companyId: this.data.company.id,
        mark: 'AT_ENTRY',
        identifier: this.moreOptionsIdentifier,
        revokeRequest,
      })
      .subscribe(() => {
        if (revokeRequest) {
          this.atEntry = null;
        } else {
          this.atEntry = this.moreOptionsIdentifier;
          if (this.atExit == this.moreOptionsIdentifier) {
            this.atExit = null;
          }
        }
      });
    moreOptions.hide();
  }

  markAsAtExit(moreOptions: OverlayPanel) {
    const revokeRequest = this.atExit == this.moreOptionsIdentifier;
    this.metricInstanceService
      .setPeriodMark({
        companyId: this.data.company.id,
        mark: 'AT_EXIT',
        identifier: this.moreOptionsIdentifier,
        revokeRequest,
      })
      .subscribe(() => {
        if (revokeRequest) {
          this.atExit = null;
        } else {
          this.atExit = this.moreOptionsIdentifier;
          if (this.atEntry == this.moreOptionsIdentifier) {
            this.atEntry = null;
          }
        }
      });
    moreOptions.hide();
  }

  removeIdentifier(moreOptions: OverlayPanel) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete data associated to this period ?')
      .subscribe(() => {
        this.metricInstanceService
          .removeIdentifier(this.data.company.id, this.selectedCategory, this.moreOptionsIdentifier)
          .subscribe(
            () => {
              this.cols = this.cols.filter((col) => col.header != this.moreOptionsIdentifier);
              this.metricsMap.delete(this.moreOptionsIdentifier);
              this.headers = this.headers.filter((header) => header != this.moreOptionsIdentifier);
              this.loadDataOnScroll(this.lastScrollEvent);
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                'Data Deleted',
                'Success',
              );
            },
            () => {},
            () => {
              this.refreshMetricsByCompany();
            },
          );
        moreOptions.hide();
      });
  }

  hideAddSpecificForm($event: Event) {
    $event.stopPropagation();
    this.isAddMetricFormVisible = false;
  }

  openAddGroupDialog(rowData) {
    this.windowService
      .openWindowDeprecated(
        AddTemplateGroupComponent,
        rowData,
        this.windowConfigService.createConfig(MEDIUM, 'Add new group'),
      )
      .then((window) => {
        window.onDataChange.subscribe((group) => {
          this.templateService
            .addGroupToTemplateByTemplateName({
              template: rowData.template,
              group,
            })
            .subscribe(() => {
              for (let index = 0; index < this.metrics.length; index++) {
                if (this.metrics[index].isTemplateHeader && this.metrics[index].template == rowData.template) {
                  let added = false;
                  for (let j = index + 1; j < this.metrics.length; j++) {
                    if (this.metrics[j].isTemplateHeader) {
                      this.metrics.splice(j, 0, {
                        groupIndicator: group,
                        group,
                        template: this.metrics[index].template,
                      });
                      added = true;
                      break;
                    }
                  }
                  if (!added) {
                    this.metrics.push({
                      groupIndicator: group,
                      group,
                      template: this.metrics[index].template,
                    });
                    break;
                  }
                }
              }
              this.loadDataOnScroll(this.lastScrollEvent);
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                'Group Added',
                'Success',
              );
            });
        });
      });
  }

  openAddMetricDialog(rowData) {
    this.windowService
      .openWindowDeprecated(
        CatalogListComponent,
        {
          isEditable: false,
          selectedMetrics: [],
        },
        CATALOG_CONFIG,
      )
      .then((window) =>
        window.onDataChange.subscribe((metrics: any[]) => {
          const metricsToAdd: any[] = [];
          metrics.map((metric, index) => {
            const elementSchema: FormElementSchema = this.formBuilderService.metricSchemaFactory(
              metric.reportingFormat,
              index,
            );
            elementSchema.data = metric;
            elementSchema.label = elementSchema.data.name;
            metricsToAdd.push(elementSchema);
          });
          this.injectMetric(metricsToAdd, rowData);
        }),
      );
  }

  getLastMetricIndex(metrics: any[], pos: { template: any; group: any }): number {
    let templateIndex = -1;
    let groupIndex = -1;
    let nextGroupOrTemplateIndex = -1;
    for (let i = 0; i < metrics.length; i++) {
      if (this.metrics[i].isTemplateHeader && this.metrics[i].template == pos.template) {
        templateIndex = i;
        break;
      }
    }
    for (let i = templateIndex + 1; i < this.metrics.length; i++) {
      if (this.metrics[i].groupIndicator == pos.group) {
        groupIndex = i;
        break;
      }
    }

    for (let i = groupIndex + 1; i < this.metrics.length; i++) {
      if (this.metrics[i].groupIndicator != undefined || this.metrics[i].isTemplateHeader) {
        nextGroupOrTemplateIndex = i;
        break;
      }
    }
    if (templateIndex == -1 || groupIndex == -1 || nextGroupOrTemplateIndex == -1) {
      return this.metrics.length;
    }
    return nextGroupOrTemplateIndex;
  }

  openAddCalculatedMetric(rowData) {
    const template = this.params.templates.find((template) => template.name == rowData.template);
    this.templateService.getLastTemplateInstanceByTemplateId(template.id).subscribe((res) => {
      const templateSchema = res.representation;
      const suggestionList: {
        key: string;
        label: string;
      }[] = this.extractSuggestionListFromTemplateSchema(JSON.parse(templateSchema));
      this.windowService
        .openWindowDeprecated(
          AddFromCalculatedMetricComponent,
          {
            suggestionList,
            existentLabel: [],
          },
          this.windowConfigService.createConfig(LARGE, 'Add from calculated metric'),
        )
        .then((window) =>
          window.onDataChange.subscribe((schema) => {
            const metricsToAdd = [];
            metricsToAdd.push(schema);
            this.injectMetric(metricsToAdd, rowData);
          }),
        );
    });
  }

  isSpecific(title: string): boolean {
    if (isNil(title)) {
      return false;
    }
    if (title.includes('Specific To')) {
      return true;
    }
    return false;
  }

  deleteSpecificMetric(rowData) {
    this.confirmationDialogService.displayConfirmModal(this.translateData.DELETE_METRIC).subscribe(() => {
      this.templateService.deleteSpecificMetric({ template: rowData.template, key: rowData.key }).subscribe(() => {
        const indexInMetrics = this.metrics.findIndex((metric) => metric.key == rowData.key);
        const indexInVirtualMetrics = this.virtualMetrics.findIndex((metric) => metric.key == rowData.key);
        this.metrics.splice(indexInMetrics, 1);
        this.virtualMetrics.splice(indexInVirtualMetrics, 1);
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          this.details.METRIC_DELETED,
        );
      });
    });
  }

  openResponsibleWindow() {
    let data: any = { categories: [], companyId: this.data.company.id };
    data.categories = this.categoriesList.filter((category) => category.value != null);
    if (this.selectedCategory != null) {
      data.categories = data.categories.filter((category) => category.label == this.selectedCategory);
    }
    data = { ...data, isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights };
    this.windowService
      .openWindow(
        CompanyMetricResponsibleComponent,
        data,
        this.windowConfigService.createConfig(MEDIUM, `Category Responsible`),
      )
      .then((window: DynamicWindowComponent) => {
        window.onDataChange.subscribe((res) => {});
      });
  }

  openAddReviewWindow() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.review;
    this.windowService
      .openWindowDeprecated(
        ReviewDetailsComponent,
        { multipleReview: true },
        this.windowConfigService.createConfig(windowConf, `REVIEW`),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.filter.reviews = [...res];
          this.convert();
          this.utils.exportTemplateReview(this.data.company.id, this.selectedCategory, this.filter);
        });
      });
  }

  previewMetric(metric) {
    this.metricDefinition = metric.definitions[0].definition;
  }

  fullScreen() {
    this.isFullScreen ? this.fullScreenService.compress() : this.fullScreenService.expand();
    this.pTableScrollHeight = this.isFullScreen ? '350px' : '540px';
    this.isFullScreen = !this.isFullScreen;
  }

  resetTableColumns() {
    this.reset = true;
    this.virtualMetrics = [...this.virtualMetrics];
    setTimeout(() => {
      this.reset = false;
    }, 3);
  }

  changeCurrencies(event) {
    if (event.value === 'lcy') {
      this.dealMetricInfo.isFCY = false;
      this.setCurrencyName(this.selectedCurrency);
      this.reloadCompanyMetrics();
    } else if (event.value === 'fcy') {
      this.dealMetricInfo.isFCY = true;
      this.dealMetricInfo.isSecondFCY = false;
      this.setCurrencyName(this.selectedCurrency);
      this.reloadCompanyMetrics();
    } else if (event.value === 'fcy2') {
      this.dealMetricInfo.isFCY = true;
      this.dealMetricInfo.isSecondFCY = true;
      this.setCurrencyName(this.selectedCurrency);
      this.reloadCompanyMetrics();
    }
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.GRID').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-th-large',
        command: () => {
          this.showExcelAndTableMode('table');
        },
      },

      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.TABLE').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-table',
        command: () => {
          this.showExcelAndTableMode('excel');
        },
      },

      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('METRICS.GRID_CONFIGURATION').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.excelMode,
        icon: 'fa fa-cog',
        command: () => {
          this.openConfigurationWindow();
        },
      },

      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('METRICS.RESPONSIBLES').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-users',
        command: () => {
          this.openResponsibleWindow();
        },
      },

      {
        tooltipOptions: {
          tooltipLabel: this.isFullScreen ? 'Exit Full Screen' : 'Full Screen',
          tooltipPosition: 'top',
        },
        icon: 'fas fa-expand',
        command: () => {
          this.fullScreen();
        },
      },
    ];
  }

  closeSideBar() {
    this.isFilterOpened = false;
  }

  // getTemplateId then make the call to get new excelLikeData then parse using keys it to extract the new metrics

  onToggle(event: Event, overlayPanel: any) {
    overlayPanel.toggle(event);
  }

  onPanelShow() {
    this.isLoading = true;
    this.analyseMetricsUsingAi(this.loadedMetricsByCompany);
  }

  analyseMetricsUsingAi(loadedMetrics: any): void {
    this.metricInstanceService.analyseMetricsUsingAi(loadedMetrics, this.data.company.id).subscribe(
      async (res: AiInsightDTO) => {
        const highlightedResult = this.highlightKeywords(res.analysisContent);
        const rawHtml = await marked(highlightedResult);
        this.metricsAnalysis = this.sanitizer.bypassSecurityTrustHtml(rawHtml);
        this.isLoading = false;
      },
      (error: HttpErrorResponse) => {
        this.showErrorWithNotification(error);
        this.isLoading = false;
        this.metricsAnalysis = null;
      },
    );
  }

  private showErrorWithNotification(error: HttpErrorResponse) {
    console.error('Error fetching metrics analysis', error?.error);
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

  isMetricExists(label: string, dataArray: any[]): boolean {
    return dataArray.find((element) => element.name === label) != undefined;
  }

  initSelectedMetricValue() {
    this.selectedMetricValue.push(this.categoriesTree[0]);
    this.categoriesTree[0].children.forEach((metric: any) => {
      this.selectedMetricValue.push(metric);
    });
  }

  checkLabelInAllCategory(metricLabel: string): boolean {
    for (const category of this.categoriesTree) {
      if (category.label === 'All') {
        for (const child of category.children) {
          if (child.label === metricLabel) {
            return true; // Label found in the "all" category
          }
        }
      }
    }
    return false; // Label not found in the "all" category
  }

  SetIndicatorsMAp() {
    this.params.dealMetricInfo = this.dealMetricInfo;
    this.metricInstanceService.getMetricsByCompany(this.data.company.id, null, this.params).subscribe((res) => {
      this.lineChartOptions.plotOptions.series.pointStart = +res.sortedIdentifiers[0];
      const excelLikeData = res.excelLikeData;
      for (const key in excelLikeData) {
        if (Object.prototype.hasOwnProperty.call(excelLikeData, key)) {
          excelLikeData[key].forEach((metric) => {
            if (metric.value != null) {
              if (!this.checkLabelInAllCategory(metric.label)) {
                this.categoriesTree[0].children.push({ label: metric.label });
                if (metric.category != null) {
                  let index = this.categoriesTree.findIndex((obj: any) => {
                    return obj.label == metric.category;
                  });
                  this.categoriesTree[index].children.push({ label: metric.label });
                }
              }
            }
            if (this.isMetricExists(metric.label, this.lineChartOptions.series)) {
              if (metric.value == null) {
                this.lineChartOptions.series.find((dataset) => dataset.name === metric.label).data.push(null);
              } else {
                this.lineChartOptions.series.find((dataset) => dataset.name === metric.label).data.push(+metric.value);
              }
            } else {
              if (metric.value == null) {
                this.lineChartOptions.series.push({
                  name: metric.label,
                  data: [null],
                  color: this.getColor(),
                });
              } else {
                this.lineChartOptions.series.push({
                  name: metric.label,
                  data: [+metric.value],
                  color: this.getColor(),
                });
              }
            }
          });
        }
      }
      this.lineChartOptions.series = this.filterSeriesWithAllNullData(this.lineChartOptions.series);
      this.lineChartOptions = { ...this.lineChartOptions };
      this.initSelectedMetricValue();
    });
  }

  onNodeSelect(event: { originalEvent: MouseEvent; node: TreeNode }) {
    this.updateSelectedMetricValues(event);
    this.addToLineChart();
  }

  onNodeUnselect(event: { originalEvent: MouseEvent; node: TreeNode }) {
    this.updateSelectedMetricValues(event);
    this.removeFromLineChart();
  }

  addToLineChart() {
    this.lineChartOptions.series.forEach((serie: any) => {
      if (this.selectedMetricValue.findIndex((metric) => metric.label === serie.name) != -1) {
        serie.showInLegend = true;
        serie.visible = true;
      }
    });
    this.lineChartOptions = { ...this.lineChartOptions };
  }

  removeFromLineChart() {
    this.lineChartOptions.series.forEach((serie: any) => {
      if (this.selectedMetricValue.findIndex((metric) => metric.label === serie.name) == -1) {
        serie.showInLegend = false;
        serie.visible = false;
      }
    });
    this.lineChartOptions = { ...this.lineChartOptions };
  }

  filterSeriesWithAllNullData(series: any[]): any[] {
    return series.filter((s) => !s.data.every((value) => value === null));
  }

  getColor(): string {
    const color = this.colors[this.currentColorIndex];
    this.currentColorIndex = (this.currentColorIndex + 1) % this.colors.length;
    return color;
  }

  editIdentifier(identifier: string) {
    let data: any = {};
    let windowConf = { ...MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.managePeriodIdentifier;
    data.companyId = this.data.company.id;
    data.relatedRule = this.data.relatedRule;
    !this.data.isGlobal ? (data.isEntry = true) : noop();
    data.isGlobal = true;
    data.category = this.selectedCategory;
    data.usedIdentifiers = this.listIdentifiers;
    data.forcedVisibility = this.data.forcedVisibility;
    data.oldIdentifier = identifier;
    let dtos: MetricIdentifiers[] = [];
    this.windowService
      .openWindowDeprecated(
        MetricPeriodAddComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Edit Period Identifier`),
      )
      .then((window: DynamicWindowComponent) => {
        window.onDataChange.subscribe(async (periodIdentifierList) => {
          let periodIdentifier = periodIdentifierList[0];
          periodIdentifier.periodType = periodIdentifier.periodType.toUpperCase();
          if (periodIdentifier.periodType == 'HALF YEAR') {
            periodIdentifier.periodType = 'HALF_YEAR';
          }
          if (periodIdentifier.periodOrDate != undefined) {
            periodIdentifier.periodOrDate = periodIdentifier.periodOrDate.toUpperCase();
          }
          this.metricInstanceService
            .editSpreadsheetIdentifier(this.data.company.id, this.selectedCategory, periodIdentifier, identifier)
            .subscribe(
              () => {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Success,
                  'Identifier Edited',
                  'Success',
                );
                periodIdentifier.identifier = '';
                this.loadMetricsByCompany().subscribe(
                  () => {},
                  () => {
                    this.globalMessageService.customNotificationPopupGenerator(
                      NotificationStatusEnum.Error,
                      'Something went wrong error',
                      'Something went wrong error',
                    );
                  },
                  () => {
                    this.isExcelLikeLoading = false;
                  },
                );
                this.resetTableColumns();
              },
              (error) => {
                const errorMessage = error.status == 400 ? 'Identifier already exists' : 'Something went wrong error';
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Error,
                  'errorMessage',
                  'errorMessage',
                );
              },
            );
        });
      });
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  getDisabledIdentifierKeys(): string[] {
    return this.disabledIdentifiers
      ? [...this.disabledIdentifiers.keys()].filter((metricCategory) =>
          this.permissionService.hasMetricPermission(metricCategory),
        )
      : [];
  }

  getEnableDisableActionLabel(key: string, identifier: any): string {
    return this.isDisabledIdentifier(key, identifier)
      ? `${this.metricsData.ENABLE_IDENTIFIER} ${key}`
      : `${this.metricsData.DISABLE_IDENTIFIER} ${key}`;
  }

  enableDisableIdentifier(category: string, identifier: any, moreOptions: OverlayPanel) {
    const isDisabled = this.isDisabledIdentifier(category, identifier);
    this.confirmationDialogService
      .displayConfirmModal(
        isDisabled ? this.metricsData.ENABLE_CONFIRMATION_MSG : this.metricsData.DISABLE_CONFIRMATION_MSG,
      )
      .subscribe(() => {
        this.metricInstanceService
          .enableDisableIdentifierByCompanyAndCategory(this.data.company.id, category, identifier)
          .pipe(switchMap(() => this.loadMetricsByCompany()))
          .subscribe(() => {
            moreOptions.hide();
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              isDisabled ? this.metricsData.IDENTIFIER_ENABLED_MSG : this.metricsData.IDENTIFIER_DISABLED_MSG,
              'Success',
            );
          });
      });
  }

  isDisabledIdentifier(category: string, identifier: any) {
    const identifiers = this.disabledIdentifiers.get(category);
    return identifiers ? identifiers.includes(identifier) : false;
  }

  private async getDealMetricInfo() {
    this.metricInstanceService.getDealMetricInfo(this.data.id).subscribe((res) => {
      this.dealMetricInfo = Object.assign(new DealMetricInfo(), res);
    });
  }

  private refreshMetricsByCompany() {
    this.loadMetricsByCompany().subscribe(
      () => {},
      () => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Something went wrong error',
          'Something went wrong error',
        );
      },
      () => {
        this.isExcelLikeLoading = false;
      },
    );
  }

  private getCCYButtonsStatusAndCurrencyName() {
    if (this.dealMetricInfo != null) {
      this.isCurrencySelectEnabled =
        this.dealMetricInfo.companyCurrency != null &&
        (this.dealMetricInfo.firstFundCurrency != null || this.dealMetricInfo.secondFundCurrency != null);
      if (!this.isCurrencySelectEnabled) {
        let noLCY = this.dealMetricInfo.companyCurrency != null ? '' : 'Local CCY not found';
        let noFCY =
          this.dealMetricInfo.firstFundCurrency != null && this.dealMetricInfo.secondFundCurrency != null
            ? ''
            : 'Fund CCY not found';
        let jump = noLCY && noFCY ? '\n' : '';
        this.currencySelectTooltip = noLCY + jump + noFCY;
      } else {
        if (this.dealMetricInfo.secondFundCurrency != null) {
          this.currencyTypes = [
            { label: 'Fund 2 Ccy', value: 'fcy2' },
            {
              label: 'Fund 1 Ccy',
              value: 'fcy',
            },
            { label: 'Local Ccy', value: 'lcy' },
          ];
          if (this.dealMetricInfo.firstFundCurrency == null) {
            this.currencyTypes.splice(1, 1);
          }
        }
        this.currencySelectTooltip = 'Select';
      }
      if (this.dealMetricInfo.companyCurrency != null) {
        this.selectedCurrency = 'lcy';
        this.setCurrencyName(this.selectedCurrency);
      }
    }
  }

  private setCurrencyName(ccy: String) {
    if (ccy === 'lcy') {
      this.currencyName = this.dealMetricInfo.companyCurrency?.name;
    } else if (ccy === 'fcy') {
      this.currencyName = this.dealMetricInfo.firstFundCurrency?.name;
    } else if (ccy === 'fcy2') {
      this.currencyName = this.dealMetricInfo.secondFundCurrency?.name;
    }
  }

  private async loadViewParams() {
    this.metricInstanceService.getMetricsCategories().subscribe((res) => {
      res.map((category) => this.categoriesList.push({ label: category.value, value: category }));
    });
    this.templateService.getDecimalParameters().subscribe((res) => {
      this.currencies = res.currencies.map((currency) => {
        return { id: currency.id, value: currency.name };
      });
      this.units = [...res.units];
    });
  }

  private async manageFilterInit() {
    this.metricInstanceService.filter.next(this.filter);
    this.filterForm.valueChanges
      .pipe(
        switchMap((valueChanges) => this.convertFormToFilter(valueChanges)),
        switchMap((res) => this.loadMetricsByCompany()),
      )
      .subscribe(
        () => {},
        () => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Something went wrong error',
            'Something went wrong error',
          );
        },
        () => {
          this.isExcelLikeLoading = false;
        },
      );
    await this.extractFilterParamsByRules();
  }

  private initEntreeDates(res) {
    this.params.entreeDates.splice(0, this.params.entreeDates.length);
    res.entree.map((date) => {
      const label = this.datePipe.transform(date, 'dd/MM/yyyy');
      this.params.entreeDates.push({ label, value: date });
    });
    this.params.entreeDates.push({ label: 'Select from Calendar', value: 'Select from Calendar' });
    if (isNil(this.selectedEntreeDate)) this.selectedEntreeDate = this.params.entreeDates[0];
  }

  private getGroupIndicatorIndexOfTheSpecificMetric() {
    return this.metrics.findIndex((value) => {
      if (!isNil(value.groupIndicator)) {
        return value.groupIndicator.includes('Specific To') && !value.isButton;
      }
    });
  }

  private addMetricGroupAsRow(metrics: any[]) {
    const result = [];
    let group = '';
    let template = '';
    for (let i = 0; i < metrics.length; i++) {
      if (metrics[i].group != group || metrics[i].template != template) {
        group = metrics[i].group;
        if (metrics[i].template != template) {
          template = metrics[i].template;
          result.push({ isTemplateHeader: true, template: metrics[i].template });
        }
        result.push({ groupIndicator: group, group, template: metrics[i].template });
        // this.metrics.splice(index, 0, {groupIndicator: group, group: group});
      }
      result.push(metrics[i]);
    }
    return result;
  }

  private refresh() {
    const getMetricsFunction: Observable<any> = this.data.isGlobal
      ? this.metricInstanceService.getMetricsByCompany(this.data.company.id, this.selectedCategory, this.params)
      : this.metricInstanceService.getEntryMetricsByCompany(this.data.company.id, this.selectedCategory);
    getMetricsFunction.subscribe(
      (res: { excelLikeData: Map<string, MetricValue[]>; entree: any[]; hasSpecificMetrics: boolean }) => {
        this.hasSpecificMetrics = res.hasSpecificMetrics;
        this.initEntreeDates(res);
        const excelLikeData = res.excelLikeData;
        this.metricsMap.forEach((metricDomList, key) => {
          const updatedMetricList: MetricValue[] = excelLikeData[key];
          metricDomList.map((metricDom) => {
            const updatedMetric = updatedMetricList.find((metric) => metric.key == metricDom.key);
            if (!isNil(updatedMetric)) {
              metricDom.value = updatedMetric.value;
              metricDom.mutated = updatedMetric.mutated;
            }
          });
        });
      },
    );
  }

  private getReviewsItems() {
    return [
      {
        label: 'Import Reviews Template',
        icon: 'fa fa-cloud-upload',
        command: () => {
          // this.convert(); this.utils.exportTemplateExcel(this.data.company.id, this.selectedCategory,this.filter);
          this.openAddReviewWindow();
        },
      },
    ];
  }

  private getImportExportItems() {
    let items = [
      {
        label: 'Export table',
        icon: 'fa fa-cloud-download',
        command: () => {
          this.convert();
          this.utils.exportMetrics(this.data.company.id, this.selectedCategory, this.filter);
        },
        visible: this.hasPermission('exportMetrics'),
      },
      {
        label: 'Import',
        icon: 'fa fa-cloud-upload',
        command: () => {
          this.showUploadSection();
        },
        visible: this.hasPermission('importMetric'),
      },
      {
        label: 'Download Template Excel',
        icon: 'fa fa-cloud-download',
        command: () => {
          this.convert();
          this.utils.exportTemplateExcel(this.data.company.id, this.selectedCategory, this.filter);
        },
        visible: true,
      },
    ];
    items = items.filter((item) => item.visible);
    return items;
  }

  private refreshSpecificMetricsButtons() {
    // this.virtualMetrics = this.virtualMetrics.filter(value => !value.isButton);
    // if(this.selectedCategory != 'null' && this.selectedCategory != null){
    //     this.virtualMetrics.push({isButton: true, label: `Add Specific To ${this.data.company.shortName} - ${this.selectedCategory}`});
    // }
  }

  private injectMetric(metricsToAdd: any[], rowData) {
    this.templateService
      .addMetricToTemplateFromExcelLike({
        metricsSchema: metricsToAdd,
        templateGroupPair: { template: rowData.template, group: rowData.group },
      })
      .subscribe((infoList: any[]) => {
        this.getFilterParameters().subscribe();
        const lastMetricIndex = this.getLastMetricIndex(this.metrics, {
          template: rowData.template,
          group: rowData.group,
        });
        infoList.forEach((info) => {
          info.metric = info.label;
          this.metrics.splice(lastMetricIndex, 0, info);
        });
        this.generateNewMetricValueForMap(
          rowData.template,
          infoList.map((info) => info.key),
        );
      });
  }

  // therefore as input I will need templateName and the keys of the new metrics
  private generateNewMetricValueForMap(templateName: string, keys: string[]) {
    let metricValueListToPush = {};
    const templateId = this.params.templates.find((value) => value.name == templateName).id;
    this.metricInstanceService
      .getMetricsByCompanyIdAndTemplateIdAndCategory(this.data.company.id, this.selectedCategory, templateId)
      .subscribe((res) => {
        Object.keys(res.excelLikeData).map((identifier) => {
          metricValueListToPush[identifier] = res.excelLikeData[identifier].filter((metric) =>
            keys.some((key) => metric.key == key),
          );
        });
        this.metricsMap.forEach((metricValueList, identifier) => {
          if (!isNil(metricValueListToPush[identifier])) {
            metricValueListToPush[identifier].forEach((metricValue) => {
              metricValueList.push(metricValue);
            });
          }
        });
        this.loadDataOnScroll(this.lastScrollEvent);
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Metric Added',
          'Success',
        );
      });
  }

  private addEmptyGroups(metrics: any[], emptyGroups: any[]) {
    const templateToGroupList = new Map<string, string[]>();
    emptyGroups.forEach((value) => {
      const dontExist = templateToGroupList.get(value.template) == undefined;
      if (dontExist) {
        templateToGroupList.set(value.template, []);
      }
      templateToGroupList.get(value.template).push(value.group);
    });
    metrics.forEach((value, index) => {
      if (value.isTemplateHeader) {
        const hasEmptyGroups = templateToGroupList.get(value.template) != undefined;
        if (hasEmptyGroups) {
          let added = false;
          for (let i = index + 1; i < this.metrics.length; i++) {
            if (this.metrics[i].isTemplateHeader) {
              templateToGroupList.get(value.template).forEach((group) => {
                this.metrics.splice(i, 0, { groupIndicator: group, group, template: value.template });
              });
              added = true;
              break;
            }
          }
          if (!added) {
            templateToGroupList.get(value.template).forEach((group) => {
              this.metrics.push({ groupIndicator: group, group, template: value.template });
            });
          }
        }
      }
    });
    return metrics;
  }

  // to be encapsulated
  private extractSuggestionListFromTemplateSchema(templateSchema: FormSchema): { key: string; label: string }[] {
    let suggestionTempList: any[] = [];
    templateSchema.components.map((fieldsetSchema) =>
      fieldsetSchema.components
        .filter((schema) => schema.type == 'DECIMAL')
        .map((schema) =>
          suggestionTempList.push({
            suggestion: {
              key: schema.key,
              label: schema.label,
            },
            indicatorGroupLabel: fieldsetSchema.label,
          }),
        ),
    );
    let result: any[] = [];
    suggestionTempList.forEach((suggestion) => {
      if (!this.isUniqueSuggestion(suggestion.suggestion.label, suggestionTempList)) {
        result.push({
          key: suggestion.suggestion.key,
          label: `${suggestion.indicatorGroupLabel} ${suggestion.suggestion.label}`,
        });
      } else {
        result.push({ key: suggestion.suggestion.key, label: suggestion.suggestion.label });
      }
    });
    return result;
  }

  private isUniqueSuggestion(label: string, suggestionList: any[]) {
    return suggestionList.filter((suggestion) => suggestion.suggestion.label == label).length == 1;
  }

  private async loadCategoriesTreeSelect() {
    this.metricInstanceService.getMetricsCategories().subscribe((res) => {
      res.map((category) => this.categoriesTree.push({ label: category.value, children: [] }));
      this.categoriesTree.forEach((category) => {
        if (category.label != 'All') {
          this.metricInstanceService
            .getMetricsByCompany(this.data.company.id, category.label, this.params)
            .subscribe((res) => {
              const excelLikeData = res.excelLikeData;
              let firstYearMetricData = Object.values(excelLikeData)[0] as any[];
              firstYearMetricData.forEach((metric) => {
                if (metric.value != null) {
                  category.children.push({ label: metric.label });
                }
              });
            });
        }
      });
    });
  }

  isFormulaCell(rowData) {
    return rowData?.hasFormula;
  }

  updateSelectedMetricValues(value) {
    let n = value.node;
    let index = this.selectedMetricValue.findIndex((node) => node.label == n.label);
    if (index >= 0) {
      this.selectedMetricValue.splice(index, 1);
      this.selectedMetricValue = [...this.selectedMetricValue];
    } else {
      this.selectedMetricValue = [...this.selectedMetricValue, n];
    }
  }

  copied = false;
  saved = false;

  copyMetrics() {
    const el = document.getElementById('metricsAnalysisContent');
    if (!el) return;

    const text = el.innerText;
    navigator.clipboard
      .writeText(text)
      .then(() => this.showBubble('copied'))
      .catch((err) => console.error(err));
  }
  saveMetrics() {
    const el = document.getElementById('metricsAnalysisContent');
    if (!el) return;

    const text = el.innerText;
    const blob = new Blob([text], { type: 'text/plain;charset=utf-8' });
    const url = window.URL.createObjectURL(blob);

    const a = document.createElement('a');
    a.href = url;
    a.download = 'metrics-analysis.txt';
    a.click();

    window.URL.revokeObjectURL(url);
    this.showBubble('saved');
  }

  private showBubble(type: 'copied' | 'saved') {
    if (type === 'copied') this.copied = true;
    if (type === 'saved') this.saved = true;

    setTimeout(() => {
      if (type === 'copied') this.copied = false;
      if (type === 'saved') this.saved = false;
    }, 1500);
  }
}
