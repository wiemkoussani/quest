import { Component, OnInit, ViewChild } from '@angular/core';
import { SearchService } from '../../../utils/services/search.service';
import { ComparatorService } from '../../services/comparator.service';
import { isNil } from 'lodash';
import { noop, Observable } from 'rxjs';
import { ComparatorFilter } from '../../models/comparator-filter';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import * as Highcharts from 'highcharts';
import { Chart } from 'highcharts';
import { Window, WindowService, WindowConfigService } from 'window-lib';
import { SaveDialogComponent } from './components/save-dialog/save-dialog.component';
import { COMPARATOR_SAVE_DIALOG_CONFIG } from '../../config/tasks-config';
import { ComparatorConfiguration } from '../../models/comparator-configuration';
import { IndicatorBloc } from '../../models/indicator-bloc';
import { PortalComparatorBloc } from '../../models/Portal-comparator-bloc';
import { OperationBloc } from '../../models/operation-bloc';
import { ComparatorChart } from '../../models/comparator-chart';
import { TranslateService } from '@ngx-translate/core';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';

@Component({
  selector: 'app-deliverable-comparator',
  templateUrl: './deliverable-comparator.component.html',
  styleUrls: ['./deliverable-comparator.component.css'],
})
export class DeliverableComparatorComponent extends Window implements OnInit {
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;

  companiesList = [];
  comparatorFilter: any = { companies: [], funds: [], countries: [], sectors: [] };
  draggedMetric: any;
  columns: any[] = [];
  yAxisTitle: string = 'drop y values here';
  xAxisTitle: string = 'drop x values here';
  chartSeries: any[] = [];
  metricValues: any[][] = [];
  displayChooseValue: boolean = false;
  multipleValues = [];
  chosenValue: number;
  rowIndex: number;
  columnIndex: number;
  showChart: boolean = false;
  xAxisSet: boolean = false;
  yAxisSet: boolean = false;
  chartInstance: Highcharts.Chart;
  Highcharts: typeof Highcharts = Highcharts;
  chartConstructor: string = 'chart';
  chartOptions = {
    chart: {
      type: 'scatter',
      zoomType: 'xy',
    },
    accessibility: {
      description: '',
    },
    title: {
      text: '',
    },
    subtitle: {
      text: '',
    },
    xAxis: {
      title: {
        enabled: true,
        text: '',
      },
      startOnTick: true,
      endOnTick: true,
      showLastLabel: true,
    },
    yAxis: {
      title: {
        text: '',
      },
    },
    plotOptions: {
      scatter: {
        marker: {
          radius: 5,
          states: {
            hover: {
              enabled: true,
              lineColor: 'rgb(100,100,100)',
            },
          },
        },
        states: {
          hover: {
            marker: {
              enabled: false,
            },
          },
        },
        tooltip: {
          headerFormat: '<b>{point.name}</b><br>',
          pointFormat: '<b>{point.name}</b><br> {point.x} , {point.y} ',
        },
      },
    },
    series: [
      {
        name: 'Values By Company',
        color: 'rgba(235, 110, 31,.5)',
        data: [
          {
            name: 'Point 1',
            color: 'rgba(235, 110, 31,.5)',
            x: 2,
            y: 2,
          },
          {
            name: 'Point 2',
            color: 'rgba(235, 110, 31,.5)',
            x: 5,
            y: 5,
          },
        ],
      },
    ],
  };
  updateFromInput: boolean;
  types: any[] = [];
  headers: any;
  configuration: ComparatorConfiguration = new ComparatorConfiguration();
  public searchCompanies: (word: string) => Observable<any>;
  public searchFunds: (word: string) => Observable<any>;

  constructor(
    private searchService: SearchService,
    private comparatorService: ComparatorService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private translateService: TranslateService,
  ) {
    super();
    this.translateService.get('TABLE').subscribe((res) => {
      this.headers = res;
    });
    this.searchCompanies = searchService.searchCompanies;
    this.searchFunds = searchService.searchFunds;
    this.types = [
      { label: this.headers.INDICATOR, value: 'indicator' },
      { label: 'Ratio', value: 'ratio' },
      { label: 'Difference', value: 'difference' },
      { label: 'Variation', value: 'variation' },
    ];
    this.columns = [
      { type: this.headers.INDICATOR },
      { type: this.headers.INDICATOR },
      {
        type: '',
        firstMetricIdentifier: this.headers.FIRST_METRIC,
        firstMetricSet: false,
        secondMetricIdentifier: this.headers.SECOND_METRIC,
        secondMetricSet: false,
      },
    ];
  }

