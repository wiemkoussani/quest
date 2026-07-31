import {
  Component,
  OnDestroy,
  OnInit,
  ViewChild,
  AfterViewInit,
  EventEmitter,
  ɵConsole,
  Renderer2,
  ElementRef,
} from '@angular/core';
import { MetricTemplateInstance } from '../../models/MetricTemplateInstance';
import { MetricInstanceService } from '../../services/metric-instance.service';
import { PageQuery } from '../../models/PageQuery';
import { noop, Observable } from 'rxjs';
import { switchMap, tap } from 'rxjs/operators';
import { Table } from 'primeng/table';
import { NotificationStatusEnum, EntityAuditEnum, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import {
  WindowService,
  WindowConfigService,
  DynamicWindowComponent,
  ConfirmationDialogService,
  INTRO_CONFIG_DELIVERABLE,
} from 'window-lib';
import { MEDIUM, TableDirective, AuditComponent } from 'utils-lib';
import { AddMetricTemplateInstanceComponent } from '../add-metric-template-instance/add-metric-template-instance.component';
import { SubSink } from 'subsink';
import { TitleCasePipe } from '@angular/common';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { TemplateService } from '../../services/template.service';
import { isNil } from 'lodash';
import { Template } from '../../models/template';
import { saveAs } from 'file-saver';
import { TableUtil } from 'src/app/utils/models/table-util';
import { TableConfig } from '../../metric.config';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';
import { OverlayPanel } from 'primeng/overlaypanel';
import { UntypedFormBuilder } from '@angular/forms';
import { formControlProperty } from 'src/app/utils/models/table/form-control-property';
import { FilterCalculatorService } from 'src/app/utils/services/table/filterCalculator';
import { MetricListFilter } from '../../models/metricsListFilter';
import { SearchService } from 'src/app/utils/services/search.service';
import { Sidebar } from 'primeng/sidebar';
import { TableColumnVisibilityModifier } from 'src/app/utils/services/table/table-column-visibility-modifier.service';

@Component({
  selector: 'app-metric-template-instance',
  templateUrl: './metric-template-instance-list.component.html',
  styleUrls: ['./metric-template-instance-list.component.css'],
  providers: [MetricInstanceService],
})
export class MetricTemplateInstanceListComponent extends AuditComponent implements OnInit, OnDestroy, AfterViewInit {
  @ViewChild('table', { read: Table, static: true }) table: Table;
  @ViewChild('fileUpload') fileUpload: ElementRef;

  mode: EventEmitter<any> = new EventEmitter<any>();
  data: any;
  initialPage: PageQuery = new PageQuery(1, 20, 0);
  currentPage: PageQuery = new PageQuery(1, 20, 0);
  metricList: MetricTemplateInstance[] = [];
  totalRecords: number;
  selectedCategory: any = null;
  categoriesList: any[] = [];
  subs = new SubSink();
  companies: string;
  entryField: boolean = false;
  templates: Template[] = [];
  importFile: any;
  progressValue: number = 0;
  randomId: string;
  selectedTemplates: Template[] = [];
  templateImport: boolean = false;
  metricAddLabel: string = 'Add Metric';
  hasUpdateAccess: boolean = true;
  tableDirective: TableDirective;
  tableUtil: TableUtil;
  items = [];
  itemsGlobalList = [];
  filterElement: boolean = false;
  currentSavedSearchName = '';
  totalOfFilteredElements = 0;
  metricsCategoriesList: any[] = [];
  dealRelated: boolean = false;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  constructor(
    private translateService: TranslateService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private titleCasePipe: TitleCasePipe,
    private metricInstanceService: MetricInstanceService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private permissionService: PermissionService,
    private confirmationDialogService: ConfirmationDialogService,
    private templateService: TemplateService,
    public featureToggleService: FeatureToggleService,
    private fb: UntypedFormBuilder,
    private filterCalculatorService: FilterCalculatorService,
    public searchService: SearchService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
  ) {
    super(sharedService);
    this.randomId = this.generateRandomString();
  }
  filterForm = this.fb.group({ companies: [[]], categories: [[]], dates: [[]] });
  formControlProperties: formControlProperty[] = [
    { name: 'companies', isPresent: false, value: 'Companies', content: [], field: 'name' },
    { name: 'categories', isPresent: false, value: 'Categories', content: [], field: 'name' },
    { name: 'dates', isPresent: false, value: 'Dates', content: [], field: 'value' },
  ];
  ngOnInit() {
    this.initButtons();
    this.setMetricCompany(this.data?.company);
    this.setMetricCategory(this.data?.preselectedCategory);
    this.getMetricsCategories()
      .toPromise()
      .then((res) => {
        this.metricsCategoriesList = res;
        this.categoriesList = [{ label: 'All', value: null }];
        if (res != null) {
          res.map((catg) => this.categoriesList.push({ label: catg.value, value: catg }));
        }
      });
    this.tableUtil = new TableUtil(
      this.fetchMetricData,
      this.metricInstanceService.getActiveMetricsTableColumns,
      null,
      TableConfig.getFieldMapping(),
    );
    this.getTemplates();
  }

  getTemplates() {
    if (this.data != null && this.data.company) {
      this.metricInstanceService.setFields(this.data.company.id, this.selectedCategory, this.entryField);
    } else {
      this.metricInstanceService.setFields(null, this.selectedCategory, false);
    }
    this.templateService.getAllTemplates().subscribe((res) => {
      this.templates = [...res];
    });
  }

  fetchMetricData = (requestedPage: PageQuery) => {
    const fetchFunction = this.isMetricDataNull()
      ? this.metricInstanceService.getMetricsPage
      : this.metricInstanceService.getMetricsPageByCompany;

    return fetchFunction(requestedPage, this.selectedCategory);
  };

  setPage(data, index) {
    data.map((metric) => {
      this.metricList[index] = metric;
      index++;
    });
  }

  getPageNumber(firstIndex): number {
    return firstIndex / 20 + 1;
  }

  addMetric() {
    let windowConf = { ...MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.addMetric;
    let data = {
      metric: new MetricTemplateInstance(),
      company: null,
      context: 'ADD',
      category: null,
      documentSource: this.data?.documentSource,
      relatedToEntity: this.data?.relatedToEntity,
    };
    !isNil(this.data) ? (data.company = this.data.company) : noop();
    data.category = this.selectedCategory;
    this.windowService
      .openWindowDeprecated(
        AddMetricTemplateInstanceComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Add new Metric`),
      )
      .then((window: DynamicWindowComponent) =>
        window.onDataChange.subscribe((res) => {
          this.updateView(window);
        }),
      );
  }

  editMetric(metric: MetricTemplateInstance) {
    let windowConf = { ...MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.addMetric;
    let data: any = {
      metric,
      company: null,
      context: 'EDIT',
      category: null,
      documentSource: this.data?.documentSource,
      relatedToEntity: this.data?.relatedToEntity,
    };
    if (metric) {
      data = { ...data, isReadOnlyAccessRights: !this.isMetricEditable(metric) };
    }
    !isNil(this.data) ? (data.company = this.data.company) : noop();
    data.category = this.selectedCategory;
    this.windowService
      .openWindowDeprecated(
        AddMetricTemplateInstanceComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Edit Metric`),
      )
      .then((window: DynamicWindowComponent) =>
        window.onDataChange.subscribe((res) => {
          this.updateView(window);
        }),
      );
  }

  viewHistory(metric: MetricTemplateInstance) {
    const title = 'Revisions';
    const data = { entity: metric, entityName: EntityAuditEnum.METRIC, company: null, category: null };
    !isNil(this.data) ? (data.company = this.data.company) : noop();
    data.category = this.selectedCategory;
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  updateView(window: DynamicWindowComponent) {
    this.tableDirective.reloadPage();
  }

  deleteMetric(id: number) {
    this.confirmationDialogService.displayConfirmModal('Do you want really to delete this metric').subscribe(() => {
      this.metricInstanceService.deleteMetric(id).subscribe();
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Metric had been successfully deleted',
        'Success',
      );
    });
  }

  changeMetricCategory(category) {
    if (!isNil(this.selectedCategory)) this.selectedCategory = category.value;
    isNil(this.selectedCategory)
      ? (this.metricAddLabel = 'Add Metric')
      : (this.metricAddLabel = `Add ${this.selectedCategory}`);
    isNil(this.data) || (!isNil(this.data) && !this.data.isNotPorfolioSubMenu)
      ? this.metricInstanceService.setFields(this.data?.company?.id, this.selectedCategory, false)
      : this.metricInstanceService.setFields(this.data.company.id, this.selectedCategory, this.entryField);
    this.tableDirective.reloadTable();
  }

  setMetricCategory(category) {
    if (!isNil(this.data) && !this.data.isNotPorfolioSubMenu && !isNil(category)) {
      this.selectedCategory = category.value;
      this.metricInstanceService.setFields(this.data?.company?.id, this.selectedCategory, false);
      if (this.selectedCategory) {
        this.filterForm.get('categories')?.setValue([category]);
      }
      this.filterForm.get('categories')?.disable();
    }
  }

  setMetricCompany(company) {
    if (this.dealRelated) this.filterForm.get('companies')?.setValue([company]);
  }

  hasPermission(operation: string) {
    return this.permissionService.hasPermission(operation);
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  onFileChange(event) {
    this.importFile = event.target.files[0];
    this.progressValue = 0;
  }

  deleteImportFile() {
    this.importFile = undefined;
    this.progressValue = 0;
  }

  importUploadedFile() {
    this.templateService.importMetricsFromExcelFile(this.importFile, this.selectedCategory, null).subscribe(() => {
      this.progressValue = 100;
    });
  }

  exportTemplates() {
    this.metricInstanceService.exportMetricTemplateLayout(this.selectedTemplates).subscribe((res) => {
      this.metricInstanceService.downloadFile(res['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, 'MetricTemplates.xls');
      });
    });
  }

  cancelTemplateExport() {
    this.selectedTemplates = [];
    this.templateImport = !this.templateImport;
  }

  getMetricsCategories() {
    return this.metricInstanceService.getMetricsCategories().pipe(tap((res) => {}));
  }

  downloadFile(fileId, fileName) {
    this.metricInstanceService.downloadFile(fileId).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, fileName);
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        '`Document had been downloaded`',
        'Success',
      );
    });
  }

  setStyle(event) {
    this.categoriesList.map((item) => {
      if (this.categoriesList.indexOf(item) == event.index) {
        item.styleClass = 'categories';
      } else {
        item.styleClass = '';
      }
    });
  }

  editDblClickEventHandler(metric) {
    this.hasUpdateAccessOperation() ? this.editMetric(metric) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  debugging() {
    console.log(this.metricList);
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('METRICS.EXPORT_METRIC_TEMPLATES').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-cloud-download',
        visible: this.hasPermission('exportMetrics'),
        command: () => {
          this.templateImport = !this.templateImport;
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('METRICS.IMPORT').toPromise(),
          tooltipPosition: 'top',
        },
        disabled: this.importFile == undefined,
        icon: 'fa fa-cloud-upload',
        visible: this.hasPermission('importMetric'),
        command: () => {
          this.importUploadedFile();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('METRICS.EXCEL_FILE').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-plus-circle',
        visible: true,
        command: () => {
          this.fileUpload.nativeElement.click();
        },
      },
    ];
    this.itemsGlobalList = [
      {
        tooltipOptions: {
          tooltipLabel: 'column modifier',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fas fa-glasses',
        command: () =>
          this.tableColumnVisibilityModifier
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.PORTFOLIO_METRICS)
            .subscribe(),
      },
    ];
    this.itemsGlobalList = this.itemsGlobalList.filter((item) => item.visible);
    this.items = this.items.filter((item) => item.visible);
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  isMetricViewable(metric) {
    return metric.permissionLevel > 1;
  }

  isMetricEditable(metric) {
    return metric.permissionLevel > 2;
  }

  isMetricDeletable(metric): boolean {
    return metric.permissionLevel === 4;
  }

  private isMetricDataNull(): boolean {
    return this.data == null || this.data.company == null || (!isNil(this.data) && !this.data.isNotPorfolioSubMenu);
  }

  private generateRandomString() {
    return `_${Math.random().toString(36).substr(2, 9)}`;
  }
  showFilter() {
    this.filterElement = !this.filterElement;
  }
  private updateSavedSearchInfoName(name: string) {
    this.currentSavedSearchName = name;
  }

  private updateQTableFilter(metricFilter: MetricListFilter) {
    this.metricInstanceService.metricsFilter.next(metricFilter);
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  private reloadTable() {
    this.tableDirective.reloadPage();
  }

  filterMetrics() {
    let rawFilter = this.filterForm.value;
    let formattedFilter = {
      ...rawFilter,
      companies: rawFilter.companies?.map((c: any) => c.id) ?? [],
      categories: rawFilter.categories?.map((cat: any) => cat.id) ?? [],
    };

    this.updateQTableFilter(new MetricListFilter(formattedFilter));
    this.reloadTable();
    this.updateFilterCounter();
    this.closeSideBar();
  }

  resetFilter() {
    this.cleanForm();
    this.updateQTableFilter(new MetricListFilter(null));
    this.updateFilterCounter();
    this.reloadTable();
    this.closeSideBar();
  }

  closeSideBar() {
    this.filterElement = false;
  }

  private cleanForm() {
    this.filterForm.patchValue({ companies: [], categories: [], dates: [] });
  }

  isCategoryPreselected(): boolean {
    return !isNil(this.data) && !isNil(this.data?.preselectedCategory);
  }
}
