import { Component, Input, NgModule, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { UntypedFormBuilder, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { SearchDirectiveModule } from 'src/app/utils/directives/search.directive';
import { TextInputAutocompleteModule } from 'form-builder-lib';
import { CommonModule } from '@angular/common';
import { noop, Observable, of } from 'rxjs';
import { switchMap, tap } from 'rxjs/operators';
import { MetricInstanceService } from './services/metric-instance.service';
import { isNil, isUndefined } from 'lodash';
import { MetricValue } from './models/metric-value';
import { SelectItem } from 'primeng/api';
import { MetricsTypeEnum } from './models/Enumerations/metric.type.enum';
import { WindowService, ConfirmationDialogService, WindowConfigService } from 'window-lib';
import { TemplateService } from './services/template.service';
import { MetricFilterParams } from './models/metric-filter-params';
import { MetricFilter } from './models/metric-filter';
import { Table, TableModule } from 'primeng/table';
import { MetricIdentifiers } from './models/metric-identifiers';
import { ScenarioPeriod } from './models/scenario-period';
import { Parameter } from 'src/app/utils/models/parameter';
import { PeriodTypeEnum } from './models/Enumerations/period-type.enum';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { FroalaDirectiveModule } from 'src/app/utils/directives/froala.directive';
import { ToastModule } from 'primeng/toast';
import { NumberFormatDirectiveModule } from 'src/app/utils/directives/number-format.directive';
import { DeliverableTaskService } from '../../services/deliverable-task.service';
import { NumberFormatPipeModule } from 'utils-lib';
import { InputValidationDirectiveModule } from '../../directives/input-validation.directive';
import { MetricExcelLikeUtilsService } from '../../services/metric-excel-like-utils.service';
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
import { OverlayPanel, OverlayPanelModule } from 'primeng/overlaypanel';
import { RadioButtonModule } from 'primeng/radiobutton';
import { PaginatorModule } from 'primeng/paginator';
import { CheckboxModule } from 'primeng/checkbox';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { FieldsetModule } from 'primeng/fieldset';
import { InputTextModule } from 'primeng/inputtext';
import { ButtonModule } from 'primeng/button';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from '../../services/global-message.service';

@Component({
  selector: 'q-metric-excel-like',
  templateUrl: './metric-excel-like.component.html',
  styleUrls: ['./metric-excel-like.component.css'],
})
export class MetricExcelLikeComponent implements OnInit {
  @ViewChild('templateSchemaViewContainerRef', { read: ViewContainerRef, static: true })
  templateSchemaViewContainerRef: ViewContainerRef;
  @ViewChild('MetricsTable') table: Table;
  @ViewChild('op', { static: true }) op: OverlayPanel;
  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  @Input() delivrableTaskInstanceId: number = null;
  @Input() isGlobal: boolean = true;
  @Input() data: any = {};
  selectedCategory: any = null;
  categoriesList: SelectItem[] = [];
  displayFilter: boolean = true;
  headers: any[] = [];
  metrics: any[] = [];
  metricsMap: Map<string, MetricValue[]> = new Map();
  suggestions: any[];
  units: any[];
  currencies: any[];
  params: MetricFilterParams;
  filter: MetricFilter;
  emptyTable: Boolean = true;
  ID: string;
  excelMode: Boolean = true;
  listIdentifiers: string[] = [];
  scenarioPeriod: ScenarioPeriod = new ScenarioPeriod();
  displayFilterAtEntry: boolean = false;
  definitions: any[];
  definition: any;
  filterForm = this.fb.group({
    templates: [[]],
    scenarios: [[]],
    years: [[]],
    periodicity: [[]],
  });
  leftButtonVisible: boolean = false;
  rightButtonVisible: boolean = true;
  previeusFilterState: Map<string, any[]> = new Map<string, any[]>([
    ['templates', []],
    ['scenarios', []],
    ['years', []],
    ['periodicity', []],
  ]);
  crossFormulaMetricList: MetricValue[] = [];
  existedTemplates: any[] = [];
  allInvalidCells: string[] = [];
  selectedTemplate: {};
  constructor(
    private metricInstanceService: MetricInstanceService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private templateService: TemplateService,
    private globalMessageService: GlobalMessageService,
    private fb: UntypedFormBuilder,
    private deliverableTaskService: DeliverableTaskService,
  ) {
    this.params = new MetricFilterParams();
    this.filter = new MetricFilter();
    this.ID = this.generateID();
  }

  async ngOnInit() {
    this.data.isGlobal = this.isGlobal;
    this.isSpinnerVisible = true;
    if (!this.data.isGlobal) this.displayFilter = false;
    await this.getMetricsCategories()
      .toPromise()
      .then((res) => {
        this.categoriesList = [{ label: 'All', value: null }];
        if (!isNil(res)) res.map((catg) => this.categoriesList.push({ label: catg.value, value: catg }));
      });
    this.metricInstanceService.filter.next(this.filter);
    // await this.loadMetricsByCompany().subscribe(res=>{if(!this.emptyTable && !this.data.isGlobal) this.displayFilterAtEntry = true});
    this.getDecimalParameter();
    this.extractFilterParamsByRules();
    this.filterForm.valueChanges
      .pipe(
        switchMap((valueChanges) => this.convertFormToFilter(valueChanges)),
        switchMap((res) => this.loadMetricsByCompany()),
      )
      .subscribe(() => {
        this.isSpinnerVisible = false;
      });

    // this.insertScenarioPeriodComponent();
  }

  loadMetricsByCompany(): Observable<any> {
    let rootObs: Observable<any> = this.data.isGlobal
      ? this.metricInstanceService.getMetricsByCompany(this.data.company.id, this.selectedCategory)
      : this.metricInstanceService.getEntryMetricsByCompany(this.data.company.id, this.selectedCategory);
    if (!isNil(this.delivrableTaskInstanceId))
      rootObs = this.metricInstanceService.getDeliverableTaskInstancesMetricsByTaskInstanceId(
        this.delivrableTaskInstanceId,
        this.selectedCategory,
      );
    return rootObs.pipe(
      tap((result) => {
        if (result.excelLikeData != null) result = result.excelLikeData;
        // console.log(result);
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
            ...colMetrics.filter((metric) => this.hasCrossFormula(metric)),
          ];
          console.log(this.crossFormulaMetricList);
        });
        this.crossFormulaMetricList.map((formulaMetric) => {
          this.metricInstanceService.updateMetricFormula(formulaMetric).subscribe((res) => {
            this.crossFormulaMetricList.find((metric) => metric.key == formulaMetric.key).value = res.value;
          });
        });

        this.createTableSchema();
        this.formatFields();
        this.emptyTable = this.metrics.length == 0;
        this.emptyTable ? (this.headers = []) : noop();
      }),
    );
  }

  private hasCrossFormula(metric) {
    return metric.formulaMembersKeys.some((key) => key.indexOf('$CrossFormula(') !== -1);
  }

  async extractFilterParamsByRules() {
    await this.getFilterParameters().toPromise();
    this.metricInstanceService.filter.next(this.filter);
    if (this.params.templates.length > 0) {
      this.filter.templates.push(this.params.templates[0]);
      this.selectedTemplate = this.params.templates[0];
      await this.loadMetricsByCompany().subscribe(
        (res) => {
          if (!this.emptyTable && !this.data.isGlobal) this.displayFilterAtEntry = true;
        },
        (error1) => {},
        () => {
          this.isSpinnerVisible = false;
        },
      );
    }
  }

  getFilterParameters() {
    let rootObs: Observable<any> = this.data.isMetricsList
      ? this.metricInstanceService.getMetricParams(this.data.company.id, this.selectedCategory)
      : this.deliverableTaskService.getMetricParams(this.delivrableTaskInstanceId, this.selectedCategory);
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
    this.isSpinnerVisible = true;
    this.metrics = [];
    // console.log(this.selectedCategory)
    if (!isNil(this.selectedCategory)) this.selectedCategory = this.selectedCategory.value;
    this.filterForm.controls['templates'].patchValue([]);
    this.filterForm.controls['scenarios'].patchValue([]);
    this.filterForm.controls['years'].patchValue([]);
    this.filterForm.controls['periodicity'].patchValue([]);
    this.setPreviousFilterState();
    this.filter = new MetricFilter();
    this.extractFilterParamsByRules();
    // this.metricInstanceService.filter.next(this.filter);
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
    var metricsByTemplate: Map<string, string[]> = new Map();
    var groupsByTemplate: Map<string, string[]> = new Map();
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
    // console.log(this.metrics)
  }

  getNgModel(rowData, header) {
    if (rowData.duplicate) {
      return this.metricsMap
        .get(header)
        .filter(
          (metric) =>
            metric.label == rowData.metric && metric.template == rowData.template && metric.group == rowData.group,
        ).length != 0
        ? this.metricsMap
            .get(header)
            .filter(
              (metric) =>
                metric.label == rowData.metric && metric.template == rowData.template && metric.group == rowData.group,
            )[0]
        : new MetricValue();
    }
    return this.metricsMap
      .get(header)
      .filter(
        (metric) =>
          metric.label == rowData.metric && metric.template == rowData.template && metric.group == rowData.group,
      ).length != 0
      ? this.metricsMap
          .get(header)
          .filter(
            (metric) =>
              metric.label == rowData.metric && metric.template == rowData.template && metric.group == rowData.group,
          )[0]
      : new MetricValue();
  }

  search(event: any, rowData, header) {
    let aux: any[] = this.getNgModel(rowData, header).suggestions.filter((opt) =>
      opt.toLowerCase().includes(event.query.toLowerCase()),
    );
    this.suggestions = [...aux];
    //console.log(this.suggestions)
  }
  searchUnit(rowData, header, index) {
    this.getNgModel(rowData, header).currencyUnit
      ? (this.suggestions = [...this.currencies])
      : (this.suggestions = [...this.units]);
  }

  setNgModel(rowData, header, event) {
    if (!this.data.edit) return;
    //console.log({event: event});//console.log({header: header});//console.log({rowData: rowData});
    ![MetricsTypeEnum.YES_NO, MetricsTypeEnum.DATE].includes(this.getNgModel(rowData, header).format)
      ? (this.getNgModel(rowData, header).value = event)
      : noop();
    let clone: MetricValue = null;
    if (this.getNgModel(rowData, header).format == MetricsTypeEnum.DATE) {
      clone = Object.assign(new MetricValue(), this.getNgModel(rowData, header));
      clone.value.setHours(23, 0, 0, 0);
      clone.value = JSON.stringify(clone.value).substring(1, JSON.stringify(clone.value).length - 1);
    }
    if (this.getNgModel(rowData, header).format == MetricsTypeEnum.DECIMAL)
      this.getNgModel(rowData, header).value =
        this.getNgModel(rowData, header).value == null ? null : this.getNgModel(rowData, header).value;
    const metricValue = isNil(clone) ? this.getNgModel(rowData, header) : clone;
    console.log(JSON.parse(JSON.stringify(metricValue)));
    console.log(rowData);
    console.log(header);
    console.log();
    console.log(metricValue.required);
    console.log(metricValue.value == null);
    console.log(metricValue.value == '');
    console.log(metricValue.value != 0);
    if (metricValue.hasFormula) {
      metricValue.mutated = true;
    }
    if (
      metricValue.required &&
      (metricValue.value == null || (metricValue.value == '' && metricValue.key.includes('TEXT')))
    ) {
      this.allInvalidCells.push(rowData.key + header);
    } else {
      this.allInvalidCells = this.allInvalidCells.filter((el) => el != rowData.key + header);
      this.metricInstanceService.saveMetricValue(metricValue).subscribe((_) => {
        //console.log('metric updated');
        console.log(this.metricsMap.get(header));

        let formulaToBeUpdated = this.metricsMap
          .get(header)
          .filter((metric) => metric.formulaMembersKeys.includes(this.getNgModel(rowData, header).key));
        formulaToBeUpdated = [...formulaToBeUpdated, ...this.crossFormulaMetricList];
        formulaToBeUpdated.map((formulaMetric) => {
          this.metricInstanceService.updateMetricFormula(formulaMetric).subscribe((res) => {
            if (this.hasCrossFormula(formulaMetric)) {
              this.crossFormulaMetricList.find((metric) => metric.key == formulaMetric.key).value = res.value;
            } else {
              this.metricsMap.get(header)[this.metricsMap.get(header).indexOf(formulaMetric)].value = res.value;
            }
          });
        });
      });
    }
  }
  recalculateFormula(event, rowData, header) {
    event.stopPropagation();
    console.log(event);

    let clone: MetricValue = null;
    const metricValue = isNil(clone) ? this.getNgModel(rowData, header) : clone;
    this.allInvalidCells = this.allInvalidCells.filter((el) => el != rowData.key + header);
    metricValue.mutated = false;

    this.metricInstanceService.updateMetricFormula(this.getNgModel(rowData, header)).subscribe((res) => {
      this.metricsMap.get(header)[this.metricsMap.get(header).indexOf(this.getNgModel(rowData, header))].mutated =
        res.mutated;

      if (MetricExcelLikeUtilsService.hasCrossFormula(this.getNgModel(rowData, header))) {
        this.crossFormulaMetricList.find((metric) => metric.key == this.getNgModel(rowData, header).key).value =
          res.value;
      } else {
        this.metricsMap.get(header)[this.metricsMap.get(header).indexOf(this.getNgModel(rowData, header))].value =
          res.value;
      }
    });
  }
  setNgModelUnit(rowData, header, event) {
    this.getNgModel(rowData, header).unit = event;
    this.metricInstanceService.saveMetricUnit(this.getNgModel(rowData, header)).subscribe((_) => {
      //console.log('metric updated')
    });
  }

  clear(rowData, header) {
    this.metricInstanceService.saveMetricValue(this.getNgModel(rowData, header)).subscribe((_) => {
      //console.log('metric updated')
    });
  }
  convertFormToFilter = (formValue: any): Observable<MetricFilter> => {
    //console.log('convert')
    this.filter.templates = [...formValue.templates];
    this.filter.scenario = [...formValue.scenarios];
    this.filter.years = [...formValue.years];
    var periods: PeriodTypeEnum[] = [];
    formValue.periodicity.map((periodObj) => {
      periods.push(periodObj.value);
    });
    this.filter.periodicity = [...periods];
    this.metricInstanceService.filter.next(this.filter);
    return of(null);
  };
  isSpinnerVisible: boolean = false;

  onTemplateChange(event) {
    if (!event.option) return;
    console.log(this.data.relatedRule);
    this.isSpinnerVisible = true;
    this.metrics = [];
    //console.log(event)
    if (
      !isNil(this.data.relatedRule) &&
      this.previeusFilterState.get('templates').length < this.filterForm.controls['templates'].value.length
    ) {
      event.option.map((template) => {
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
    this.filter.templates = [];
    this.filter.templates.push(event.option);
    this.loadMetricsByCompany().subscribe(() => (this.isSpinnerVisible = false));
  }

  onScenarioChange(event) {
    if (
      !isNil(this.data.relatedRule) &&
      this.previeusFilterState.get('scenarios').length < this.filterForm.controls['scenarios'].value.length
    ) {
      //console.log("i'm in 5354535")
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
    if (selectedItems.indexOf(item) != -1) selectedItems.splice(selectedItems.indexOf(item), 1);
    this.filterForm.controls[field].patchValue([...selectedItems]);
  }

  onPeriodicityChange(event) {
    if (
      !isNil(this.data.relatedRule) &&
      this.previeusFilterState.get('periodicity').length < this.filterForm.controls['periodicity'].value.length
    ) {
      event.value.map((period) => {
        this.data.relatedRule
          .filter(
            (rule) => rule.period == `${period.value[0]}${period.value.substr(1).toLowerCase().replace('_', ' ')}`,
          )
          .map((targetRule) => {
            var scen = this.filterForm.controls['scenarios'].value.find(
              (scenario) => scenario.id == targetRule.scenario.id,
            );
            isNil(scen) ? delete targetRule.scenario['type'] : noop();
            var per = this.filterForm.controls['templates'].value.find(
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
    var history: string = null;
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

  getDecimalParameter() {
    this.templateService.getDecimalParameters().subscribe((res) => {
      let currencies: { id: number; value: string }[] = [];
      res.currencies.map((currency) => {
        currencies.push({ id: currency.id, value: currency.name });
      });
      this.currencies = [...currencies];
      this.units = [...res.units];
    });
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
          isNil(entriesMap.get(index)) ? entriesMap.set(index, [valueObj]) : entriesMap.get(index).push(valueObj);
        }
      });
    });
    entriesMap.forEach((values, key) => {
      values.map((value) => {
        let targetCol = this.headers[col + value.index];
        if (!isNil(this.getNgModel(this.metrics[row + key], targetCol))) {
          if (this.getNgModel(this.metrics[row + key], targetCol).format == MetricsTypeEnum.DATE) {
            var dateParts = value.value.split('/');
            var dateObject = new Date(+dateParts[2], +dateParts[1] - 1, +dateParts[0]);
            this.getNgModel(this.metrics[row + key], targetCol).value = dateObject;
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

  generateID() {
    return Math.random().toString(36).substr(2, 9);
  }
  onKeyTab(col: number, row: number, event?) {
    let eltTd: HTMLElement = undefined;
    let unitSelected: Boolean = false;
    if (!isNil(event)) unitSelected = true;
    let rowDebut: number = row + 1;
    while (isUndefined(eltTd) && col <= this.listIdentifiers.length) {
      for (let i = rowDebut; i < this.metrics.length; i++) {
        if (
          (!isNil(this.getNgModel(this.metrics[i], this.headers[col]).value) && isUndefined(eltTd)) ||
          (!isNil(this.getNgModel(this.metrics[i], this.headers[col]).templateDataId) && isUndefined(eltTd))
        ) {
          eltTd = document.getElementById(`td-${this.ID}-${col}-${i}`);
          eltTd.click();
          break;
        }
      }
      col++;
      rowDebut = 0;
      if (!isUndefined(eltTd)) break;
    }
    /*     if(unitSelected &&  this.getNgModel(this.metrics[row],this.headers[col],row).unit != null && this.getNgModel(this.metrics[row],this.headers[col],row).mutable){
               event.stopPropagation();
            }else{
                 this.table.editingCell = eltTd;
              } */
    this.table.editingCell = eltTd;
  }

  navigate(col: number, row: number, direction: NAVIGATION_DIRECTION, event?) {
    let eltTd: HTMLElement = undefined;
    let hasUnit: Boolean = false;
    let mutable: Boolean = false;
    let format: MetricsTypeEnum = null;
    let unitSelected: boolean = false;
    if (!isNil(event)) unitSelected = true;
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
      /*       if(hasUnit &&  mutable && unitSelected){
              event.stopPropagation();
            }else{ */
      this.table.editingCell = eltTd;
      //}
      setTimeout(() => {
        if (format == MetricsTypeEnum.DECIMAL) {
          DomHandler.invokeElementMethod(
            hasUnit
              ? this.table.editingCell.firstElementChild.firstElementChild.firstElementChild.firstElementChild
              : this.table.editingCell.firstElementChild.firstElementChild,
            'focus',
          );
        } else if (format == MetricsTypeEnum.SELECTION || format == MetricsTypeEnum.DATE) {
          DomHandler.invokeElementMethod(
            this.table.editingCell.firstElementChild.firstElementChild.firstElementChild.firstElementChild,
            'focus',
          );
        } else if (format == MetricsTypeEnum.YES_NO) {
          DomHandler.invokeElementMethod(
            this.table.editingCell.firstElementChild.firstElementChild.firstElementChild.firstElementChild
              .firstElementChild.firstElementChild,
            'focus',
          );
        }
      }, 50);
    }
  }

  removePeriod(period: string) {
    //console.log(period)
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this period ?').subscribe(() => {
      let identifier: MetricIdentifiers = new MetricIdentifiers();
      identifier.category = this.selectedCategory;
      identifier.identifier = period;
      //console.log(identifier)
      this.metricInstanceService
        .deleteMetricPeriod(this.data.company.id, this.selectedCategory, identifier)
        .pipe(switchMap((_) => this.loadMetricsByCompany()))
        .subscribe(() => {
          //console.log("period deleted")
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
  generateYearsFilter(startYear: number): SelectItem[] {
    let res: SelectItem[] = [];
    let y = startYear;
    for (let i = 0; i < 10; i++) {
      res.push({ label: (y - i).toString(), value: y - i });
      // y--;
    }
    return res;
  }
  nextPageYearsFilter() {
    if (this.rightButtonVisible) {
      this.params.years = this.generateYearsFilter(this.params.years[this.params.years.length - 1].value - 1);
      this.leftButtonVisible = true;
      if (this.params.years.find((year) => year.value == 1972)) this.rightButtonVisible = false;
    }
  }
  previousPageYearsFilter() {
    if (this.leftButtonVisible) {
      this.params.years = this.generateYearsFilter(this.params.years[0].value + 10);
      if (this.params.years[0].value == new Date().getFullYear()) this.leftButtonVisible = false;
      if (!this.rightButtonVisible) this.rightButtonVisible = true;
    }
  }

  clearFilter(filterLabel: string) {
    this.filterForm.controls[filterLabel].patchValue([]);
    this.previeusFilterState.set(filterLabel, []);
  }

  setPreviousFilterState() {
    const arr = [];
    arr.push(this.filterForm.controls['templates'].value);
    this.previeusFilterState.set('templates', arr);
    this.previeusFilterState.set('scenarios', [...this.filterForm.controls['scenarios'].value]);
    this.previeusFilterState.set('periodicity', [...this.filterForm.controls['periodicity'].value]);
  }
  toggle(event, entity: any) {
    this.setDefinition(entity);
    console.log(this.definition);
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
    if (rowData.definitions == null) return false;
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
      if (this.existedTemplates.indexOf(metric.template) < 0) this.existedTemplates.push(metric.template);
    });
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
    TableModule,
    TableModule,
  ],
  exports: [MetricExcelLikeComponent],
})
export class MetricExcelLikeModule {}