  async ngOnInit() {
    console.log(this.data);
    if (!isNil(this.data.config)) {
      this.configuration.id = this.data.config.id;
      this.configuration.name = this.data.config.name;
      this.comparatorFilter.companies = [...this.data.config.companies];
      this.comparatorFilter.funds = [...this.data.config.funds];
      this.data.config.sectorsGICS.map((id) => {
        this.comparatorFilter.sectors.push({ id });
      });
      this.data.config.countries.map((id) => {
        this.comparatorFilter.countries.push({ id });
      });
      let filter = new ComparatorFilter();
      !isNil(this.comparatorFilter.countries)
        ? this.comparatorFilter.countries.map((country) => filter.countries.push(country.id))
        : noop();
      !isNil(this.comparatorFilter.companies)
        ? this.comparatorFilter.companies.map((company) => filter.companies.push(company.id))
        : noop();
      !isNil(this.comparatorFilter.funds)
        ? this.comparatorFilter.funds.map((fund) => filter.funds.push(fund.id))
        : noop();
      !isNil(this.comparatorFilter.sectors)
        ? this.comparatorFilter.sectors.map((sector) => filter.sectors.push(sector.id))
        : noop();
      await this.comparatorService
        .getCompanies(this.data.type, filter)
        .toPromise()
        .then((res) => {
          this.companiesList = res.filter((entry) =>
            this.data.config.filteredCompanies.some((company) => company.id == entry.company.id),
          );
          this.companiesList.map(() => {
            this.chartSeries.push([]);
            this.metricValues.push([]);
          });
          console.log('done');
        });
      this.columns = [];
      await Promise.all(
        this.data.config.blocs.map((bloc: PortalComparatorBloc, index: number) => {
          if (!isNil(bloc.indicatorBloc) && !isNil(bloc.indicatorBloc.id)) {
            let col = { type: 'indicator', metric: null };
            if (!isNil(bloc.indicatorBloc.metric)) {
              col.metric = {
                ...bloc.indicatorBloc.metric,
                metricIdentifier: `${bloc.indicatorBloc.metric.name}-${bloc.indicatorBloc.identifier}`,
                identifier: bloc.indicatorBloc.identifier,
                template: bloc.indicatorBloc.template,
              };
            }
            this.columns.push(col);
          }
          if (!isNil(bloc.operationBloc) && !isNil(bloc.operationBloc.id)) {
            let col = {
              type: bloc.operationBloc.operation,
              firstMetric: null,
              firstMetricIdentifier: 'drop first metric here',
              firstMetricSet: false,
              secondMetric: null,
              secondMetricIdentifier: 'drop second metric here',
              secondMetricSet: false,
              metric: {
                metricIdentifier: bloc.operationBloc.operation,
                label: bloc.operationBloc.operation,
              },
            };
            if (
              !isNil(bloc.operationBloc.firstBloc) &&
              !isNil(bloc.operationBloc.firstBloc.metric)
            ) {
              col.firstMetric = {
                ...bloc.operationBloc.firstBloc.metric,
                metricIdentifier: `${bloc.operationBloc.firstBloc.metric.name}-${bloc.operationBloc.firstBloc.identifier}`,
              };
              col.firstMetric.identifier = `${bloc.operationBloc.firstBloc.identifier}`;
              col.firstMetricIdentifier = `${bloc.operationBloc.firstBloc.metric.name}-${bloc.operationBloc.firstBloc.identifier}`;
              col.firstMetricSet = true;
            }
            if (
              !isNil(bloc.operationBloc.secondBloc) &&
              !isNil(bloc.operationBloc.secondBloc.metric)
            ) {
              col.secondMetric = {
                ...bloc.operationBloc.secondBloc.metric,
                metricIdentifier: `${bloc.operationBloc.secondBloc.metric.name}-${bloc.operationBloc.secondBloc.identifier}`,
              };
              col.secondMetric.identifier = `${bloc.operationBloc.secondBloc.identifier}`;
              col.secondMetricIdentifier = `${bloc.operationBloc.secondBloc.metric.name}-${bloc.operationBloc.secondBloc.identifier}`;
              col.secondMetricSet = true;
            }
            console.log(col);
            this.columns.push(col);
            for (let i = 0; i <= this.companiesList.length - 1; i++) {
              this.metricValues[i][this.columns.indexOf(col)] = [];
            }
          }
        }),
      );
      await Promise.all(
        this.columns
          .filter((col) => col.type != 'indicator')
          .map((column) => {
            !isNil(column.firstMetric) ? this.setMetricColumnIndex(column.firstMetric) : noop();
            !isNil(column.secondMetric) ? this.setMetricColumnIndex(column.secondMetric) : noop();
          }),
      );
      if (!isNil(this.data.config.chartConfiguration)) {
        if (this.data.config.chartConfiguration.xValues.length != 0) {
          this.chartOptions.xAxis.title.text = this.data.config.chartConfiguration.xTitle;
          this.xAxisTitle = this.data.config.chartConfiguration.xTitle;
          this.companiesList.map((company, index) => {
            let ind: number = this.data.config.chartConfiguration.pointNames.indexOf(company.company.name);
            if (ind != -1) {
              this.chartSeries[index][0] = this.data.config.chartConfiguration.xValues[ind];
            }
          });
          this.xAxisSet = true;
        }
        if (this.data.config.chartConfiguration.yValues.length != 0) {
          this.chartOptions.yAxis.title.text = this.data.config.chartConfiguration.yTitle;
          this.yAxisTitle = this.data.config.chartConfiguration.yTitle;
          this.companiesList.map((company, index) => {
            let ind: number = this.data.config.chartConfiguration.pointNames.indexOf(company.company.name);
            if (ind != -1) {
              this.chartSeries[index][1] = this.data.config.chartConfiguration.yValues[ind];
            }
          });
          this.yAxisSet = true;
        }
        if (this.xAxisSet && this.yAxisSet) {
          this.chartOptions.series[0].data = [];
          this.chartSeries.map((point, index) => {
            if (point[0] != 0 && point[1] != 0) {
              var companyName: string = this.companiesList[index].company.name;
              this.chartOptions.series[0].data.push({
                name: companyName,
                color: 'rgba(235, 110, 31,.5)',
                x: point[0],
                y: point[1],
              });
            }
          });
          this.showChart = true;
        }
        this.updateFromInput = true;
      }
      setTimeout(() => {
        this.columns
          .filter((col) => col.type != 'indicator')
          .map((column) => {
            if (
              column.firstMetricSet &&
              column.secondMetricSet &&
              !isNil(column.firstMetric) &&
              !isNil(column.secondMetric)
            ) {
              console.log('calcul');
              this.calculateMetricValue(
                column.firstMetric,
                column.secondMetric,
                column.type,
                this.columns.indexOf(column),
              );
            }
          });
      }, 1000);
    }
  }

