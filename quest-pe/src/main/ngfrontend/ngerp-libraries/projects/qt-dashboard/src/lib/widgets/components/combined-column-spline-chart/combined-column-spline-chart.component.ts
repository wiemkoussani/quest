import {Component, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {ChartConfiguration} from '../../../models/chart-configuration';
import * as Highcharts from 'highcharts';
import Drilldown from 'highcharts/modules/drilldown';
import {noop} from 'rxjs';
import {ChartOptions} from '../../../models/chart-utils';
import {isNil} from 'lodash';

Drilldown(Highcharts);

@Component({
  selector: 'combined-bar-spline-chart',
  templateUrl: './combined-column-spline-chart.component.html',
  styleUrls: ['./combined-column-spline-chart.component.css']
})
export class CombinedColumnSplineChartComponent implements OnInit, OnChanges {

  @Input() dataSource: any;
  @Input() isLoading: any;
  @Input() chartConfig: ChartConfiguration;

  Highcharts: typeof Highcharts = Highcharts;
  chartInstance: Highcharts.Chart;
  chartOptions = ChartOptions.BAR_SPLINE_CHART_OPTIONS(null);
  updateFromInput: boolean = false;
  emptyDataSet: boolean = false;
  drillDownLevels: number = 1;

  constructor() {
  }

  ngOnInit() {
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (!isNil(changes.dataSource.currentValue)) {
      this.drawChart(changes.dataSource.currentValue);
    }
  }

  drawChart(source: any[]) {
    this.drillUp();
    this.emptyDataSet = source.length == 0;
    let firstSeriesData: any[] = [];
    let secondSeriesData: any[] = [];
    let dataDrilldownSeries: any[] = [];
    let level: number = 1;
    for (let n of source) {
      firstSeriesData.push(
        {
          name: n.name,
          y: n.grossIrr,
          drilldown: 'Drilldown ' + ' Of ' + n.name + ' Level ' + level + ' ' + this.chartConfig.firstAxeTitle
        }
      );
      secondSeriesData.push(
        {
          name: n.name,
          y: n.overallCostMultiple,
          drilldown: 'Drilldown ' + ' Of ' + n.name + ' Level ' + level + ' ' + this.chartConfig.secondAxeTitle
        }
      );
      this.addDrillDown(dataDrilldownSeries, n, level, this.chartConfig.firstAxeTitle);
      this.addDrillDown(dataDrilldownSeries, n, level, this.chartConfig.secondAxeTitle);
    }
    this.updateChart(firstSeriesData, secondSeriesData, dataDrilldownSeries);
  }

  addDrillDown(drilldownSeries: any[], node: any, level: number, criteria: string) {
    this.drillDownLevels++;
    let firstSeriesData: any[] = [];
    let secondSeriesData: any[] = [];
    let nextLevel: number = level + 1;
    if (!isNil(node.nodes) && node.nodes.length != 0) {
      for (let n of node.nodes) {
        criteria == this.chartConfig.firstAxeTitle ? firstSeriesData.push(
          {
            name: n.name,
            y: n.grossIrr,
            drilldown: 'Drilldown ' + ' Of ' + n.name + ' Level ' + nextLevel + ' ' + criteria
          }
          )
          : secondSeriesData.push(
          {
            name: n.name,
            y: n.overallCostMultiple,
            drilldown: 'Drilldown ' + ' Of ' + n.name + ' Level ' + nextLevel + ' ' + criteria
          }
          );

        this.addDrillDown(drilldownSeries, n, level + 1, criteria);
      }
      criteria == this.chartConfig.firstAxeTitle ? drilldownSeries.push(
        {
          name: this.chartConfig.firstAxeTitle,
          type: 'spline',
          id: 'Drilldown ' + ' Of ' + node.name + ' Level ' + level + ' ' + criteria,
          data: firstSeriesData,
        })
        : drilldownSeries.push(
        {
          name: this.chartConfig.secondAxeTitle,
          type: 'column',
          yAxis: 1,
          id: 'Drilldown ' + ' Of ' + node.name + ' Level ' + level + ' ' + criteria,
          data: secondSeriesData,
        }
        );
    }
  }

  updateChart(firstSeriesData: any[], secondSeriesData: any[], dataDrilldownSeries: any[]) {
    this.chartOptions = ChartOptions.BAR_SPLINE_CHART_OPTIONS(this.chartConfig);
    this.chartOptions.series[0].data = secondSeriesData;
    this.chartOptions.series[1].data = firstSeriesData;
    this.chartOptions.drilldown.series = dataDrilldownSeries;
    this.updateFromInput = true;
  }

  setChartInstance(chart) {
    this.chartInstance = chart;
    setTimeout(() => {
        this.chartInstance.reflow();
      }
      , 100);
  }

  reflow() {
    this.chartInstance.reflow();
  }

  drillUp() {
    let i: number = 0;
    while (i <= this.drillDownLevels) {
      i++;
      this.chartInstance ? this.chartInstance.drillUp() : noop();
    }
  }
}
