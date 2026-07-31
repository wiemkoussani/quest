import { Component, Input, NgModule, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { UntypedFormBuilder, FormsModule, ReactiveFormsModule } from '@angular/forms';

import {
  SearchDirectiveModule,
  FroalaDirectiveModule,
  InputValidationDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
} from 'utils-lib';
import { CommonModule } from '@angular/common';
import { noop, Observable, of, Subject } from 'rxjs';
import { switchMap, tap } from 'rxjs/operators';
import { MetricInstanceService } from '../../services/metric-instance.service';
import { isNil, isUndefined } from 'lodash';
import { MetricValue } from '../../models/metric-value';
import { MessageService, SelectItem } from 'primeng/api';
import { MetricsTypeEnum } from '../../models/Enumerations/metric.type.enum';
import { WindowService, ConfirmationDialogService, WindowConfigService } from 'window-lib';
import { TemplateService } from '../../services/template.service';
import { MetricFilterParams } from '../../models/metric-filter-params';
import { MetricFilter } from '../../models/metric-filter';
import { Table, TableModule } from 'primeng/table';
import { MetricIdentifiers } from '../../models/metric-identifiers';
import { ScenarioPeriod } from '../../models/scenario-period';
import { PeriodTypeEnum } from '../../models/Enumerations/period-type.enum';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { ToastModule } from 'primeng/toast';
import { DeliverableTaskService } from '../../services/deliverable-task.service';
import { MetricExcelLikeUtilsService } from '../../services/metric-excel-like-utils.service';
import { MetricMapReadAtPipe } from '../../pipes/metric-map-read-at.pipe';
import { DeliverablesModule } from '../../deliverables.module';
import { OverlayPanel, OverlayPanelModule } from 'primeng/overlaypanel';
import { DomHandler } from 'primeng/dom';
import { ToggleButtonModule } from 'primeng/togglebutton';
import { SplitButtonModule } from 'primeng/splitbutton';
import { MultiSelectModule } from 'primeng/multiselect';
import { MenubarModule } from 'primeng/menubar';
import { ToolbarModule } from 'primeng/toolbar';
import { TooltipModule } from 'primeng/tooltip';
import { ProgressBarModule } from 'primeng/progressbar';
import { SelectButtonModule } from 'primeng/selectbutton';
import { CalendarModule } from 'primeng/calendar';
import { PaginatorModule } from 'primeng/paginator';
import { RadioButtonModule } from 'primeng/radiobutton';
import { CheckboxModule } from 'primeng/checkbox';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { FieldsetModule } from 'primeng/fieldset';
import { InputTextModule } from 'primeng/inputtext';
import { ButtonModule } from 'primeng/button';
import { SidebarModule } from 'primeng/sidebar';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TextInputAutocompleteModule } from 'form-builder-lib';

interface EmptyMandatoryFieldsLocation {
  identifier: string;
  metric: string;
  template: string;
}

@Component({
  selector: 'q-metric-excel-like',
  templateUrl: './metric-excel-like.component.html',
  styleUrls: ['./metric-excel-like.component.css'],
})
export class MetricExcelLikeComponent implements OnInit {
  @ViewChild('templateSchemaViewContainerRef', { read: ViewContainerRef, static: true })
  templateSchemaViewContainerRef: ViewContainerRef;
  @ViewChild('addId', { read: ViewContainerRef, static: true }) addId: ViewContainerRef;
  @ViewChild('MetricsTable', { static: false }) table: Table;
  @ViewChild('op', { static: true }) op: OverlayPanel;
  @ViewChild('container', { read: ViewContainerRef, static: false }) container: ViewContainerRef;
  @Input() deliverableTaskInstanceId: number = null;
  @Input() isGlobal: boolean = true;
  @Input() data: any = {};
  @Input() states = new Subject<any>();

  categoriesList: SelectItem[] = [];
  selectedCategory: any = null;
  filter: MetricFilter;
  isFilterOpened: boolean = true;
  displaySearch: boolean = false;