  setMetricColumnIndex(metric) {
    this.columns
      .filter(
        (col) =>
          col.type == 'indicator' &&
          !isNil(col.metric) &&
          col.metric.metricIdentifier == metric.metricIdentifier,
      )
      .map((res) => {
        metric.columnIndex = this.columns.indexOf(res);
        metric.template = res.metric.template;
      });
  }

  getSelectedObject(col) {
    return isNil(this.data.config) ? null : col.metric;
  }

  addColumn() {
    this.columns.push({
      type: '',
      firstMetricIdentifier: 'drop first metric here',
      firstMetricSet: false,
      secondMetricIdentifier: 'drop second metric here',
      secondMetricSet: false,
    });
  }

  onTypeChange(columnIndex: number) {
    let targetColumn = this.columns[columnIndex];
    if (targetColumn.type != 'indicator') {
      targetColumn.metric = {
        metricIdentifier: targetColumn.type,
        label: targetColumn.type,
      };
    }
    if (targetColumn.firstMetricSet && targetColumn.secondMetricSet) {
      this.calculateMetricValue(targetColumn.firstMetric, targetColumn.secondMetric, targetColumn.type, columnIndex);
    }
    this.columns[columnIndex] = { ...targetColumn };
  }

  deleteColumn(columnIndex: number) {
    this.columns.splice(columnIndex, 1);
    for (let i = 0; i <= this.metricValues.length - 1; i++) {
      this.metricValues[i].splice(columnIndex, 1);
    }
  }

  setMetric(metric, columnIndex) {
    console.log('event reception====>', metric);
    this.columns[columnIndex].metric = metric;
    this.getMetric(metric, columnIndex);
  }

  dragStarted(draggedMetric, columnIndex) {
    console.log(draggedMetric);
    this.draggedMetric = draggedMetric;
    this.draggedMetric.columnIndex = columnIndex;
  }

