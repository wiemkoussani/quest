import { Component, ComponentFactoryResolver, Input, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { noop, Observable, of } from 'rxjs';
import { switchMap, tap } from 'rxjs/operators';
import { isNil } from 'lodash';
import { MessageService, SelectItem } from 'primeng/api';
import { OverlayPanel } from 'primeng/overlaypanel';
import { Table } from 'primeng/table';
import { UntypedFormBuilder } from '@angular/forms';
import { MetricInstanceService } from '../../../services/metric-instance.service';
import { MetricValue } from '../../../models/metric-value';
import { TemplateService } from '../../../services/template.service';
enum MetricsTypeEnum {
  DECIMAL = 'DECIMAL',
  DATE = 'DATE',
  SELECTION = 'SELECTION',
  TEXT = 'TEXT',
  YES_NO = 'YES_NO',
}
enum PeriodTypeEnum {
  MONTH = 'MONTH',
  QUARTER = 'QUARTER',
  HALF_YEAR = 'HALF_YEAR',
  ANNUAL = 'ANNUAL',
}
class MetricFilterParams {
  templates: any[];
  scenarios: Parameter[];
  years: SelectItem[];
  periodicity: SelectItem[];
  templateItems: SelectItem[];
  scenarioItems: SelectItem[];

  constructor() {
    this.templates = [];
    this.scenarios = [];
    this.years = [];
    this.periodicity = [];
    this.templateItems = [];
    this.scenarioItems = [];
    Object.keys(PeriodTypeEnum).map((key) => {
      let label = key.toLowerCase().replace('_', ' ');
      this.periodicity.push({
        label: `${label[0].toUpperCase()}${label.substring(1)}`,
        value: PeriodTypeEnum[key],
      });
    });
    for (let i = 2020; i > 2010; i--) {
      this.years.push({ label: i.toString(), value: i });
    }
  }
}
class Parameter {
  id: number;
  value: string;
  active: boolean;

  constructor(id: number, value: string, active: boolean) {
    this.id = id;
    this.value = value;
    this.active = active;
  }
}
class ScenarioPeriod {
  scenario: any;
  periodOrDate: string;
  periodType: string = null;
  exactDate: Date;
  value: string;
  year: number;
  identifier: string;
  yearType: string;

  constructor() {}

  public initializeEntryOrExit(identifier: string) {
    this.identifier = identifier;
    this.exactDate = null;
    this.value = null;
    this.periodType = null;
    this.year = null;
  }

  public initializeDatePeriod() {
    this.value = null;
    this.periodType = null;
    this.year = null;
  }
  convertTitleCaseToEnum(period: ScenarioPeriod) {
    this.periodOrDate = isNil(period.periodOrDate)
      ? null
      : period.periodOrDate.replace(' ', '_').toUpperCase();
    this.scenario = period.scenario;
    this.periodType = isNil(period.periodType) ? null : period.periodType.replace(' ', '_').toUpperCase();
    this.yearType = isNil(period.yearType) ? null : period.yearType.replace(' ', '_').toUpperCase();
    this.value = period.value;
    this.year = period.year;
    this.exactDate = period.exactDate;
    this.identifier = period.identifier;
  }
}

class MetricFilter {
  templates: any[];
  scenario: Parameter[];
  years: number[];
  periodicity: PeriodTypeEnum[];
  yearsObj: any[];
  periodicityObj: any[];

  constructor() {
    this.templates = [];
    this.scenario = [];
    this.years = [];
    this.periodicity = [];
    this.yearsObj = [];
    this.periodicityObj = [];
  }
}
@Component({
  selector: 'app-excel-like-metrics-edit-only',
  templateUrl: './excel-like-metrics-edit-only.component.html',
  styleUrls: ['./excel-like-metrics-edit-only.component.css'],
  providers: [MessageService],
})
export class ExcelLikeMetricsEditOnlyComponent implements OnInit {
  @ViewChild('templateSchemaViewContainerRef', { read: ViewContainerRef, static: true })
  templateSchemaViewContainerRef: ViewContainerRef;
  @ViewChild('addId', { read: ViewContainerRef, static: true }) addId: ViewContainerRef;
  @ViewChild('MetricsTable', { static: true }) table: Table;
  @ViewChild('op', { static: true }) op: OverlayPanel;
  @ViewChild('container', { read: ViewContainerRef, static: true })
  container: ViewContainerRef;
  totalRecords: number;
  selectedCategory: any = null;
  categoriesList: SelectItem[] = [];
  companies: string;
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
  atEntryMetrics: boolean = false;
  listIdentifiers: string[] = [];
  scenarioPeriod: ScenarioPeriod = new ScenarioPeriod();
  associatedPeriod: string[] = [];
  associatedScenario: Parameter[] = [];
  defaultPeriod = false;
  defaultScenario = false;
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
  previousFilterState: Map<string, any[]> = new Map<string, any[]>([
    ['templates', []],
    ['scenarios', []],
    ['years', []],
    ['periodicity', []],
  ]);
  crossFormulaMetricList: MetricValue[] = [];
  allInvalidCells: string[] = [];
  data: any = {};
  constructor(
    private metricInstanceService: MetricInstanceService,
    private templateService: TemplateService,
    private fb: UntypedFormBuilder,
    private componentFactoryResolver: ComponentFactoryResolver,
  ) {
    this.params = new MetricFilterParams();
    this.filter = new MetricFilter();
    this.ID = this.generateID();
  }
  async ngOnInit() {
    if (!this.data.isGlobal) this.displayFilter = false;
    await this.getMetricsCategories()
      .toPromise()
      .then((res) => {
        this.categoriesList = [{ label: 'All', value: null }];
        if (!isNil(res)) res.map((catg) => this.categoriesList.push({ label: catg.value, value: catg }));
      });
    this.metricInstanceService.filter.next(this.filter);
    this.loadMetricsByCompany().subscribe((res) => {
      if (!this.emptyTable && !this.data.isGlobal) this.displayFilterAtEntry = true;
    });
    this.getDecimalParameter();
    this.extractFilterParamsByRules();
    this.filterForm.valueChanges
      .pipe(
        switchMap((valueChanges) => this.convertFormToFilter(valueChanges)),
        switchMap((res) => this.loadMetricsByCompany()),
      )
      .subscribe(() => {});
  }
  loadMetricsByCompany(): Observable<any> {
    let rootObs: Observable<any> = this.data.isGlobal
      ? this.metricInstanceService.getMetricsByCompany(this.data.company.id, this.selectedCategory)
      : this.metricInstanceService.getEntryMetricsByCompany(this.data.company.id, this.selectedCategory);
    return rootObs.pipe(
      tap((result) => {
        // console.log(result);
        this.headers = [];
        this.metrics = [];
        this.listIdentifiers = [];
        this.metricsMap.clear();
        Object.keys(result).forEach((key) => {
          this.metricsMap.set(key, result[key]);
          this.listIdentifiers.push(key);
          const colMetrics: MetricValue[] = result[key];
          this.crossFormulaMetricList = [
            ...this.crossFormulaMetricList,
            ...colMetrics.filter((metric) => this.hasCrossFormula(metric)),
          ];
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
    await this.getFilterParameters().toPromise().then();
    await this.getMetricRule(this.data.company.id)
      .toPromise()
      .then((rules) => {
        if (rules.templatePeriods.length != 0) {
          rules.templatePeriods.map((rule) => {});
        }
        this.setAssociatePeriod();
      });
  }

  getFilterParameters() {
    const rootObs: Observable<any> = this.data.isGlobal
      ? this.metricInstanceService.getMetricParams(this.data.company.id, this.selectedCategory)
      : this.metricInstanceService.getEntryMetricParams(this.data.company.id);
    return rootObs.pipe(
      tap((res1) => {
        this.metricInstanceService.getScenariosVisibility().subscribe((res2: any[]) => {
          this.params = new MetricFilterParams();
          this.params.templates = [...res1.templates];
          const visibleScenarios = res1.scenario.filter((scenario) =>
            res2.find((visibleScenario) => visibleScenario.id == scenario.id),
          );
          this.params.scenarios = visibleScenarios;
          res1.templates.map((template) => {
            this.params.templateItems.push({
              label: template.name,
              value: template,
            });
          });
          res1.scenario.map((scenario) => {
            this.params.scenarioItems.push({
              label: scenario.value,
              value: scenario,
            });
          });
        });
      }),
    );
    // .subscribe();
  }

  formatFields() {
    this.metricsMap.forEach((metrics) => {
      metrics
        .filter((metric) => metric.format == MetricsTypeEnum.DATE && !isNil(metric.value))
        .map((metric) => (metric.value = new Date(metric.value)));
    });
  }
  changeMetricCategory() {
    // console.log(this.selectedCategory)
    if (!isNil(this.selectedCategory)) this.selectedCategory = this.selectedCategory.value;
    this.filterForm.controls['templates'].patchValue([]);
    this.filterForm.controls['scenarios'].patchValue([]);
    this.filterForm.controls['years'].patchValue([]);
    this.filterForm.controls['periodicity'].patchValue([]);
    this.setPreviousFilterState();
    this.filter = new MetricFilter();
    this.extractFilterParamsByRules();
    this.metricInstanceService.filter.next(this.filter);
    this.loadMetricsByCompany().subscribe();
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
  }

  getNgModel(rowData, header, index) {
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

  search(event: any, rowData, header, index) {
    let aux: any[] = this.getNgModel(rowData, header, index).suggestions.filter((opt) =>
      opt.toLowerCase().includes(event.query.toLowerCase()),
    );
    this.suggestions = [...aux];
  }
  clear(rowData, header, index) {}
  resetFilter() {
    this.filter = new MetricFilter();
    this.metricInstanceService.filter.next(this.filter);
    this.loadMetricsByCompany().subscribe();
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
  onTemplateChange(event) {
    //console.log(event)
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
            isNil(
              this.filterForm.controls['templates'].value.find((template) => template.id == targetRule.template.id),
            )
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
    const selectedItems: any[] = this.filterForm.controls[field].value;
    if (selectedItems.indexOf(item) != -1) selectedItems.splice(selectedItems.indexOf(item), 1);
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
  generateID() {
    return Math.random().toString(36).substr(2, 9);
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
  getRowGroupLength() {
    return this.headers.length + 1;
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
  setAssociatePeriod() {
    if (!this.data.isGlobal) {
      this.scenarioPeriod.identifier = 'At Entry';
      this.scenarioPeriod.periodOrDate = 'AT_ENTRY';
      this.atEntryMetrics = true;
    } else {
      this.data.relatedRule.map((choice) => {
        if (choice.period != null) this.associatedPeriod.push(choice.period);
        else if (choice.period == null) this.defaultPeriod = true;
        if (choice.scenario != null) this.associatedScenario.push(choice.scenario);
        else if (choice.scenario == null) this.defaultScenario = true;
      });
      if (this.defaultPeriod || this.data.forcedVisibility == true)
        this.associatedPeriod = ['Month', 'Quarter', 'Half year', 'Annual'];
      else if (this.associatedPeriod.length > 1) {
        this.associatedPeriod.filter((period, index) => this.associatedPeriod.indexOf(period) === index);
      }
      this.associatedPeriod = this.associatedPeriod.filter(
        (period, index) => this.associatedPeriod.indexOf(period) === index,
      );

      if (this.defaultScenario || this.data.forcedVisibility == true) this.associatedScenario = [];
      else if (this.associatedScenario.length > 1)
        this.associatedScenario = this.associatedScenario.filter(
          (elem, index, self) =>
            self.findIndex((t) => {
              return t.id === elem.id;
            }) === index,
        );
    }

    if (this.associatedScenario != null) {
      let scenarios: Parameter[] = [...this.associatedScenario];
      this.associatedScenario = [...scenarios];
    } else {
      this.associatedScenario = [];
    }
    let periods: string[] = [];
    if (this.associatedPeriod.length != 0) this.associatedPeriod.map((per) => periods.push(per));
    this.associatedPeriod = periods;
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
    if (rowData.definitions == null) return false;
    return rowData.definitions.length > 0;
  }
  onMouseWheel() {
    if (this.op.overlayVisible) {
      this.op.hide();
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
}