  headers: any[] = [];
  metrics: any[] = [];
  metricsMap: Map<string, MetricValue[]> = new Map();
  suggestions: any[];
  units: any[];
  currencies: any[];
  params: MetricFilterParams;
  emptyTable: Boolean = true;
  ID: string;
  excelMode: Boolean = true;
  listIdentifiers: string[] = [];
  scenarioPeriod: ScenarioPeriod = new ScenarioPeriod();
  displayFilterAtEntry: boolean = false;
  definitions: any[];
  definition: any;
  recalculated: boolean = false;
  filterForm = this.formBuilder.group({
    templates: [[]],
    scenarios: [[]],
    years: [[]],
    periodicity: [[]],
  });
  previousFilterState: Map<string, any[]> = new Map<string, any[]>([
    ['templates', []],
    ['scenarios', []],
    ['years', []],
    ['periodicity', []],
  ]);
  crossFormulaMetricList: MetricValue[] = [];
  existedTemplates: any[] = [];
  allInvalidCells: string[] = [];
  selectedTemplate: {};
  NAVIGATION_DIRECTION = NAVIGATION_DIRECTION;
  formulaRecalculated: boolean = true;
  isExcelLikeLoading: boolean = false;

  constructor(
    private metricInstanceService: MetricInstanceService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private templateService: TemplateService,
    private globalMessageService: GlobalMessageService,
    private formBuilder: UntypedFormBuilder,
    private domHandler: DomHandler,
    private deliverableTaskService: DeliverableTaskService,
    private metricMapReadAtPipe: MetricMapReadAtPipe,
    private utils: MetricExcelLikeUtilsService,
  ) {
    this.params = new MetricFilterParams();
    this.filter = new MetricFilter();
    this.ID = MetricExcelLikeUtilsService.generateID();
  }

  async ngOnInit() {
    this.states.asObservable().subscribe((request) => {
      if (request == 'request excel-like states') {
        this.metricInstanceService
          .getEmptyMandatoryFieldsByTaskInstanceId(this.deliverableTaskInstanceId, this.selectedCategory)
          .subscribe((res: EmptyMandatoryFieldsLocation[]) => {
            const response: any = {};
            if (res.length == 0) {
              response.header = 'valid';
            } else {
              response.header = 'invalid';
            }
            this.states.next(response);
          });
      }
    });
    this.isExcelLikeLoading = true;
    if (!this.data.isGlobal) {
      this.isFilterOpened = false;
    }
    await this.loadViewParams();

    await this.manageFilterInit();
  }

  loadMetricsByCompany(): Observable<any> {
    let getMetricsFunction = this.metricInstanceService.getDeliverableTaskInstancesMetricsByTaskInstanceId(
      this.deliverableTaskInstanceId,
      this.selectedCategory,
    );
    return getMetricsFunction.pipe(
      tap((result) => {
        this.headers = [];
        this.metrics = [];
        this.listIdentifiers = [];
        this.metricsMap.clear();
        Object.keys(result).forEach((key) => {
          !this.data.isGlobal ? this.getAllExistedTemplates(result[key]) : noop();
          this.metricsMap.set(key, result[key]);
          this.listIdentifiers.push(key);
          const colMetrics: MetricValue[] = result[key];
          this.crossFormulaMetricList = [
            ...this.crossFormulaMetricList,
            ...colMetrics.filter((metric) => MetricExcelLikeUtilsService.hasCrossFormula(metric)),
          ];
        });
        //  this.crossFormulaMetricList.map((formulaMetric) => {
        //     this.metricInstanceService.updateMetricFormula(formulaMetric).subscribe(
        //         (res) => {
        //            this.crossFormulaMetricList.find(metric => metric.key == formulaMetric.key).value = res.value;
        //         }
        //      );
        //  });

        this.createTableSchema();
        this.formatFields();
        this.emptyTable = this.metrics.length == 0;
        this.emptyTable ? (this.headers = []) : noop();
      }),
    );
  }

  async extractFilterParamsByRules() {
    await this.getFilterParameters().toPromise();
    this.metricInstanceService.filter.next(this.filter);
    console.log({ params: this.params.templates });
    console.log({ data: this.data });
    if (this.data.step == 'After Validation' || this.data.step == 'Validation')
      this.params.templates = this.params.templates.filter((template) =>
        this.data.deliverableTemplateList.some((t) => t.id === template.id),
      );

    if (this.params.templates.length > 0) {
      this.filter.templates.push(this.params.templates[0]);
      this.selectedTemplate = this.params.templates[0];
      await this.loadMetricsByCompany().subscribe(
        () => {
          if (!this.emptyTable && !this.data.isGlobal) {
            this.displayFilterAtEntry = true;
          }
        },
        () => {},
        () => {
          this.isExcelLikeLoading = false;
        },
      );
    }
  }