  displayConfigDialog() {
    let title: string;
    this.translateService.get('BUTTON').subscribe((translation) => {
      title = translation.SAVE_CONFIGURATION;
    });
    this.windowService
      .openWindowDeprecated(
        SaveDialogComponent,
        { configurationName: !isNil(this.configuration) ? this.configuration.name : null },
        this.windowConfigService.createConfig(COMPARATOR_SAVE_DIALOG_CONFIG, title),
      )
      .then((window) => {
        window.onDataChange.subscribe((configName) => {
          this.saveConfiguration(configName);
        });
      });
  }

  getComparatorCompanies() {
    let filter = new ComparatorFilter();
    !isNil(this.comparatorFilter.countries)
      ? this.comparatorFilter.countries.map((country) => filter.countries.push(country.id))
      : noop();
    !isNil(this.comparatorFilter.companies)
      ? this.comparatorFilter.companies.map((company) => filter.companies.push(company.id))
      : noop();
    !isNil(this.comparatorFilter.funds)
      ? this.comparatorFilter.funds.map((fund) => filter.funds.push(fund.id))
      : noop();
    !isNil(this.comparatorFilter.sectors)
      ? this.comparatorFilter.sectors.map((sector) => filter.sectors.push(sector.id))
      : noop();
    this.comparatorService.getCompanies(this.data.type, filter).subscribe((v) => {
      this.companiesList = v;
      this.metricValues = [];
      this.chartSeries = [];
      this.yAxisTitle = 'drop y values here';
      this.xAxisTitle = 'drop x values here';
      this.xAxisSet = false;
      this.yAxisSet = false;
      this.columns = [
        { type: 'indicator' },
        { type: 'indicator' },
        {
          type: '',
          firstMetricIdentifier: 'drop first metric here',
          firstMetricSet: false,
          secondMetricIdentifier: 'drop second metric here',
          secondMetricSet: false,
        },
      ];
      this.showChart = false;
      this.companiesList.map(() => {
        this.chartSeries.push([]);
        this.metricValues.push([]);
      });
    });
  }

  setXAxis() {
    if (
      this.checkForMultipleValues(this.draggedMetric.columnIndex) ||
      this.checkForUnsetMetric(this.draggedMetric.columnIndex)
    ) {
      return;
    }
    this.chartOptions.xAxis.title.text = this.draggedMetric.label;
    this.xAxisTitle = this.draggedMetric.metricIdentifier;
    for (let i = 0; i <= this.chartSeries.length - 1; i++) {
      this.chartSeries[i][0] = !isNil(this.metricValues[i][this.draggedMetric.columnIndex][0])
        ? +this.metricValues[i][this.draggedMetric.columnIndex][0].value
        : 0;
    }
    this.xAxisSet = true;
    console.log(this.chartSeries);
    if (this.yAxisSet) {
      this.chartOptions.series[0].data = [];
      this.chartSeries.map((point, index) => {
        if (point[0] != 0 && point[1] != 0) {
          var companyName: string = this.companiesList[index].company.name;
          this.chartOptions.series[0].data.push({
            name: companyName,
            color: 'rgba(235, 110, 31,.5)',
            x: point[0],
            y: point[1],
          });
        }
      });
      this.showChart = true;
    }
    this.updateFromInput = true;
  }

  setYAxis() {
    if (
      this.checkForMultipleValues(this.draggedMetric.columnIndex) ||
      this.checkForUnsetMetric(this.draggedMetric.columnIndex)
    ) {
      return;
    }
    this.chartOptions.yAxis.title.text = this.draggedMetric.label;
    this.yAxisTitle = this.draggedMetric.metricIdentifier;
    for (let i = 0; i <= this.chartSeries.length - 1; i++) {
      this.chartSeries[i][1] = !isNil(this.metricValues[i][this.draggedMetric.columnIndex][0])
        ? +this.metricValues[i][this.draggedMetric.columnIndex][0].value
        : 0;
    }
    this.yAxisSet = true;
    console.log(this.chartSeries);
    if (this.xAxisSet) {
      this.chartOptions.series[0].data = [];
      this.chartSeries.map((point, index) => {
        if (point[0] != 0 && point[1] != 0) {
          var companyName: string = this.companiesList[index].company.name;
          this.chartOptions.series[0].data.push({
            name: companyName,
            color: 'rgba(235, 110, 31,.5)',
            x: point[0],
            y: point[1],
          });
        }
      });
      this.showChart = true;
    }
    this.updateFromInput = true;
  }

  checkForMultipleValues(columnIndex: number): boolean {
    for (let i = 0; i <= this.metricValues.length - 1; i++) {
      if (!isNil(this.metricValues[i][columnIndex])) {
        if (this.metricValues[i][columnIndex].length > 1) {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Choose One',
            'Multiple Values',
          );
          return true;
        }
      }
    }
    return false;
  }

  getMetric(targetMetric, columnIndex) {
    for (let i = 0; i <= this.companiesList.length - 1; i++) {
      let metricValues = [];
      this.companiesList[i].metricTemplateInstanceList
        .filter(
          (instance) =>
            instance.period.identifier == targetMetric.identifier &&
            instance.templateDto.id == targetMetric.template.id,
        )
        .map((metricTemplateInstance) => {
          let representation: any;
          if (!isNil(metricTemplateInstance.templateInstance)) {
            representation = JSON.parse(metricTemplateInstance.templateInstance.representation);
            let metricGroupList: any[] = [];
            representation.components.map((group) => metricGroupList.push(group.components));
            metricGroupList.map((metricGroup) => {
              metricGroup.map((metric) => {
                if (
                  (!isNil(metric.properties) && !metric.properties.hasFormula) ||
                  isNil(metric.properties)
                ) {
                  if (metric.data.id == targetMetric.id) {
                    metricValues.push({
                      template: metricTemplateInstance.templateDto.name,
                      value: JSON.parse(metricTemplateInstance.templateInstanceData)[metric.key]._value,
                    });
                  }
                }
              });
            });
          }
        });
      this.metricValues[i][columnIndex] = metricValues;
    }
    console.log(this.metricValues);
  }

  chooseMetricValue(metricValues: any[], rowIndex: number, columnIndex: number) {
    this.displayChooseValue = true;
    this.multipleValues = metricValues;
    this.rowIndex = rowIndex;
    this.columnIndex = columnIndex;
  }

  setChosenMetricValue() {
    this.displayChooseValue = false;
    this.metricValues[this.rowIndex][this.columnIndex] = [];
    this.metricValues[this.rowIndex][this.columnIndex].push(this.chosenValue);
    this.chosenValue = null;
  }

  setChartInstance(chartInstance: Chart) {
    this.chartInstance = chartInstance;
    this.chartInstance.reflow();
  }

  setFirstMetric(columnIndex) {
    console.log('drop first');
    if (
      this.checkForMultipleValues(this.draggedMetric.columnIndex) ||
      this.checkForUnsetMetric(this.draggedMetric.columnIndex)
    ) {
      return;
    }
    let targetColumn = this.columns[columnIndex];
    targetColumn.firstMetric = this.draggedMetric;
    targetColumn.firstMetricIdentifier = this.draggedMetric.metricIdentifier;
    targetColumn.firstMetricSet = true;
    if (targetColumn.secondMetricSet) {
      this.calculateMetricValue(targetColumn.firstMetric, targetColumn.secondMetric, targetColumn.type, columnIndex);
    }
  }

  setSecondMetric(columnIndex) {
    if (
      this.checkForMultipleValues(this.draggedMetric.columnIndex) ||
      this.checkForUnsetMetric(this.draggedMetric.columnIndex)
    ) {
      return;
    }
    let targetColumn = this.columns[columnIndex];
    this.columns[columnIndex].secondMetric = this.draggedMetric;
    this.columns[columnIndex].secondMetricIdentifier = this.draggedMetric.metricIdentifier;
    targetColumn.secondMetricSet = true;
    if (targetColumn.firstMetricSet) {
      this.calculateMetricValue(targetColumn.firstMetric, targetColumn.secondMetric, targetColumn.type, columnIndex);
    }
  }

  calculateMetricValue(firstMetric, secondMetric, operationType, columnIndex) {
    for (let i = 0; i <= this.companiesList.length - 1; i++) {
      let firstMetricValue = !isNil(this.metricValues[i][firstMetric.columnIndex][0])
        ? this.metricValues[i][firstMetric.columnIndex][0].value
        : 0;
      let secondMetricValue = !isNil(this.metricValues[i][secondMetric.columnIndex][0])
        ? this.metricValues[i][secondMetric.columnIndex][0].value
        : 0;
      if (operationType == 'difference') {
        this.metricValues[i][columnIndex] = [];
        this.metricValues[i][columnIndex].push({ value: firstMetricValue - secondMetricValue });
      } else if (operationType == 'ratio') {
        this.metricValues[i][columnIndex] = [];
        this.metricValues[i][columnIndex].push({ value: firstMetricValue / secondMetricValue });
      } else if (operationType == 'variation') {
        this.metricValues[i][columnIndex] = [];
        this.metricValues[i][columnIndex].push({
          value: ((firstMetricValue - secondMetricValue) / secondMetricValue) * 100,
        });
      }
    }
  }

  resetFilter() {
    this.savedSearch.selectedSearch = null;

    this.comparatorFilter = { companies: [], funds: [], countries: [], sectors: [] };
  }

  checkForUnsetMetric(columnIndex: number): boolean {
    if (this.columns[columnIndex].type != 'indicator' && this.columns[columnIndex].type != '') {
      this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Error, 'Unset Metric');
      return !(this.columns[columnIndex].firstMetricSet && this.columns[columnIndex].secondMetricSet);
    }
    return false;
  }

  allowDrop(ev) {
    ev.preventDefault();
  }

  extractIndicatorBlocFromMetricObject(metric): IndicatorBloc {
    var indicatorBloc: IndicatorBloc = new IndicatorBloc();
    indicatorBloc.metric = { ...metric };
    indicatorBloc.identifier = metric.identifier;
    indicatorBloc.template = { ...metric.template };
    return indicatorBloc;
  }

  saveConfiguration(configName: string) {
    let config: ComparatorConfiguration = new ComparatorConfiguration();
    config.id = !isNil(this.configuration.id) ? this.configuration.id : null;
    config.name = configName;
    config.type = this.data.type;
    config.companies = [...this.comparatorFilter.companies];
    config.funds = [...this.comparatorFilter.funds];
    this.comparatorFilter.sectors.map((sector) => {
      config.sectorsGICS.push(sector.id);
    });
    this.comparatorFilter.countries.map((country) => {
      config.countries.push(country.id);
    });
    this.companiesList.map((entry) => {
      config.filteredCompanies.push(entry.company);
    });
    this.columns.map((col) => {
      console.log(col);
      let bloc: PortalComparatorBloc = new PortalComparatorBloc();
      if (col.type == 'indicator') {
        var indicatorBloc: IndicatorBloc = new IndicatorBloc();
        !isNil(col.metric)
          ? (indicatorBloc = this.extractIndicatorBlocFromMetricObject(col.metric))
          : noop();
        bloc.operationBloc = null;
        bloc.indicatorBloc = indicatorBloc;
      } else {
        var operationBloc: OperationBloc = new OperationBloc();
        operationBloc.operation = col.type;
        !isNil(col.firstMetric)
          ? (operationBloc.firstBloc = this.extractIndicatorBlocFromMetricObject(col.firstMetric))
          : noop();
        !isNil(col.secondMetric)
          ? (operationBloc.secondBloc = this.extractIndicatorBlocFromMetricObject(col.secondMetric))
          : noop();
        bloc.indicatorBloc = null;
        bloc.operationBloc = operationBloc;
      }
      config.blocs.push(bloc);
    });
    if (
      !isNil(this.chartSeries[0]) &&
      this.chartSeries[0].length != 0 &&
      !isNil(this.chartSeries[1]) &&
      this.chartSeries[1].length != 0
    ) {
      let chartConfig: ComparatorChart = new ComparatorChart();
      chartConfig.xTitle = this.xAxisTitle;
      chartConfig.yTitle = this.yAxisTitle;
      this.chartSeries.map((point, index) => {
        if (point[0] != 0 && point[1] != 0) {
          var companyName: string = this.companiesList[index].company.name;
          chartConfig.xValues.push(point[0]);
          chartConfig.yValues.push(point[1]);
          chartConfig.pointNames.push(companyName);
        }
      });
      config.chartConfiguration = chartConfig;
    }
    console.log(config);
    this.comparatorService.saveComparatorConfiguration(config).subscribe((res) => {
      console.log(res);
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        this.data.type == 'Financial' ? 'Financial configuration saved' : 'Impact data configuration saved',
        'Success',
      );
      this.configuration.id = res.id;
      this.configuration.name = res.name;
      this.dataChangeEvent.emit();
    });
  }

  setFormValue(event: any) {
    this.resetFilter();
    this.comparatorFilter.companies = event.companies;
    this.comparatorFilter.funds = event.funds;
  }
}