  getFilterParameters() {
    let rootObs: Observable<any> = this.data.isGlobal
      ? this.metricInstanceService.getEntryMetricParams(this.data.company.id)
      : this.deliverableTaskService.getMetricParams(this.deliverableTaskInstanceId, this.selectedCategory);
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

  changeMetricCategory() {
    this.isExcelLikeLoading = true;
    this.metrics = [];
    if (!isNil(this.selectedCategory)) {
      this.selectedCategory = this.selectedCategory.value;
    }
    this.filterForm.controls['templates'].patchValue([]);
    this.filterForm.controls['scenarios'].patchValue([]);
    this.filterForm.controls['years'].patchValue([]);
    this.filterForm.controls['periodicity'].patchValue([]);
    this.setPreviousFilterState();
    this.filter = new MetricFilter();
    this.extractFilterParamsByRules();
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

  createTableSchema() {
    let index: number = 0;
    console.log(this.metricsMap);
    this.headers = Array.from(this.metricsMap.keys()).filter((key) => key != '');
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
            metric: metric.label,
            duplicate: false,
            dataId: metric.templateDataId,
            period: key,
            hasFormula: metric.hasFormula,
            group: metric.group,
            key: metric.key,
            definitions: metric.definitions,
            required: metric.required,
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
              metric: metric.label,
              duplicate: true,
              dataId: metric.templateDataId,
              period: key,
              hasFormula: metric.hasFormula,
              group: metric.group,
              key: metric.key,
              definitions: metric.definitions,
              required: metric.required,
            };
            this.metrics.push(rowObj);
          }
        }
      });
    });
  }

  getNgModel(rowData, header) {
    return this.metricMapReadAtPipe.transform(this.metricsMap, rowData, header);
  }

  search(event: any, rowData, header) {
    let aux: any[] = this.getNgModel(rowData, header).suggestions.filter((opt) =>
      opt.toLowerCase().includes(event.query.toLowerCase()),
    );
    this.suggestions = [...aux];
  }

  searchUnit(rowData, header) {
    this.getNgModel(rowData, header).currencyUnit
      ? (this.suggestions = [...this.currencies])
      : (this.suggestions = [...this.units]);
  }

  recalculateFormula(event, rowData, header) {
    event.stopPropagation();
    console.log(event);
    if (MetricExcelLikeUtilsService.hasCrossFormula(this.getNgModel(rowData, header))) {
      this.crossFormulaMetricList[this.crossFormulaMetricList.indexOf(this.getNgModel(rowData, header))].mutated =
        false;
    }

    let clone: MetricValue = null;
    const metricValue = isNil(clone) ? this.getNgModel(rowData, header) : clone;
    this.allInvalidCells = this.allInvalidCells.filter((el) => el != rowData.key + header);
    metricValue.mutated = false;
    this.metricInstanceService.updateMetricFormula(this.getNgModel(rowData, header)).subscribe((res) => {
      console.log(res);

      this.metricsMap.get(header)[this.metricsMap.get(header).indexOf(this.getNgModel(rowData, header))].mutated =
        res.mutated;

      if (MetricExcelLikeUtilsService.hasCrossFormula(this.getNgModel(rowData, header))) {
        this.crossFormulaMetricList.find(
          (metric) => metric.key == this.getNgModel(rowData, header).key && metric.mutated == false,
        ).value = res.value;
      } else {
        this.metricsMap.get(header)[this.metricsMap.get(header).indexOf(this.getNgModel(rowData, header))].value =
          res.value;
      }
      this.loadMetricsByCompany().subscribe(() => {});
    });
  }

  setNgModel(rowData, header, event) {
    if (MetricExcelLikeUtilsService.hasCrossFormula(this.getNgModel(rowData, header))) {
      this.crossFormulaMetricList[this.crossFormulaMetricList.indexOf(this.getNgModel(rowData, header))].mutated =
        false;
    }

    ![MetricsTypeEnum.YES_NO, MetricsTypeEnum.DATE].includes(this.getNgModel(rowData, header).format)
      ? (this.getNgModel(rowData, header).value = event)
      : noop();
    let clone: MetricValue = null;
    if (this.getNgModel(rowData, header).format == MetricsTypeEnum.DATE) {
      this.getNgModel(rowData, header).value = event;
      clone = Object.assign(new MetricValue(), this.getNgModel(rowData, header));
      clone.value.setHours(23, 0, 0, 0);
      clone.value = JSON.stringify(clone.value).substring(1, JSON.stringify(clone.value).length - 1);
    }
    if (this.getNgModel(rowData, header).format == MetricsTypeEnum.YES_NO) {
      this.getNgModel(rowData, header).value = event;
    }
    if (this.getNgModel(rowData, header).format == MetricsTypeEnum.DECIMAL) {
      this.getNgModel(rowData, header).value =
        this.getNgModel(rowData, header).value == null ? null : this.getNgModel(rowData, header).value;
    }
    const metricValue = isNil(clone) ? this.getNgModel(rowData, header) : clone;
    if (
      metricValue.required &&
      (metricValue.value == null || (metricValue.value == '' && metricValue.key.includes('TEXT')))
    ) {
      this.allInvalidCells.push(rowData.key + header);
    } else {
      console.log(event);

      this.allInvalidCells = this.allInvalidCells.filter((el) => el != rowData.key + header);
      if (metricValue.hasFormula) {
        metricValue.mutated = true;
      }
      console.log(this.data.company.id);
      metricValue.companyId = this.data.company.id;
      console.log(metricValue);
      this.metricInstanceService.saveMetricValue(metricValue).subscribe((_) => {});
    }
  }

  refresh() {
    this.loadMetricsByCompany().subscribe(() => {});
  }

  setNgModelUnit(rowData, header, event, index) {
    this.getNgModel(rowData, header).unit = event;
    this.metricInstanceService.saveMetricUnit(this.getNgModel(rowData, header)).subscribe();
  }

  clear(rowData, header, index) {
    this.metricInstanceService.saveMetricValue(this.getNgModel(rowData, header)).subscribe((_) => {});
  }

  convertFormToFilter = (formValue: any): Observable<MetricFilter> => {
    this.filter.templates = [...formValue.templates];
    this.filter.scenario = [...formValue.scenarios];
    this.filter.years = [...formValue.years];
    let periods: PeriodTypeEnum[] = [];
    formValue.periodicity.map((periodObj) => {
      periods.push(periodObj.value);
    });
    this.filter.periodicity = [...periods];
    this.metricInstanceService.filter.next(this.filter);
    return of(null);
  };

  async onTemplateChange(event) {
    this.selectedTemplate = this.params.templates[event.index];
    this.filter.templates.pop();
    this.filter.templates.push(this.params.templates[event.index]);
    await this.loadMetricsByCompany().subscribe(
      () => {
        if (!this.emptyTable && !this.data.isGlobal) {
          this.displayFilterAtEntry = true;
        }
      },
      () => {},
      () => {
        this.isExcelLikeLoading = false;
      },
    );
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
            isNil(
              this.filterForm.controls['scenarios'].value.find((scenario) => scenario.id == targetRule.scenario.id),
            )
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

  onItemCancel(item: SelectItem, field: string) {
    let selectedItems: any[] = this.filterForm.controls[field].value;
    if (selectedItems.indexOf(item) != -1) {
      selectedItems.splice(selectedItems.indexOf(item), 1);
    }
    this.filterForm.controls[field].patchValue([...selectedItems]);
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

  hasMetricsByPeriod(period: string) {
    return this.metricsMap.get(period).length != 0 && period.length != 0;
  }

  onPaste(event, header, index) {
    let clipboardData = event.clipboardData;
    let pastedText: string = clipboardData.getData('text');
    let values: string[] = pastedText.trim().split('\n');
    //console.log(values)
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
          isNil(entriesMap.get(index))
            ? entriesMap.set(index, [valueObj])
            : entriesMap.get(index).push(valueObj);
        }
      });
    });
    entriesMap.forEach((values, key) => {
      values.map((value) => {
        let targetCol = this.headers[col + value.index];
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
          this.metricInstanceService
            .saveMetricValue(isNil(clone) ? this.getNgModel(this.metrics[row + key], targetCol) : clone)
            .subscribe((_) => {
              //console.log('metric updated')
            });
        }
      });
    });
  }

  onKeyTab(col: number, row: number, event?) {
    let htmlElement: HTMLElement = undefined;
    let rowDebut: number = row + 1;
    while (isUndefined(htmlElement) && col <= this.listIdentifiers.length) {
      for (let i = rowDebut; i < this.metrics.length; i++) {
        if (
          (!isNil(this.getNgModel(this.metrics[i], this.headers[col]).value) && isUndefined(htmlElement)) ||
          (!isNil(this.getNgModel(this.metrics[i], this.headers[col]).templateDataId) &&
            isUndefined(htmlElement))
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
          if (
            !isNil(this.getNgModel(this.metrics[rowDebut], this.headers[i]).templateDataId) &&
            isUndefined(eltTd)
          ) {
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
          if (
            !isNil(this.getNgModel(this.metrics[rowDebut], this.headers[i]).templateDataId) &&
            isUndefined(eltTd)
          ) {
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

  removePeriod(period: string) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this period ?').subscribe(() => {
      let identifier: MetricIdentifiers = new MetricIdentifiers();
      identifier.category = this.selectedCategory;
      identifier.identifier = period;
      this.metricInstanceService
        .hidePeriod(this.data.company.id, this.selectedCategory, identifier)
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

  getRowGroupLength() {
    return this.data.isGlobal || (!this.data.isGlobal && !this.headers.includes('At Entry'))
      ? this.headers.length + 1
      : this.headers.length + 1;
  }

  getMetricsCategories() {
    return this.metricInstanceService.getMetricsCategories().pipe(tap((res) => console.log(res)));
  }

  clearFilter(filterLabel: string) {
    this.filterForm.controls[filterLabel].patchValue([]);
    this.previousFilterState.set(filterLabel, []);
  }

  setPreviousFilterState() {
    this.previousFilterState.set('templates', [...this.filterForm.controls['templates'].value]);
    this.previousFilterState.set('scenarios', [...this.filterForm.controls['scenarios'].value]);
    this.previousFilterState.set('periodicity', [...this.filterForm.controls['periodicity'].value]);
  }

  toggle(event, entity: any) {
    this.setDefinition(entity);
    console.log(this.definition);
    this.op.toggle(event);
  }

  setDefinition(entity: any) {
    this.definitions =
      isNil(entity.definitions) ||
      (!isNil(entity.definitions) && entity.definitions.length == 0)
        ? null
        : entity.definitions;
    this.definition = this.definitions.find((def) => def.definition != null && def.definition != '');
    if (this.definitions.filter((def) => def.definition != '').length > 1) {
      this.definition.multipleLang = true;
    }
  }

  hasDefinition(rowData: any): boolean {
    if (rowData.definitions == null) {
      return false;
    }
    return rowData.definitions.length > 0;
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

  closeSideBar() {
    this.isFilterOpened = false;
  }

  private async loadViewParams() {
    await this.metricInstanceService.getMetricsCategories().subscribe((res) => {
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
        switchMap(() => this.loadMetricsByCompany()),
      )
      .subscribe(() => {
        this.isExcelLikeLoading = false;
      });
    await this.extractFilterParamsByRules();
  }

}

enum NAVIGATION_DIRECTION {
  UP = 'UP',
  RIGHT = 'RIGHT',
  DOWN = 'DOWN',
  LEFT = 'LEFT',
}

@NgModule({
  declarations: [MetricExcelLikeComponent],
  imports: [
    AutoCompleteModule,
    SearchDirectiveModule,
    TextInputAutocompleteModule,
    FormsModule,
    CommonModule,
    ButtonModule,
    TableModule,
    FroalaViewModule,
    FroalaDirectiveModule,
    InputTextModule,
    FieldsetModule,
    ReactiveFormsModule,
    ToastModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    DialogModule,
    CheckboxModule,
    InputValidationDirectiveModule,
    PaginatorModule,
    RadioButtonModule,
    OverlayPanelModule,
    NumberFormatDirectiveModule,
    TextInputAutocompleteModule,
    CalendarModule,
    NumberFormatDirectiveModule,
    SelectButtonModule,
    ProgressBarModule,
    TooltipModule,
    ToolbarModule,
    NumberFormatPipeModule,
    MenubarModule,
    MultiSelectModule,
    SplitButtonModule,
    ToggleButtonModule,
    DeliverablesModule,
    SidebarModule,
  ],
  providers: [MetricMapReadAtPipe],
  exports: [MetricExcelLikeComponent],
})
export class MetricExcelLikeModule {}
